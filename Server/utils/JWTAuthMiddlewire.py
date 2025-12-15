from fastapi import Request, HTTPException
from fastapi.responses import JSONResponse
from starlette.middleware.base import BaseHTTPMiddleware
import jwt
from datetime import datetime, timedelta, timezone
from dotenv import load_dotenv
import os

from config.db import db  # ✅ add this

load_dotenv()

# Secret key and algorithm
SECRET_KEY = os.getenv("SECRET_KEY")
ALGORITHM = "HS256"


# Generate a JWT token
def create_jwt_token(data: dict, expires_delta: timedelta = timedelta(minutes=30)):
    to_encode = data.copy()
    expire = datetime.now(timezone.utc) + expires_delta
    to_encode.update({"exp": expire})
    return jwt.encode(to_encode, SECRET_KEY, algorithm=ALGORITHM)


# Decode and validate the JWT token
def decode_jwt_token(token: str):
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=401, detail="Token expired")
    except jwt.InvalidTokenError:
        raise HTTPException(status_code=401, detail="Invalid token")


# Auth + Log Middleware
class JWTAuthMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request: Request, call_next):
        start_time = datetime.now(timezone.utc)

        # basic request info
        ip = (
            request.headers.get("x-real-ip")
            or request.headers.get("x-forwarded-for")
            or request.client.host
        )
        user_agent = request.headers.get("User-Agent", "Unknown")
        path = request.url.path
        method = request.method

        user_email = None
        response: JSONResponse | None = None

        try:
            # Public paths: no auth, but still log
            if path in ["/auth/login", "/auth/signup", "/", "/redoc", "/docs", "/openapi.json"]:
                response = await call_next(request)

            else:
                # Protected paths: require Bearer token
                auth_header = request.headers.get("Authorization")
                if not auth_header or not auth_header.startswith("Bearer "):
                    response = JSONResponse(
                        status_code=401,
                        content={"detail": "Missing token"}
                    )
                else:
                    token = auth_header.split(" ")[1]
                    try:
                        payload = decode_jwt_token(token)
                        # store user payload for later use in routes if needed
                        request.state.user = payload

                        # try to extract email if you stored it in token
                        user_email = payload.get("email")
                        response = await call_next(request)

                    except HTTPException as e:
                        response = JSONResponse(
                            status_code=e.status_code,
                            content={"detail": e.detail}
                        )

        finally:
            # Ensure we always log, even if something went wrong
            status_code = response.status_code if response is not None else 500
            duration_ms = (datetime.now(timezone.utc) - start_time).total_seconds() * 1000

            log_doc = {
                "email": user_email,
                "ip": ip,
                "endpoint": path,
                "method": method,
                "status_code": status_code,
                "user_agent": user_agent,
                "timestamp": datetime.now(timezone.utc),
                "duration_ms": round(duration_ms, 2),
            }

            try:
                db["logs"].insert_one(log_doc)
            except Exception:
                # avoid breaking the app if logging fails
                pass

        return response

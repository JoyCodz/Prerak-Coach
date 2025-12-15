from fastapi import APIRouter, HTTPException
from schemas.user import SignUpSchema, LoginSchema
from config.db import db
from utils.helper import json_response
from utils.JWTAuthMiddlewire import create_jwt_token
from passlib.context import CryptContext
from datetime import datetime,timezone

router = APIRouter()
pwd_context = CryptContext(schemes=["argon2"], deprecated="auto")

@router.post("/signup")
async def signup(user: SignUpSchema):
    collection = db["users"]

    existing_user = collection.find_one({"email": user.email})

    # ❌ User exists and is active
    
    if existing_user and existing_user.get("is_deleted") == 0:
        raise HTTPException(status_code=400,detail="User already exists!")

    hashed_password = pwd_context.hash(user.password)

    # 🔄 User exists but was deleted → restore
    if existing_user and existing_user.get("is_deleted") == 1:
        collection.update_one(
            {"email": user.email},
            {
                "$set": {
                    "password": hashed_password,
                    "name": user.name,
                    "is_deleted": 0,
                    "status": 0,
                    "updated_at": datetime.now(timezone.utc)
                }
            }
        )

        return json_response(data={},message="User restored successfully!")

    # ✅ New user
    user_data = user.model_dump()
    user_data["password"] = hashed_password
    collection.insert_one(user_data)
    return json_response(data={},message="User created successfully!")


@router.post('/login')
async def login(user: LoginSchema):
    collection = db["users"]
    db_user = collection.find_one({"email": user.email})
    if db_user and pwd_context.verify(user.password, db_user['password']):
        token = create_jwt_token(data={"email": user.email})
        return json_response(data={"token": token}, message="Login successful")
    if not db_user:
        raise HTTPException(status_code=400, detail="User don't exists!")
    raise HTTPException(status_code=400, detail="Incorrect credentials!")
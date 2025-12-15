from fastapi import FastAPI
from utils.JWTAuthMiddlewire import JWTAuthMiddleware
from routers.auth import router as auth_router
from routers.user import router as user_router
from routers.chat import router as chat_router
from fastapi.middleware.cors import CORSMiddleware

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.add_middleware(JWTAuthMiddleware)

@app.get('/')
async def hello():
    return {
        "message":"This is the default/base endpoint!"
    }

app.include_router(auth_router,prefix="/auth")
app.include_router(user_router,prefix="/users")
app.include_router(chat_router,prefix="/chat")
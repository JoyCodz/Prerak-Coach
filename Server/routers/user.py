from fastapi import APIRouter, HTTPException,Request
from pydantic import EmailStr
from config.db import db
from utils.helper import json_response
from bson import ObjectId

router = APIRouter()
collection = db['users']

@router.get("/email/{email}")
async def getuser(email: EmailStr):
    user = collection.find_one({"email": email},{"password":0})
    
    if user:
        user["_id"] = str(user["_id"])
        return json_response(data=user, message="User found")
    
    raise HTTPException(status_code=404, detail="User not found")

@router.get("/list")
async def getuserList():
    users = list(collection.find())

    if not users:
        raise HTTPException(status_code=404, detail="User not found")

    for user in users:
        user["_id"] = str(user["_id"])
    return json_response(data=users, message="Users found")


@router.get("/profile")
async def get_profile_info(request:Request):
    user_payload = request.state.user
    
    user = collection.find_one(
            {"email": user_payload.get("email")},
            {
                "_id": 0,  
                "name": 1,
                "chats": 1
            }
        )

    if user:
        return json_response(data=user, message="User found")
    
    raise HTTPException(status_code=404, detail="User not found")
    
        

# @router.put("/users/update/{email}")
# async def updateUser(email:EmailStr,password:str,):
#     collection = db['users']
#     user = collection.find_one({"email": email},{"_id":False})
#     if user:
#         collection.update_one({"_id":user["_id"]},)
#         user["_id"] = str(user["_id"])
#         return json_response(data=user, message="User found")
    
#     raise HTTPException(status_code=404, detail="User not found")


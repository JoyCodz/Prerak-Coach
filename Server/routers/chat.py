from datetime import datetime,timezone
from fastapi import APIRouter, HTTPException,Request
from fastapi.responses import JSONResponse
from pydantic import EmailStr
from config.db import db
from utils.helper import json_response
from bson import ObjectId
from schemas.chat import ChatSchema,Message
from utils.llm import chat_with_llm


router = APIRouter()


@router.post("/message")
async def new(body: Message, request: Request):
    email = request.state.user["email"]

    chats_collection = db["chats"]
    user_collection = db["users"]

    # initial conversation
    conversation = [
        {"role": "user", "content": body.text}
    ]

    # Call LLM
    reply_text = chat_with_llm(conversation)

    # Message objects creation
    user_msg = Message(role="user", text=body.text)
    assistant_msg = Message(role="assistant", text=reply_text)

    # Create ChatSchema (LAZY CREATION)
    chat_obj = ChatSchema(
        user=email,
        title=body.text[:40],  # auto-title from first message
        content=[user_msg, assistant_msg]
    )

    # insert into MongoDB
    result = chats_collection.insert_one(chat_obj.model_dump())
    chat_id = str(result.inserted_id)

    
    user_collection.update_one({"email": email, "is_deleted": 0},{"$push": {"chats": (chat_id, chat_obj.title)}}) # Append (_id, title) to user

    return json_response({"_id": chat_id,"reply": reply_text},"Chat created")



@router.post("/{chat_id}/message")
async def send_message(chat_id: str, body: Message, request: Request) -> JSONResponse:
    email = request.state.user["email"]
    chats_collection = db["chats"]

    chat = chats_collection.find_one({"chat_id": ObjectId(chat_id),"user": email,"is_deleted": 0})

    if not chat:
        raise HTTPException(404, "Chat not found")

    # build conversation for LLM
    conversation = [{"role": m["role"], "content": m["text"]} for m in chat["content"]]

    # Call LLM
    conversation.append({"role": "user", "content": body.text})
    reply_text = chat_with_llm(conversation)

    # Create Message schemas
    user_msg = Message(role="user", text=body.text)
    assistant_msg = Message(role="assistant", text=reply_text)

    # Update DB
    chats_collection.update_one(
        {"chat_id": ObjectId(chat_id)},
        {
            "$push": {
                "content": {
                    "$each": [
                        user_msg.model_dump(),
                        assistant_msg.model_dump()
                    ]
                }
            },
            "$set": {"updated_at": datetime.now(timezone.utc)}
        }
    )

    return json_response({"reply": reply_text},"Message processed")

   
# @router.get("/chat/list")
# async def getuserList():
#     users = collection.find({"password":False})
#     if users:
#         for user in users:
#             user["_id"] = str(user["_id"])
#         return json_response(data=users,message="Chat found")
    
#     raise HTTPException(status_code=404, detail="Chat not found")
    
# @router.post("/debug")
# async def add_dummy_chat(request: Request):
#     usr = request.state.user
#     email = usr.get("email")

#     chats_col = db["chats"]
#     users_col = db["users"]

#     user_msg = Message(role="user", text="Hello")
#     assistant_msg = Message(role="assistant", text="This is a dummy reply")

#     chat_obj = ChatSchema(
#         user=email,
#         title="Dummy Chat",
#         content=[user_msg, assistant_msg]
#     )

#     result = chats_col.insert_one(chat_obj.model_dump())
#     chat_id = str(result.inserted_id)
#     print(chat_id,email)

#     users_col.update_one(
#         {"email": email},
#         {"$push": {"chats": (chat_id, chat_obj.title)}}
#     )

#     return {"message": "Dummy chat added", "_id": chat_id}

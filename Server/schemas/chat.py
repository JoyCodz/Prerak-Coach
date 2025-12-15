from pydantic import BaseModel, EmailStr, Field
from typing import List, Literal
from datetime import datetime, timezone
from uuid import uuid4


class Message(BaseModel):
    role: Literal["user", "assistant"]
    text: str
    created_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )


class ChatSchema(BaseModel):
    chat_id: str = Field(default_factory=lambda: str(uuid4()))
    user: EmailStr
    title: str

    content: List[Message] = Field(default_factory=list)

    status: int = 0
    is_deleted: int = 0
    is_public: int = 0

    created_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )
    updated_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )

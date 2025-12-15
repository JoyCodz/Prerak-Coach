from pydantic import BaseModel, EmailStr, Field
from typing import Optional, List,Tuple
from datetime import datetime, timezone

class LoginSchema(BaseModel):
    email: EmailStr
    password: str = Field(..., min_length=4, max_length=100)


class SignUpSchema(BaseModel):
    email: EmailStr
    password: str = Field(..., min_length=4, max_length=100)
    name: str = Field(..., min_length=2, max_length=50)
    chats: List[Tuple[str, str]] = Field(default_factory=list)
    role_id: int = 1
    status: int = 0
    is_deleted: int = 0
    created_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )
    updated_at: datetime = Field(
        default_factory=lambda: datetime.now(timezone.utc)
    )

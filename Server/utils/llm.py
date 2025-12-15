from openai import OpenAI
import os
from dotenv import load_dotenv

load_dotenv()
LLM_BASE_URL = os.getenv("LLM_BASE_URL")
MODEL_NAME = os.getenv("MODEL_NAME")
client = OpenAI(
    base_url=LLM_BASE_URL,
    api_key="dummy" #not needed here 
)

def chat_with_llm(messages: list) -> str | None:
    response = client.chat.completions.create(
        model=MODEL_NAME,
        messages=messages,
        temperature=0.7
    )
    return response.choices[0].message.content

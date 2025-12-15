from dotenv import load_dotenv
import os
from pymongo import MongoClient
from pathlib import Path

# Find the project root directory (assuming .env is in the root)
BASE_DIR = Path(__file__).resolve().parent.parent
load_dotenv(BASE_DIR / ".env")

client = MongoClient(os.getenv('MONGODB_URL'))
db = client[str(os.getenv('DATABASE_NAME'))]



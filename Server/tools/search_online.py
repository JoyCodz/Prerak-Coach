import os
from dotenv import load_dotenv
import requests

load_dotenv()
SEARCH_API_KEY = os.getenv("SEARCH_API_KEY")
SEARCH_ENGINE_ID = os.getenv("SEARCH_ENGINE_ID")

SEARCH_BASE_URL = os.getenv("SEARCH_BASE_URL")

params= {
    'q':"Docker Tutorial",
    'key':SEARCH_API_KEY,
    'cx':SEARCH_ENGINE_ID
}

response = requests.get(SEARCH_BASE_URL,params=params)
results = response.json()['items']
for item in results:
    print(item)
print(type(results))

# print(results)
print(response.json().keys())


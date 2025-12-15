# from fastapi.responses import JSONResponse

# def json_response(data, message="Success", status_code=200):
#     print("data", data)
#     return JSONResponse(
#         content={"message": message, "data": data, "status_code": status_code},
#         status_code=status_code,
#     )

from fastapi.responses import JSONResponse
from fastapi.encoders import jsonable_encoder

def json_response(data=None, message="Success", status_code=200):
    # Convert all non-serializable objects like datetime & ObjectId
    content = {
        "message": message,
        "data": data,
        "status_code": status_code,
    }
    
    return JSONResponse(
        content=jsonable_encoder(content),
        status_code=status_code,
    )

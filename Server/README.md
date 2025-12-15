
```bash
pip install uv
uv sync
uv run uvicorn main:app --host 0.0.0.0 --reload
```

uvicorn [Filename]:[FastAPI object name] --reload
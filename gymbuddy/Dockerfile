FROM python:3.13-alpine
COPY medien.py /app/
RUN python3 /app/medien.py /app/medien
COPY server.py index.html app.html uebungen.json zxing.min.js zxing.LICENSE /app/
COPY icons /app/icons
CMD ["python3", "-u", "/app/server.py"]

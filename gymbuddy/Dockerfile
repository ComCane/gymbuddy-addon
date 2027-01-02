FROM python:3.13-alpine
COPY medien.py /app/
RUN python3 /app/medien.py /app/medien
COPY server.py index.html designs.css app.html start.html supplemente.json uebungen.json yoga.json zusatz.json zxing.min.js zxing.LICENSE /app/
COPY icons /app/icons
COPY schrift /app/schrift
CMD ["python3", "-u", "/app/server.py"]

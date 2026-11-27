# VaultGuard

A fintech security platform with two parts:
- **Fraud detection:** scores every payment (UPI, card, wallet) for risk using RBI-based rules.
- **Aegis:** scans code for 25+ types of sensitive data (Aadhar, PAN, API keys, passwords) and redacts it before it is shared with AI tools.

A React dashboard shows live fraud alerts and scan results using WebSockets.

## Services

| Service | Tech | Port |
|---------|------|------|
| fintech-engine | Spring Boot | 8081 |
| aegis-engine | Spring Boot | 8082 |
| fraud-ml-service | Python Flask | 5001 |
| Kafka + Zookeeper | Confluent | 9092 |
| dashboard | React.js | 3000 |

## Run

```bash
docker compose up --build
cd dashboard
npm install
npm start
```

## How it works

Transaction -> Kafka -> consumer -> Python scorer -> database -> WebSocket -> dashboard.
<img width="885" height="541" alt="image" src="https://github.com/user-attachments/assets/ab928dd2-c81c-4798-8017-d16610ec13fa" />


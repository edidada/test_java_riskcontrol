import csv
import sys
import time
import argparse
import logging
from typing import Dict

import requests

logging.basicConfig(level=logging.INFO, format="%(asctime)s - %(levelname)s - %(message)s")
logger = logging.getLogger("demo_classify")


def to_transaction(row: Dict, idx: int) -> Dict:
    now_ms = int(time.time() * 1000) - idx * 60_000
    # Map taxi fare sample columns to our API fields
    # fare_amount -> amount, passenger_count -> frequency
    amount = float(row.get("fare_amount", 0) or 0)
    frequency = int(float(row.get("passenger_count", 1) or 1))
    return {
        "transaction_id": f"txn_demo_{idx:04d}",
        "user_id": f"user_{row.get('vendor_id', 'unknown')}",
        "amount": amount,
        "frequency": frequency,
        "timestamp": now_ms,
        "device_id": f"ios_{row.get('payment_type', 'UNK')}",
        "latitude": 40.7128,   # NYC default
        "longitude": -74.0060, # NYC default
    }


def run(host: str, port: int, count: int, csv_path: str):
    url = f"http://{host}:{port}/api/python/classify"
    with open(csv_path, "r", newline="", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        used = 0
        for idx, row in enumerate(reader):
            if used >= count:
                break
            try:
                txn = to_transaction(row, idx)
                r = requests.post(url, json=txn, timeout=15)
                if r.status_code == 200:
                    data = r.json()
                    logger.info(
                        "txn=%s is_fraud=%s prob=%.4f model=%s top=%s",
                        data.get("transaction_id"),
                        data.get("is_fraud"),
                        data.get("probability", 0.0),
                        data.get("model"),
                        data.get("explanation", {}).get("top_features"),
                    )
                    used += 1
                else:
                    logger.warning("Request failed: %s %s", r.status_code, r.text[:200])
            except Exception as e:
                logger.warning("Error on row %d: %s", idx, e)
                continue
        logger.info("Completed %d requests", used)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Demo: read local CSV and call /api/python/classify")
    parser.add_argument("--host", default="localhost", help="Server host")
    parser.add_argument("--port", type=int, default=5000, help="Server port")
    parser.add_argument("--count", type=int, default=10, help="Number of requests to send")
    parser.add_argument("--csv", default="server/data/taxi_fare_sample.csv", help="Path to local CSV file")
    args = parser.parse_args()
    try:
        run(args.host, args.port, args.count, args.csv)
    except KeyboardInterrupt:
        sys.exit(0)

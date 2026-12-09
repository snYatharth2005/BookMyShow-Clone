"""Send one booking reference concurrently to two Inventory instances.

Usage: python tests/integration/idempotent_hold.py URL_1 URL_2 [SHOW_ID]
"""

import json
import sys
import uuid
from concurrent.futures import ThreadPoolExecutor
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def get_json(url):
    with urlopen(url, timeout=15) as response:
        return json.load(response)


def post_hold(origin, body):
    request = Request(origin + "/api/inventory/reservations", data=json.dumps(body).encode(),
                      headers={"Content-Type": "application/json"}, method="POST")
    try:
        with urlopen(request, timeout=15) as response:
            return response.status, json.load(response)
    except HTTPError as error:
        return error.code, None


def main():
    if len(sys.argv) not in (3, 4):
        raise SystemExit("usage: idempotent_hold.py URL_1 URL_2 [SHOW_ID]")
    origins = [item.rstrip("/") for item in sys.argv[1:3]]
    show_id = int(sys.argv[3]) if len(sys.argv) == 4 else 1
    seats = get_json(f"{origins[0]}/api/inventory/shows/{show_id}/seats")
    available = [seat["id"] for seat in seats if seat["status"] == "AVAILABLE"]
    if len(available) < 2:
        raise SystemExit("Need two available seats for retry and mismatch checks")

    reference = str(uuid.uuid4())
    body = {"showId": show_id, "seatIds": [available[0]], "bookingReference": reference}
    with ThreadPoolExecutor(max_workers=2) as pool:
        results = list(pool.map(lambda origin: post_hold(origin, body), origins))
    ids = [result[1]["reservationId"] for result in results if result[1]]
    mismatch = post_hold(origins[0], {**body, "seatIds": [available[1]]})
    print(f"statuses={[result[0] for result in results]} reservation_ids={ids} mismatch={mismatch[0]}")
    if [result[0] for result in results] != [201, 201] or len(set(ids)) != 1 or mismatch[0] != 409:
        raise SystemExit("Idempotency invariant failed")


if __name__ == "__main__":
    main()

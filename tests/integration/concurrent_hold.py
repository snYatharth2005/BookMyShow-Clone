"""Exercise two Inventory instances against the same PostgreSQL inventory database.

Usage: python tests/integration/concurrent_hold.py URL_1 URL_2 [SHOW_ID]
Both URLs should be service origins such as http://localhost:8083.
"""

import json
import sys
import uuid
from concurrent.futures import ThreadPoolExecutor
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def get_json(url):
    with urlopen(url, timeout=10) as response:
        return json.load(response)


def hold(origin, show_id, seat_id):
    body = json.dumps({
        "showId": show_id,
        "seatIds": [seat_id],
        "bookingReference": str(uuid.uuid4()),
    }).encode()
    request = Request(origin + "/api/inventory/reservations", data=body,
                      headers={"Content-Type": "application/json"}, method="POST")
    try:
        with urlopen(request, timeout=10) as response:
            return response.status
    except HTTPError as error:
        return error.code


def main():
    if len(sys.argv) not in (3, 4):
        raise SystemExit("usage: concurrent_hold.py URL_1 URL_2 [SHOW_ID]")
    first, second = [value.rstrip("/") for value in sys.argv[1:3]]
    show_id = int(sys.argv[3]) if len(sys.argv) == 4 else 1
    seats = get_json(f"{first}/api/inventory/shows/{show_id}/seats")
    available = next((seat for seat in seats if seat["status"] == "AVAILABLE"), None)
    if available is None:
        raise SystemExit("No available seat for the concurrency check")

    with ThreadPoolExecutor(max_workers=2) as pool:
        futures = [pool.submit(hold, origin, show_id, available["id"])
                   for origin in (first, second)]
        results = sorted(future.result() for future in futures)

    after = get_json(f"{first}/api/inventory/shows/{show_id}/seats")
    seat = next(item for item in after if item["id"] == available["id"])
    print(f"seat={available['id']} results={results} final_status={seat['status']}")
    if results != [201, 409] or seat["status"] != "HELD":
        raise SystemExit("Concurrency invariant failed")


if __name__ == "__main__":
    main()

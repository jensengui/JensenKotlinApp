#!/usr/bin/env python3
"""Local mock server for Content API.

Serves mock JSON responses matching the ContentApiService Retrofit contract.
Uses Python stdlib only — no third-party dependencies.

Usage:
    python3 tools/mock-server/content_mock_server.py --port 8080

Endpoints:
    GET /contents              → 200 + contents.json
    GET /contents?empty=true   → 200 + contents-empty.json (manual test only)
    GET /contents/1            → 200 + content-1.json
    GET /contents/2            → 200 + content-2.json
    GET /contents/3            → 200 + content-3.json
    GET /contents/404          → 404 + content-404.json
    GET /contents/500          → 500 + content-500.json
    GET /contents/malformed    → 200 + malformed.json
"""

import argparse
import json
import os
import sys
from http.server import HTTPServer, BaseHTTPRequestHandler

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
MOCK_DATA_DIR = os.path.join(SCRIPT_DIR, "..", "..", "mock-api", "content")

ROUTE_TABLE = {
    "/contents": ("contents.json", 200),
    "/contents/1": ("content-1.json", 200),
    "/contents/2": ("content-2.json", 200),
    "/contents/3": ("content-3.json", 200),
    "/contents/404": ("content-404.json", 404),
    "/contents/500": ("content-500.json", 500),
    "/contents/malformed": ("malformed.json", 200),
}


def read_mock_file(filename):
    """Read a mock JSON file from the mock-api/content directory."""
    filepath = os.path.join(MOCK_DATA_DIR, filename)
    with open(filepath, "r", encoding="utf-8") as f:
        return f.read()


class ContentMockHandler(BaseHTTPRequestHandler):
    """HTTP request handler with fixed route mapping — no path concatenation."""

    def do_GET(self):
        path = self.path.rstrip("/") or "/"
        query = ""

        if "?" in path:
            path, query = path.split("?", 1)
            path = path.rstrip("/") or "/"

        if path == "/contents" and "empty=true" in query:
            filename = "contents-empty.json"
            status = 200
        elif path in ROUTE_TABLE:
            filename, status = ROUTE_TABLE[path]
        else:
            self.send_response(404)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(b'{"error":"Not found"}')
            return

        try:
            body = read_mock_file(filename)
            self.send_response(status)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(body.encode("utf-8"))
        except FileNotFoundError:
            self.send_response(500)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(b'{"error":"Mock data file not found"}')

        print(f"{self.command} {self.path} {status}")

    def log_message(self, format, *args):
        """Suppress default HTTP server logging — we print our own."""
        pass


def main():
    parser = argparse.ArgumentParser(description="Content API mock server")
    parser.add_argument("--port", type=int, default=8080, help="Listen port (default: 8080)")
    args = parser.parse_args()

    server = HTTPServer(("0.0.0.0", args.port), ContentMockHandler)
    print(f"Content mock server listening on http://0.0.0.0:{args.port}/")
    print(f"Android emulator access: http://10.0.2.2:{args.port}/")
    print("Endpoints:")
    for route, (filename, status) in ROUTE_TABLE.items():
        print(f"  GET {route}  -> {status}  ({filename})")
    print(f"  GET /contents?empty=true  -> 200  (contents-empty.json)")

    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nShutting down.")
        server.server_close()
        sys.exit(0)


if __name__ == "__main__":
    main()

# -*- coding: utf-8 -*-
"""최소 HTTP 핸들러 (smoke 테스트·데모용). 실제 소켓 불필요 — dict 요청/응답."""
from server.contexts.auth.otp import OTPService
from server.contexts.auth.signup import SignupService
from server.contexts.auth.login import LoginService

_otp = OTPService()
_signup = SignupService(_otp)
_login = LoginService(_signup.accounts)


def handle(request: dict) -> dict:
    path = request.get("path", "/")
    method = request.get("method", "GET")
    body = request.get("body", {})

    if path == "/health":
        return {"status": 200, "body": {"ok": True}}

    if path == "/otp/issue" and method == "POST":
        email = body.get("email", "")
        if not email:
            return {"status": 400, "body": {"error": "email required"}}
        code = _otp.issue(email)
        return {"status": 200, "body": {"issued": True, "hint_for_demo": code}}

    if path == "/signup" and method == "POST":
        email = body.get("email", "")
        code = body.get("code", "")
        result = _signup.signup(email, code)
        if result.status == "created":
            return {"status": 201, "body": {"status": "created", "email": result.email}}
        return {"status": 400, "body": {"status": result.status, "reason": result.reason}}

    if path == "/login" and method == "POST":
        email = body.get("email", "")
        result = _login.login(email)
        status = 200 if result["status"] == "ok" else 401
        return {"status": status, "body": result}

    return {"status": 404, "body": {"error": "not found"}}

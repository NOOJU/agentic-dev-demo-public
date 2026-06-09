# -*- coding: utf-8 -*-
"""Smoke: 모든 모듈 임포트 + 서비스 초기화 + HTTP 핸들러 응답 검증."""


def test_smoke_all_modules_importable():
    """모든 서비스 모듈이 오류 없이 임포트된다."""
    from server.contexts.auth import email, login, otp, screens, signup  # noqa: F401
    from server.shared import idem  # noqa: F401


def test_smoke_services_init():
    """OTPService·SignupService·LoginService가 오류 없이 초기화된다."""
    from server.contexts.auth.login import LoginService
    from server.contexts.auth.otp import OTPService
    from server.contexts.auth.signup import SignupService

    otp_svc = OTPService()
    signup_svc = SignupService(otp_svc)
    login_svc = LoginService(signup_svc.accounts)

    assert otp_svc is not None
    assert signup_svc is not None
    assert login_svc is not None


def test_smoke_health_endpoint():
    """/health 핸들러가 200 OK를 반환한다."""
    from server.app import handle

    resp = handle({"path": "/health", "method": "GET"})
    assert resp["status"] == 200
    assert resp["body"]["ok"] is True


def test_smoke_otp_issue_endpoint():
    """/otp/issue 핸들러가 email을 받아 OTP를 발급한다."""
    from server.app import handle

    resp = handle({"path": "/otp/issue", "method": "POST",
                   "body": {"email": "smoke@test.local"}})
    assert resp["status"] == 200
    assert resp["body"]["issued"] is True


def test_smoke_signup_flow_via_handler():
    """/otp/issue → /signup → /login 핸들러 체인이 동작한다."""
    from server.app import handle

    issue_resp = handle({"path": "/otp/issue", "method": "POST",
                          "body": {"email": "chain@test.local"}})
    code = issue_resp["body"]["hint_for_demo"]

    signup_resp = handle({"path": "/signup", "method": "POST",
                           "body": {"email": "chain@test.local", "code": code}})
    assert signup_resp["status"] == 201

    login_resp = handle({"path": "/login", "method": "POST",
                          "body": {"email": "chain@test.local"}})
    assert login_resp["status"] == 200
    assert login_resp["body"]["status"] == "ok"

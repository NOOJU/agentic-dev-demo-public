# -*- coding: utf-8 -*-
"""E2E: 픽스처 없이 실제 서비스 객체를 연결해 전체 가입→로그인 흐름을 검증한다."""
from server.contexts.auth.login import LoginService
from server.contexts.auth.otp import OTPService
from server.contexts.auth.signup import SignupService


def test_e2e_full_signup_and_login():
    """OTP 발급 → 검증 → 가입 완료 → 로그인 성공 전체 흐름."""
    otp_svc = OTPService(otp_gen=lambda: "999888")
    signup_svc = SignupService(otp_svc)

    code = otp_svc.issue("e2e@test.local")
    assert code == "999888"

    result = signup_svc.signup("e2e@test.local", code)
    assert result.status == "created"
    assert result.email == "e2e@test.local"

    login = LoginService(signup_svc.accounts)
    assert login.login("e2e@test.local")["status"] == "ok"
    assert login.login("stranger@test.local")["status"] == "denied"


def test_e2e_wrong_otp_blocks_signup():
    """틀린 OTP → 가입 거부, 계정 미생성."""
    otp_svc = OTPService(otp_gen=lambda: "111222")
    signup_svc = SignupService(otp_svc)

    otp_svc.issue("blocked@test.local")
    result = signup_svc.signup("blocked@test.local", "000000")
    assert result.status == "rejected"
    assert "blocked@test.local" not in signup_svc.accounts


def test_e2e_duplicate_signup_idempotent():
    """동일 사용자 재가입 → 계정 1개만 생성, replay=True."""
    otp_svc = OTPService(otp_gen=lambda: "333444")
    signup_svc = SignupService(otp_svc)

    otp_svc.issue("dup@test.local")
    r1 = signup_svc.signup("dup@test.local", "333444")
    r2 = signup_svc.signup("dup@test.local", "333444")

    assert r1.status == "created"
    assert r2.replay is True
    assert len(signup_svc.accounts) == 1

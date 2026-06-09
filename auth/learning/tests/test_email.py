# -*- coding: utf-8 -*-
"""SMTP 이메일 알림: transport 주입 패턴으로 발송 여부를 결정적으로 검증한다."""
from server.contexts.auth.email import EmailService
from server.contexts.auth.otp import OTPService


class _CapturingTransport:
    def __init__(self):
        self.sent: list[dict] = []

    def __call__(self, email: str, code: str) -> None:
        self.sent.append({"email": email, "code": code})


def test_email_otp_sent_on_issue():
    """OTP 발급 시 지정된 이메일로 코드가 발송된다."""
    transport = _CapturingTransport()
    email_svc = EmailService(transport=transport)
    otp_svc = OTPService(otp_gen=lambda: "654321")

    otp_svc.issue("user@smtp.test", email_service=email_svc)

    assert len(transport.sent) == 1
    assert transport.sent[0]["email"] == "user@smtp.test"
    assert transport.sent[0]["code"] == "654321"


def test_email_not_sent_without_service():
    """email_service 미전달 시 발송 없이 OTP만 반환된다."""
    otp_svc = OTPService(otp_gen=lambda: "000111")
    code = otp_svc.issue("silent@smtp.test")
    assert code == "000111"


def test_email_multiple_recipients():
    """서로 다른 이메일로 각각 발송된다."""
    transport = _CapturingTransport()
    email_svc = EmailService(transport=transport)
    otp_svc = OTPService(otp_gen=lambda: "777777")

    otp_svc.issue("a@smtp.test", email_service=email_svc)
    otp_svc.issue("b@smtp.test", email_service=email_svc)

    assert len(transport.sent) == 2
    assert {m["email"] for m in transport.sent} == {"a@smtp.test", "b@smtp.test"}


def test_email_real_send_raises_without_transport():
    """transport 미주입 시 실제 SMTP 호출은 NotImplementedError를 발생시킨다."""
    import pytest
    email_svc = EmailService()
    with pytest.raises(NotImplementedError):
        email_svc.send_otp("real@smtp.test", "123456")

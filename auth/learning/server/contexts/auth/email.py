# -*- coding: utf-8 -*-
"""이메일 알림: OTP 발송. transport를 주입해 결정적으로 테스트한다."""


class EmailService:
    def __init__(self, transport=None):
        self._transport = transport or self._real_send

    def send_otp(self, email: str, code: str) -> None:
        self._transport(email, code)

    def _real_send(self, email: str, code: str) -> None:
        raise NotImplementedError("SMTP는 운영계 전용 — 데모 환경에서는 transport를 주입하세요")

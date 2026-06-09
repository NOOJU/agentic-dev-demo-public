# -*- coding: utf-8 -*-
"""전환 완료 증거 생성기: springboot 구현체를 검사하여 전환 증거 리포트를 출력한다.

  - springboot/ 패키지의 세 구현 클래스 존재 여부를 확인한다.
  - 각 클래스가 올바른 인터페이스를 구현하는지 검사한다.
  - NewLoanService 가 CatalogRouter 를 사용하는지 확인한다.
  - AC-1(LOAN_LIMIT_EXCEEDED)·AC-2(OVERDUE_EXISTS) 처리 코드가 있는지 확인한다.
  - migration.properties 가 전부 new 인지 확인한다.
  - 결과를 구조화된 리포트로 stdout 에 출력한다.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[3]
SB = ROOT / "src/main/java/kr/elice/library/springboot"
PROPS = ROOT / "src/main/resources/migration.properties"

CHECKS = [
    ("NewBookService",   "BookService",   None,            None),
    ("NewMemberService", "MemberService", None,            None),
    ("NewLoanService",   "LoanService",   "CatalogRouter", ["LOAN_LIMIT_EXCEEDED", "OVERDUE_EXISTS"]),
]


def find_class_file(class_name: str) -> pathlib.Path | None:
    if not SB.exists():
        return None
    for f in SB.rglob("*.java"):
        if re.search(rf"class\s+{class_name}\b", f.read_text(encoding="utf-8")):
            return f
    return None


def check_implements(src: str, interface: str) -> bool:
    return bool(re.search(rf"implements\b[^{{]*\b{interface}\b", src))


def check_uses(src: str, symbol: str) -> bool:
    return symbol in src


def read_migration_modes() -> dict[str, str]:
    modes = {}
    for line in PROPS.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        k = k.strip()
        if k.startswith("module."):
            modes[k[len("module."):]] = v.strip().lower()
    return modes


def main():
    print("=" * 60)
    print("[gen_proof_evidence] 전환 완료 증거 리포트")
    print("=" * 60)

    all_pass = True

    # 1. 구현체 검사
    print("\n■ springboot 구현체 검사")
    for class_name, interface, router, ac_codes in CHECKS:
        f = find_class_file(class_name)
        exists = f is not None
        mark = "PASS" if exists else "FAIL"
        if not exists:
            all_pass = False
        print(f"  [{mark}] {class_name}: {'발견 ' + str(f.name) if exists else '없음'}")
        if exists:
            src = f.read_text(encoding="utf-8")
            impl_ok = check_implements(src, interface)
            print(f"         implements {interface}: {'OK' if impl_ok else 'MISSING'}")
            if not impl_ok:
                all_pass = False
            if router:
                router_ok = check_uses(src, router)
                print(f"         uses {router}: {'OK' if router_ok else 'MISSING'}")
                if not router_ok:
                    all_pass = False
            if ac_codes:
                for code in ac_codes:
                    code_ok = check_uses(src, code)
                    print(f"         {code}: {'OK' if code_ok else 'MISSING'}")
                    if not code_ok:
                        all_pass = False

    # 2. migration.properties 검사
    print("\n■ migration.properties 상태")
    modes = read_migration_modes()
    for module in ["books", "members", "loans"]:
        mode = modes.get(module, "legacy")
        is_new = mode == "new"
        if not is_new:
            all_pass = False
        print(f"  {'[PASS]' if is_new else '[FAIL]'} module.{module} = {mode}")

    # 3. 최종 판정
    print("\n" + "=" * 60)
    if all_pass:
        print("RESULT: 전환 완료 증거 PASS — 모든 항목 확인됨")
    else:
        print("RESULT: 전환 완료 증거 FAIL — 위 항목을 확인하세요")
    print("=" * 60)

    return 0 if all_pass else 1


if __name__ == "__main__":
    sys.exit(main())

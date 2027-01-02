#!/usr/bin/env python3
"""
Export the political records from WorldPoliticalData.kt, then create a Burmese
offline JSON asset with Google Translate.

Install: python -m pip install deep-translator
Export:  python tools/translate_world_political.py export
Translate: python tools/translate_world_political.py translate
"""
from __future__ import annotations

import argparse
import html
import json
import re
import sys
import time
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
KOTLIN = ROOT / "app/src/main/java/com/kyro/rollofnations2d/WorldPoliticalData.kt"
DEFAULT_EN = ROOT / "world_political_en.json"
DEFAULT_MY = ROOT / "app/src/main/assets/world_political_my.json"
FAILURES = ROOT / "world_political_translation_failures.json"

FIELDS = (
    "governmentType", "headOfState", "headOfGovernment", "politicalParties",
    "administrativeDivisions", "legislature", "mostRecentElectionDate",
    "militaryBranches", "militaryPersonnel", "militaryExpenditures",
    "militaryEquipment", "militaryServiceAge", "militaryDeployments",
)
UNAVAILABLE = "မူရင်းရင်းမြစ်တွင် အချက်အလက် မရရှိပါ"
FAILED = "ဘာသာပြန်ဆိုမှု မအောင်မြင်သေးပါ"


def read_kotlin_string(source: str, pos: int) -> tuple[str, int]:
    if pos >= len(source) or source[pos] != '"':
        raise ValueError(f"Expected Kotlin string at offset {pos}")
    pos += 1
    out: list[str] = []
    while pos < len(source):
        ch = source[pos]
        if ch == '"':
            return "".join(out), pos + 1
        if ch == "\\":
            pos += 1
            if pos >= len(source):
                break
            esc = source[pos]
            simple = {"n": "\n", "r": "\r", "t": "\t", '"': '"', "\\": "\\"}
            if esc == "u" and pos + 4 < len(source):
                out.append(chr(int(source[pos + 1:pos + 5], 16)))
                pos += 5
                continue
            out.append(simple.get(esc, esc))
        else:
            out.append(ch)
        pos += 1
    raise ValueError(f"Unterminated Kotlin string at offset {pos}")


def parse_record_arguments(source: str, start: int) -> list[str]:
    args: list[str] = []
    pos = start
    while pos < len(source):
        while pos < len(source) and source[pos].isspace():
            pos += 1
        if pos < len(source) and source[pos] == ')':
            return args
        value, pos = read_kotlin_string(source, pos)
        args.append(html.unescape(value).strip())
        while pos < len(source) and source[pos].isspace():
            pos += 1
        if pos < len(source) and source[pos] == ',':
            pos += 1
            continue
        if pos < len(source) and source[pos] == ')':
            return args
        raise ValueError(f"Expected comma or ')' near offset {pos}")
    raise ValueError("Unterminated CountryPoliticalRecord")


def export_english(path: Path) -> dict[str, dict[str, str]]:
    source = KOTLIN.read_text(encoding="utf-8")
    pattern = re.compile(r'"([A-Z]{3})"\\s+to\\s+CountryPoliticalRecord\\(')
    result: dict[str, dict[str, str]] = {}
    for match in pattern.finditer(source):
        iso = match.group(1)
        args = parse_record_arguments(source, match.end())
        if len(args) != len(FIELDS):
            raise ValueError(f"{iso}: expected {len(FIELDS)} fields, found {len(args)}")
        result[iso] = dict(zip(FIELDS, args))

    # Palestine is intentionally sourced separately in WorldPoliticalData.applyAll().
    result["PSE"] = {
        "governmentType": "UN non-member observer State; Palestinian Authority exercises limited self-government in parts of the West Bank",
        "headOfState": "President Mahmoud Abbas",
        "headOfGovernment": "Prime Minister Mohammad Mustafa (since March 2024)",
        "politicalParties": "",
        "administrativeDivisions": "",
        "legislature": "",
        "mostRecentElectionDate": "",
        "militaryBranches": "No conventional military; Palestinian Authority maintains security and police forces operating in parts of the West Bank (CIA Factbook West Bank profile; 2024 source data).",
        "militaryPersonnel": "Approximately 28,000 active PA police/security personnel, including about 11,500 National Security Forces (2024 estimate; CIA Factbook West Bank profile).",
        "militaryExpenditures": "Not available in source",
        "militaryEquipment": "",
        "militaryServiceAge": "",
        "militaryDeployments": "",
    }
    if len(result) != 195:
        raise ValueError(f"Expected 195 country records, found {len(result)}. Refusing to write partial export.")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return result


def chunks(text: str, limit: int = 3800) -> list[str]:
    if len(text) <= limit:
        return [text]
    parts: list[str] = []
    remaining = text
    while len(remaining) > limit:
        cut = max(remaining.rfind("\n", 0, limit), remaining.rfind(". ", 0, limit), remaining.rfind("; ", 0, limit))
        if cut < limit // 2:
            cut = remaining.rfind(" ", 0, limit)
        if cut <= 0:
            cut = limit
        else:
            cut += 1
        parts.append(remaining[:cut].strip())
        remaining = remaining[cut:].strip()
    if remaining:
        parts.append(remaining)
    return parts


def translate_database(source_path: Path, output_path: Path, delay: float, retries: int) -> None:
    try:
        from deep_translator import GoogleTranslator
    except ImportError as exc:
        raise SystemExit("Missing dependency. Run: python -m pip install deep-translator") from exc

    source: dict[str, Any] = json.loads(source_path.read_text(encoding="utf-8"))
    if len(source) != 195:
        raise ValueError(f"Expected 195 countries in {source_path}, found {len(source)}")
    translator = GoogleTranslator(source="en", target="my")
    translated: dict[str, dict[str, str]] = {}
    failures: dict[str, dict[str, str]] = {}
    cache: dict[str, str] = {}

    for index, (iso, record) in enumerate(source.items(), 1):
        print(f"[{index}/195] Translating {iso}...", flush=True)
        translated[iso] = {}
        for field in FIELDS:
            raw = record.get(field, "")
            if raw is None or not str(raw).strip() or str(raw).strip().lower() in {
                "data unavailable", "none", "null", "[object object]", "not available in source"
            }:
                translated[iso][field] = UNAVAILABLE
                continue
            text = html.unescape(str(raw))
            if text in cache:
                translated[iso][field] = cache[text]
                continue
            pieces: list[str] = []
            failed = False
            for piece in chunks(text):
                for attempt in range(retries):
                    try:
                        pieces.append(translator.translate(piece))
                        time.sleep(delay)
                        break
                    except Exception as exc:
                        if attempt + 1 == retries:
                            failed = True
                            failures.setdefault(iso, {})[field] = f"{type(exc).__name__}: {exc}"
                            pieces.append(FAILED)
                        else:
                            time.sleep(min(2 ** (attempt + 1), 15))
            value = "\n".join(pieces)
            value = value.translate(str.maketrans("0123456789", "၀၁၂၃၄၅၆၇၈၉"))
            if failed:
                # Never silently ship untranslated English as if it were Burmese.
                value = value.replace(FAILED, FAILED)
            cache[text] = value
            translated[iso][field] = value

        # Checkpoint after each country so interrupted runs can be recovered.
        output_path.parent.mkdir(parents=True, exist_ok=True)
        output_path.write_text(json.dumps(translated, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    FAILURES.write_text(json.dumps(failures, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Created {output_path} ({len(translated)} countries). Failed fields: {sum(map(len, failures.values()))}")


def main() -> None:
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="command", required=True)
    export = sub.add_parser("export", help="Export all 195 source records from WorldPoliticalData.kt")
    export.add_argument("--output", type=Path, default=DEFAULT_EN)
    translate = sub.add_parser("translate", help="Translate exported English JSON to Burmese")
    translate.add_argument("--input", type=Path, default=DEFAULT_EN)
    translate.add_argument("--output", type=Path, default=DEFAULT_MY)
    translate.add_argument("--delay", type=float, default=0.4)
    translate.add_argument("--retries", type=int, default=3)
    args = parser.parse_args()
    if args.command == "export":
        records = export_english(args.output)
        print(f"Exported {len(records)} countries to {args.output}")
    else:
        translate_database(args.input, args.output, args.delay, args.retries)


if __name__ == "__main__":
    main()

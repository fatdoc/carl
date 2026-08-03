#!/usr/bin/env python3
"""Build and validate local navigation for downloaded doc.iocoder.cn pages."""

from __future__ import annotations

import argparse
import hashlib
import html
import json
import os
import re
import shutil
import sys
from collections import Counter, defaultdict
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import quote, unquote, urljoin, urlsplit, urlunsplit

ROOT = Path(__file__).resolve().parent.parent
DOCS_ROOT = ROOT / "docs"
MANIFEST_PATH = ROOT / "offline-manifest.json"
REPORT_PATH = ROOT / "offline-report.json"
CHECK_PATH = ROOT / "offline-link-check.json"
INDEX_PATH = ROOT / "index.html"
BACKUP_ROOT = ROOT / ".offline-backup"
SITE_HOST = "doc.iocoder.cn"
SCRIPT_VERSION = 2
SECTION_ORDER = [
    "萌新必读", "后端手册", "中间件手册", "工作流手册", "大屏手册", "支付手册", "会员手册", "商城手册",
    "ERP 手册", "CRM 手册", "AI 大模型手册", "IoT 物联网手册", "MES 手册", "WMS 手册",
    "IM即时通讯手册", "公众号手册", "系统手册", "运维手册", "前端手册 Vue 3.x", "前端手册 Vben 5.x",
    "前端手册 Vue 2.x", "前端手册 Admin Uniapp", "更新日志",
]

URL_LINE_RE = re.compile(r"^\s*url:\s*(https?://doc\.iocoder\.cn/\S+)\s*$", re.MULTILINE)
CANONICAL_RE = re.compile(r"<link\b[^>]*\brel\s*=\s*(['\"])canonical\1[^>]*\bhref\s*=\s*(['\"])(.*?)\2[^>]*>|<link\b[^>]*\bhref\s*=\s*(['\"])(.*?)\4[^>]*\brel\s*=\s*(['\"])canonical\5[^>]*>", re.IGNORECASE)
OG_URL_RE = re.compile(r"<meta\b[^>]*(?:\bproperty|\bname)\s*=\s*(['\"])(?:og:url|url)\1[^>]*\bcontent\s*=\s*(['\"])(.*?)\2[^>]*>|<meta\b[^>]*\bcontent\s*=\s*(['\"])(.*?)\4[^>]*(?:\bproperty|\bname)\s*=\s*(['\"])(?:og:url|url)\5[^>]*>", re.IGNORECASE)
TITLE_RE = re.compile(r"<title[^>]*>(.*?)</title>", re.IGNORECASE | re.DOTALL)
H1_RE = re.compile(r"<h1\b[^>]*>(.*?)</h1>", re.IGNORECASE | re.DOTALL)
ANCHOR_TAG_RE = re.compile(r"<a\b[^>]*>", re.IGNORECASE)
HREF_RE = re.compile(r"(?:\bhref\s*=\s*(['\"])(.*?)\1|\bhref\s*=([^\s>\"']+))", re.IGNORECASE | re.DOTALL)
ANCHOR_ID_RE = re.compile(r"\b(?:id|name)\s*=\s*(['\"])(.*?)\1", re.IGNORECASE | re.DOTALL)
DOWNLOAD_TIME_RE = re.compile(
    r"\((\d{1,2})_(\d{1,2})_(\d{4})\s+(\d{1,2})[：:](\d{2})[：:](\d{2})\s+([AP]M)\)\.html$",
    re.IGNORECASE,
)


def now() -> str:
    return datetime.now(timezone.utc).isoformat().replace("+00:00", "Z")


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def html_files() -> list[Path]:
    if not DOCS_ROOT.is_dir():
        raise SystemExit("未找到 docs/，请先运行 migrate-layout。")
    return sorted(DOCS_ROOT.rglob("*.html"))


def module_directories() -> list[Path]:
    return [ROOT / section for section in SECTION_ORDER]


def migrate_layout() -> None:
    if DOCS_ROOT.exists():
        raise SystemExit("docs/ 已存在，拒绝合并或覆盖。")
    modules = module_directories()
    missing = [path.name for path in modules if not path.is_dir()]
    if missing:
        raise SystemExit(f"缺少模块目录：{', '.join(missing)}")
    page_count = sum(1 for module in modules for _ in module.rglob("*.html"))
    if page_count != 349:
        raise SystemExit(f"预检失败：模块 HTML 数为 {page_count}，预期为 349。")
    dmg = ROOT / "萌新必读" / "WeCom_5.0.9.99905_Apple.dmg"
    if not dmg.is_file():
        raise SystemExit("预检失败：未找到 萌新必读/WeCom_5.0.9.99905_Apple.dmg。")
    dmg_size = dmg.stat().st_size
    manifest = load_manifest()
    if len(manifest.get("pages", {})) != page_count or manifest.get("conflicts") or manifest.get("unresolvedPages"):
        raise SystemExit("预检失败：offline-manifest.json 与当前页面状态不一致。")
    if CHECK_PATH.exists():
        check = json.loads(CHECK_PATH.read_text(encoding="utf-8"))
        if check.get("brokenLocalLinkCount") or check.get("remainingResolvableOnlineLinkCount"):
            raise SystemExit("预检失败：现有离线链接检查未通过。")
    DOCS_ROOT.mkdir()
    for module in modules:
        shutil.move(str(module), str(DOCS_ROOT / module.name))
    moved_pages = len(list(DOCS_ROOT.rglob("*.html")))
    moved_dmg = DOCS_ROOT / "萌新必读" / dmg.name
    if moved_pages != page_count or not moved_dmg.is_file() or moved_dmg.stat().st_size != dmg_size:
        raise SystemExit("迁移后的完整性检查失败，请立即检查 docs/ 目录。")
    print(f"已将 {len(modules)} 个模块迁移到 docs/，HTML 页面 {moved_pages} 个。")


def strip_markup(value: str) -> str:
    return re.sub(r"\s+", " ", re.sub(r"<[^>]+>", "", html.unescape(value))).strip()


def normalize_doc_url(value: str) -> tuple[str | None, str]:
    value = html.unescape(value).strip()
    if value.startswith("//"):
        value = "https:" + value
    parsed = urlsplit(value)
    if parsed.scheme not in {"http", "https"} or parsed.hostname != SITE_HOST:
        return None, parsed.fragment
    path = unquote(parsed.path or "/")
    if not path.endswith("/"):
        path += "/"
    path = quote(path, safe="/%:@!$&'()*+,;=~-._")
    query = parsed.query
    return urlunsplit(("https", SITE_HOST, path, query, "")), parsed.fragment


def extract_source_url(content: str) -> tuple[str | None, str | None]:
    sample = content[:16384]
    match = URL_LINE_RE.search(sample)
    if match:
        normalized, _ = normalize_doc_url(match.group(1))
        if normalized:
            return normalized, "url-line"
    match = CANONICAL_RE.search(sample)
    if match:
        candidate = match.group(3) or match.group(4)
        normalized, _ = normalize_doc_url(candidate)
        if normalized:
            return normalized, "canonical"
    match = OG_URL_RE.search(sample)
    if match:
        candidate = match.group(3) or match.group(4)
        normalized, _ = normalize_doc_url(candidate)
        if normalized:
            return normalized, "og-url"
    return None, None


def extract_title(content: str, fallback: str) -> str:
    match = TITLE_RE.search(content[:65536])
    if match:
        title = strip_markup(match.group(1)).replace("｜ ruoyi-vue-pro 开发指南", "").strip()
        if title:
            return title
    match = H1_RE.search(content)
    if match:
        title = strip_markup(match.group(1))
        if title:
            return title
    return fallback


def href_value(match: re.Match[str]) -> str:
    return match.group(2) if match.group(1) else match.group(3)


def link_values(content: str) -> list[str]:
    values: list[str] = []
    for tag in ANCHOR_TAG_RE.findall(content):
        match = HREF_RE.search(tag)
        if match:
            values.append(html.unescape(href_value(match)).strip().strip("'\""))
    return values


def build_manifest() -> tuple[dict, dict]:
    candidates: dict[str, list[dict]] = defaultdict(list)
    unresolved_pages: list[dict] = []
    for path in html_files():
        content = path.read_text(encoding="utf-8", errors="replace")
        source_url, source = extract_source_url(content)
        relative = path.relative_to(ROOT).as_posix()
        module_relative = path.relative_to(DOCS_ROOT)
        record = {
            "localPath": relative,
            "title": extract_title(content, path.stem),
            "section": module_relative.parts[0],
            "sectionPath": (DOCS_ROOT / module_relative.parts[0]).relative_to(ROOT).as_posix(),
            "sourceUrl": source,
            "sha256": sha256(path),
        }
        if source_url:
            candidates[source_url].append(record)
        else:
            unresolved_pages.append(record)

    pages: dict[str, dict] = {}
    conflicts: list[dict] = []
    for source_url, records in sorted(candidates.items()):
        if len(records) == 1:
            pages[source_url] = records[0]
        else:
            conflicts.append({"url": source_url, "files": records})

    aliases: dict[str, str] = {}
    for source_url in pages:
        parsed = urlsplit(source_url)
        without_slash = urlunsplit((parsed.scheme, parsed.netloc, parsed.path.rstrip("/"), parsed.query, ""))
        if without_slash:
            aliases[without_slash] = source_url
        aliases[urlunsplit(("http", parsed.netloc, parsed.path, parsed.query, ""))] = source_url

    manifest = {
        "schemaVersion": 2,
        "scriptVersion": SCRIPT_VERSION,
        "siteOrigin": "https://doc.iocoder.cn",
        "generatedAt": now(),
        "pages": pages,
        "aliases": aliases,
        "conflicts": conflicts,
        "unresolvedPages": unresolved_pages,
    }
    report = build_report(manifest)
    return manifest, report


def is_local_html_href(value: str) -> bool:
    parsed = urlsplit(html.unescape(value).strip())
    return not parsed.scheme and parsed.path.lower().endswith(".html")


def resolve_internal_href(value: str, source_url: str | None) -> tuple[str | None, str]:
    value = html.unescape(value).strip()
    if not value or value.startswith("#"):
        return None, "same-page-or-empty"
    if value.startswith(("mailto:", "tel:", "javascript:", "data:")):
        return None, "non-web"
    absolute = urljoin(source_url or "https://doc.iocoder.cn/", value)
    normalized, fragment = normalize_doc_url(absolute)
    if not normalized:
        return None, "external"
    return normalized + ("#" + fragment if fragment else ""), "internal"


def build_report(manifest: dict) -> dict:
    internal_refs: Counter[str] = Counter()
    references: dict[str, list[str]] = defaultdict(list)
    external_count = 0
    unresolved_relative: list[dict] = []
    all_pages = dict(manifest["pages"])
    for source_url, page in all_pages.items():
        path = ROOT / page["localPath"]
        content = path.read_text(encoding="utf-8", errors="replace")
        for href in link_values(content):
            if is_local_html_href(href):
                continue
            resolved, category = resolve_internal_href(href, source_url)
            if category == "internal" and resolved:
                key = resolved.split("#", 1)[0]
                internal_refs[key] += 1
                if len(references[key]) < 20:
                    references[key].append(page["localPath"])
            elif category == "external":
                external_count += 1
            elif category == "same-page-or-empty" and href and not href.startswith("#"):
                unresolved_relative.append({"file": page["localPath"], "href": href})

    missing = [
        {"url": url, "references": count, "sampleFiles": references[url]}
        for url, count in sorted(internal_refs.items())
        if url not in all_pages and url not in manifest["aliases"]
    ]
    return {
        "schemaVersion": 1,
        "generatedAt": now(),
        "pageCount": len(html_files()),
        "mappedPageCount": len(all_pages),
        "conflictCount": len(manifest["conflicts"]),
        "unresolvedPageCount": len(manifest["unresolvedPages"]),
        "internalTargetCount": len(internal_refs),
        "internalReferenceCount": sum(internal_refs.values()),
        "localTargetCount": sum(count for url, count in internal_refs.items() if url in all_pages or url in manifest["aliases"]),
        "missingInternalTargets": missing,
        "missingInternalTargetCount": len(missing),
        "externalAnchorCount": external_count,
        "unresolvedRelativeLinks": unresolved_relative,
    }


def load_manifest() -> dict:
    if not MANIFEST_PATH.exists():
        raise SystemExit("未找到 offline-manifest.json，请先运行 scan。")
    return json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))


def target_for_url(manifest: dict, normalized: str) -> dict | None:
    pages = manifest["pages"]
    if normalized in pages:
        return pages[normalized]
    alias = manifest.get("aliases", {}).get(normalized)
    return pages.get(alias) if alias else None


def local_href(source_path: Path, target_path: Path, fragment: str) -> str:
    if source_path == target_path:
        return "#" + fragment if fragment else ""
    relative = os.path.relpath(target_path, source_path.parent).replace(os.sep, "/")
    encoded = quote(relative, safe="/%:@!$&'()*+,;=~-._")
    return encoded + ("#" + fragment if fragment else "")


def rewrite_content(content: str, source_path: Path, source_url: str, manifest: dict) -> tuple[str, Counter[str]]:
    changes: Counter[str] = Counter()

    def replace_tag(tag_match: re.Match[str]) -> str:
        tag = tag_match.group(0)
        href_match = HREF_RE.search(tag)
        if not href_match:
            return tag
        original = html.unescape(href_value(href_match)).strip().strip("'\"")
        if is_local_html_href(original):
            return tag
        resolved, category = resolve_internal_href(original, source_url)
        if category != "internal" or not resolved:
            if category == "external":
                changes["externalPreserved"] += 1
            return tag
        normalized, _, fragment = resolved.partition("#")
        target = target_for_url(manifest, normalized)
        if not target:
            changes["missingInternalPreserved"] += 1
            return tag
        target_path = ROOT / target["localPath"]
        replacement = local_href(source_path, target_path, fragment)
        if replacement == original:
            return tag
        changes["localized"] += 1
        value_group = 2 if href_match.group(1) else 3
        start, end = href_match.span(value_group)
        return tag[:start] + replacement + tag[end:]

    return ANCHOR_TAG_RE.sub(replace_tag, content), changes


def download_timestamp(page: dict) -> datetime:
    match = DOWNLOAD_TIME_RE.search(page["localPath"])
    if not match:
        return datetime.max
    month, day, year, hour, minute, second, meridiem = match.groups()
    hour_value = int(hour) % 12 + (12 if meridiem.upper() == "PM" else 0)
    return datetime(int(year), int(month), int(day), hour_value, int(minute), int(second))


def generate_index(manifest: dict, report: dict) -> None:
    groups: dict[str, list[dict]] = defaultdict(list)
    for page in manifest["pages"].values():
        groups[page["section"]].append(page)
    ordered_sections = [section for section in SECTION_ORDER if section in groups]
    ordered_sections.extend(sorted(section for section in groups if section not in SECTION_ORDER))
    cards = []
    for position, section in enumerate(ordered_sections, start=1):
        pages = groups[section]
        pages.sort(key=lambda item: (download_timestamp(item), item["title"].casefold()))
        links = "\n".join(
            f'<li data-title="{html.escape(page["title"], quote=True)}"><a href="{quote(page["localPath"], safe="/%:@!$&\'()*+,;=~-._")}">{html.escape(page["title"])}</a></li>'
            for page in pages
        )
        cards.append(f'''<article class="module-card" data-section="{html.escape(section, quote=True)}">
<button class="module-toggle" type="button" aria-expanded="false" aria-controls="module-{position}">
<span class="module-number">{position:02d}</span>
<span class="module-name">{html.escape(section)}</span>
<span class="module-count">{len(pages)}<small>篇</small></span>
<span class="module-arrow" aria-hidden="true">↘</span>
</button>
<div class="module-pages" id="module-{position}" hidden><ul>{links}</ul></div>
</article>''')
    document = f'''<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>ruoyi-vue-pro 开发指南 · 离线文档</title>
<style>
:root {{ --ink:#19262f; --muted:#63727d; --paper:#f3f6f4; --card:#ffffff; --rule:#d9e1df; --accent:#0f766e; --accent-soft:#dff3ed; --focus:#ec7a3a; font-family:"Avenir Next","PingFang SC","Microsoft YaHei",sans-serif; color:var(--ink); background:var(--paper); }}
* {{ box-sizing:border-box; }} body {{ margin:0; min-width:320px; }} main {{ max-width:960px; margin:0 auto; padding:36px 28px 64px; }}
.masthead {{ display:grid; grid-template-columns:minmax(0,1fr) auto; gap:28px; align-items:end; border-bottom:1px solid var(--ink); padding-bottom:24px; }}
.eyebrow {{ margin:0 0 10px; color:var(--accent); font:700 12px/1.1 ui-monospace,SFMono-Regular,Menlo,monospace; letter-spacing:.12em; }} h1 {{ margin:0; font-size:clamp(30px,4vw,54px); letter-spacing:-.055em; line-height:.98; }}
.summary {{ margin:14px 0 0; max-width:620px; color:var(--muted); line-height:1.6; }} .summary strong {{ color:var(--ink); }}
.search-wrap {{ width:min(350px,100%); }} label {{ display:block; margin-bottom:8px; color:var(--muted); font-size:13px; }} input {{ width:100%; padding:12px 14px; border:1px solid var(--rule); border-radius:0; background:var(--card); color:var(--ink); font:inherit; outline:none; }} input:focus {{ border-color:var(--focus); box-shadow:3px 3px 0 var(--focus); }}
.module-grid {{ display:grid; grid-template-columns:1fr; gap:10px; margin-top:24px; }} .module-card {{ min-width:0; overflow:hidden; border:1px solid var(--rule); border-radius:14px; background:var(--card); box-shadow:0 1px 2px rgba(25,38,47,.04); transition:border-color .18s ease,box-shadow .18s ease,transform .18s ease; }} .module-card:hover {{ border-color:var(--accent); box-shadow:0 8px 22px rgba(15,118,110,.1); transform:translateY(-1px); }}
.module-toggle {{ display:grid; grid-template-columns:48px minmax(0,1fr) auto 22px; gap:14px; align-items:center; width:100%; min-height:70px; padding:12px 18px; border:0; background:transparent; color:inherit; cursor:pointer; font:inherit; text-align:left; }} .module-toggle:focus-visible {{ outline:3px solid var(--focus); outline-offset:-3px; }}
.module-number {{ display:grid; place-items:center; width:36px; height:36px; border-radius:50%; background:var(--accent-soft); color:var(--accent); font:700 12px ui-monospace,SFMono-Regular,Menlo,monospace; }} .module-name {{ overflow:hidden; font-size:18px; font-weight:700; text-overflow:ellipsis; white-space:nowrap; }} .module-count {{ color:var(--accent); font:700 22px/.9 ui-monospace,SFMono-Regular,Menlo,monospace; }} .module-count small {{ color:var(--muted); font:500 11px/1 sans-serif; }} .module-arrow {{ color:var(--muted); font-size:20px; transition:transform .18s ease; }}
.module-card.is-open {{ border-color:var(--accent); }} .module-card.is-open .module-arrow {{ color:var(--accent); transform:rotate(45deg); }} .module-pages {{ border-top:1px solid var(--rule); padding:14px 16px 16px; }} .module-pages ul {{ display:grid; grid-template-columns:1fr; gap:7px; margin:0; padding:0; list-style:none; }} .module-pages li {{ min-width:0; }} .module-pages a {{ display:block; overflow:hidden; color:#24524d; font-size:14px; line-height:1.45; text-decoration:none; text-overflow:ellipsis; white-space:nowrap; }} .module-pages a:hover {{ color:var(--accent); text-decoration:underline; }}
.module-card.hidden {{ display:none; }} .empty {{ display:none; margin:28px 0; color:var(--muted); }} .empty.visible {{ display:block; }}
@media (max-width:620px) {{ main {{ padding:26px 16px 48px; }} .masthead {{ grid-template-columns:1fr; gap:20px; }} .search-wrap {{ width:100%; }} .module-toggle {{ grid-template-columns:44px minmax(0,1fr) auto 18px; gap:8px; padding:12px 14px; }} .module-name {{ font-size:16px; }} .module-pages ul {{ grid-template-columns:1fr; }} }}
@media (prefers-reduced-motion:reduce) {{ *,*::before,*::after {{ transition:none!important; }} }}
</style>
</head>
<body><main>
<header class="masthead"><div><p class="eyebrow">OFFLINE FIELD GUIDE · {len(ordered_sections):02d} MODULES</p><h1>ruoyi-vue-pro 开发指南</h1><p class="summary">本地收录 <strong>{report["mappedPageCount"]} 篇</strong> 文档。按模块展开阅读；当前离线包未包含 {report["missingInternalTargetCount"]} 个站内目标。</p></div><div class="search-wrap"><label for="search">按模块或文章标题检索</label><input id="search" type="search" placeholder="例如：工作流、部署、租户" autocomplete="off"></div></header>
<section class="module-grid" id="modules" aria-label="文档模块">{''.join(cards)}</section><p class="empty" id="empty">未找到匹配的模块或文章。</p>
<script>
const cards=[...document.querySelectorAll('.module-card')]; const search=document.getElementById('search'); const empty=document.getElementById('empty');
function toggle(card, open) {{ const panel=card.querySelector('.module-pages'); card.classList.toggle('is-open',open); card.querySelector('.module-toggle').setAttribute('aria-expanded',open); panel.hidden=!open; }}
cards.forEach(card=>card.querySelector('.module-toggle').addEventListener('click',()=>toggle(card,!card.classList.contains('is-open'))));
search.addEventListener('input',()=>{{ const q=search.value.trim().toLocaleLowerCase(); let count=0; cards.forEach(card=>{{ const section=card.dataset.section.toLocaleLowerCase(); const items=[...card.querySelectorAll('li')]; const sectionMatch=section.includes(q); const matching=items.filter(item=>item.dataset.title.toLocaleLowerCase().includes(q)); items.forEach(item=>item.hidden=Boolean(q)&&!sectionMatch&&!matching.includes(item)); const show=!q||sectionMatch||matching.length; card.classList.toggle('hidden',!show); if(q&&show) toggle(card,true); if(!q) {{ items.forEach(item=>item.hidden=false); toggle(card,false); }} if(show) count++; }}); empty.classList.toggle('visible',!count); }});
</script></main></body></html>'''
    INDEX_PATH.write_text(document, encoding="utf-8")


def scan() -> None:
    manifest, report = build_manifest()
    MANIFEST_PATH.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    REPORT_PATH.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"已扫描 {report['pageCount']} 个页面：映射 {report['mappedPageCount']}，冲突 {report['conflictCount']}，未识别 {report['unresolvedPageCount']}。")
    print(f"站内目标 {report['internalTargetCount']}，可本地化引用 {report['localTargetCount']}，缺失目标 {report['missingInternalTargetCount']}。")


def build_index() -> None:
    manifest = load_manifest()
    report = json.loads(REPORT_PATH.read_text(encoding="utf-8")) if REPORT_PATH.exists() else build_report(manifest)
    generate_index(manifest, report)
    print(f"已生成 {INDEX_PATH.name}。")


def backup_for(source: Path) -> Path:
    relative = source.relative_to(ROOT)
    destination = BACKUP_ROOT / relative
    if destination.exists():
        return destination
    if relative.parts and relative.parts[0] == "docs":
        legacy = BACKUP_ROOT.joinpath(*relative.parts[1:])
        if legacy.exists():
            return legacy
    return destination


def backup_files(files: list[Path]) -> dict[str, str]:
    hashes: dict[str, str] = {}
    for source in files:
        relative = source.relative_to(ROOT)
        destination = backup_for(source)
        destination.parent.mkdir(parents=True, exist_ok=True)
        if not destination.exists():
            shutil.copy2(source, destination)
        hashes[relative.as_posix()] = sha256(destination)
    return hashes


def rewrite(dry_run: bool) -> None:
    manifest = load_manifest()
    if manifest["conflicts"] or manifest["unresolvedPages"]:
        raise SystemExit("映射存在冲突或未识别页面，拒绝改写。请先检查 offline-manifest.json。")
    files = html_files()
    originals = backup_files(files) if not dry_run else {path.relative_to(ROOT).as_posix(): sha256(path) for path in files}
    totals: Counter[str] = Counter()
    file_changes: list[dict] = []
    for path in files:
        source_url, _ = extract_source_url(path.read_text(encoding="utf-8", errors="replace"))
        if not source_url:
            continue
        original = path.read_text(encoding="utf-8", errors="replace")
        updated, changes = rewrite_content(original, path, source_url, manifest)
        totals.update(changes)
        if changes["localized"]:
            file_changes.append({"file": path.relative_to(ROOT).as_posix(), "localized": changes["localized"]})
            if not dry_run:
                path.write_text(updated, encoding="utf-8")
    result = {
        "schemaVersion": 1,
        "generatedAt": now(),
        "mode": "dry-run" if dry_run else "rewrite",
        "totals": dict(totals),
        "filesChanged": file_changes,
        "sourceBackupSha256": originals,
        "manifestSha256": sha256(MANIFEST_PATH),
    }
    output_path = ROOT / ("offline-rewrite-dry-run.json" if dry_run else "offline-rewrite.json")
    output_path.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"{'预演' if dry_run else '已'}本地化 {totals['localized']} 个链接，影响 {len(file_changes)} 个页面。")
    print(f"未下载站内链接保留线上地址：{totals['missingInternalPreserved']}。报告：{output_path.name}")


def ids_in_file(path: Path) -> set[str]:
    content = path.read_text(encoding="utf-8", errors="replace")
    return {html.unescape(match.group(2)) for match in ANCHOR_ID_RE.finditer(content)}


def verify() -> None:
    manifest = load_manifest()
    broken: list[dict] = []
    anchors_missing: list[dict] = []
    online_resolved: list[dict] = []
    external_before: list[dict] = []
    for path in html_files():
        content = path.read_text(encoding="utf-8", errors="replace")
        for href in link_values(content):
            if href.startswith(("http://", "https://", "//")):
                normalized, _ = normalize_doc_url(href)
                if normalized and target_for_url(manifest, normalized):
                    online_resolved.append({"file": path.relative_to(ROOT).as_posix(), "href": href})
                continue
            if href.startswith(("#", "mailto:", "tel:", "javascript:", "data:")) or not href:
                continue
            parsed = urlsplit(href)
            target = (path.parent / unquote(parsed.path)).resolve()
            if not target.exists():
                broken.append({"file": path.relative_to(ROOT).as_posix(), "href": href})
                continue
            if parsed.fragment and unquote(parsed.fragment) not in ids_in_file(target):
                anchors_missing.append({"file": path.relative_to(ROOT).as_posix(), "href": href})
    report = {
        "schemaVersion": 1,
        "generatedAt": now(),
        "brokenLocalLinks": broken,
        "brokenLocalLinkCount": len(broken),
        "missingAnchors": anchors_missing,
        "missingAnchorCount": len(anchors_missing),
        "remainingResolvableOnlineLinks": online_resolved,
        "remainingResolvableOnlineLinkCount": len(online_resolved),
    }
    CHECK_PATH.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"本地断链 {len(broken)}，缺失锚点 {len(anchors_missing)}，仍可本地化的在线链接 {len(online_resolved)}。")
    if broken or online_resolved:
        raise SystemExit("验证未通过，请查看 offline-link-check.json。")


def rollback() -> None:
    if not BACKUP_ROOT.exists():
        raise SystemExit("未找到 .offline-backup，无法回滚。")
    restored = 0
    for backup in BACKUP_ROOT.rglob("*.html"):
        relative = backup.relative_to(BACKUP_ROOT)
        if relative.parts[0] == "docs":
            destination = ROOT / relative
        elif relative.parts[0] in SECTION_ORDER:
            destination = DOCS_ROOT / relative
        else:
            continue
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(backup, destination)
        restored += 1
    print(f"已恢复 {restored} 个页面到 docs/。")


def main() -> None:
    parser = argparse.ArgumentParser(description="构建 ruoyi-vue-pro 离线导航")
    parser.add_argument("command", choices=["scan", "build-index", "rewrite", "verify", "rollback", "migrate-layout", "all"])
    parser.add_argument("--dry-run", action="store_true", help="仅预演 rewrite，不写入 HTML")
    args = parser.parse_args()
    if args.command == "scan":
        scan()
    elif args.command == "build-index":
        build_index()
    elif args.command == "rewrite":
        rewrite(args.dry_run)
    elif args.command == "verify":
        verify()
    elif args.command == "rollback":
        rollback()
    elif args.command == "migrate-layout":
        migrate_layout()
    else:
        scan()
        build_index()
        rewrite(args.dry_run)
        if not args.dry_run:
            verify()


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Sync the current DriveCast Android instrument catalog and product summaries."""
from __future__ import annotations
import argparse
import html
import json
from pathlib import Path
import re
import sys

BEGIN_MD, END_MD = '<!-- BEGIN VEHICLE_TABLE -->', '<!-- END VEHICLE_TABLE -->'
BEGIN_SUMMARY, END_SUMMARY = '<!-- BEGIN ANDROID_BRANDS -->', '<!-- END ANDROID_BRANDS -->'
BEGIN_HTML, END_HTML = '<!-- BEGIN GENERATED_MODELS -->', '<!-- END GENERATED_MODELS -->'


def source_catalog(root: Path) -> dict[str, tuple[str, str]]:
    source = root / 'android/app/src/main/java/com/cyrin/drivecast'
    models = dict(re.findall(r'^\s*([A-Z][A-Z0-9_]+)\("([^"]+)"', (source / 'InstrumentOutput.kt').read_text(encoding='utf-8'), re.M))
    menu = (source / 'MainActivity.kt').read_text(encoding='utf-8').split('private val instrumentBrands = listOf(', 1)[1].split('\n)\n', 1)[0]
    result = {}
    for brand, ids in re.findall(r'"([^"]+)"\s+to\s+listOf\((.*?)\)', menu, re.S):
        for model_id in re.findall(r'InstrumentModel\.([A-Z0-9_]+)', ids):
            if model_id in result:
                raise ValueError(f'Duplicate Android menu entry: {model_id}')
            result[model_id] = (brand, models[model_id])
    if set(result) != set(models) - {'BROWSER'}:
        raise ValueError('Android menu and instrument enum disagree')
    return result


def load_dataset(root: Path) -> dict:
    data = json.loads((root / 'docs/data/vehicles.json').read_text(encoding='utf-8'))
    if (data.get('schemaVersion'), data.get('product'), data.get('platform')) != (2, 'DriveCast', 'Android'):
        raise ValueError('Catalog must describe DriveCast Android, schema 2')
    expected, seen = source_catalog(root), set()
    for v in data['vehicles']:
        for field in ('id', 'brand', 'brandEn', 'models', 'modelsEn', 'menuTitle', 'status', 'statusLabel', 'statusLabelEn',
                      'connection', 'connectionEn', 'codec', 'transport', 'notes', 'notesEn', 'docPath', 'docPathEn'):
            if not isinstance(v.get(field), str) or not v[field].strip():
                raise ValueError(f"Profile {v.get('id')} needs {field}")
        model_id = v['id']
        if model_id in seen or expected.get(model_id) != (v['brand'], v['menuTitle']):
            raise ValueError(f'Catalog does not match the Android menu: {model_id}')
        seen.add(model_id)
        if v['status'] != ('实验' if '实验' in v['menuTitle'] else '已有适配'):
            raise ValueError(f'Catalog changes the menu status: {model_id}')
        for field in ('width', 'height', 'fps'):
            if not isinstance(v.get(field), int) or v[field] <= 0:
                raise ValueError(f'Invalid {field} for {model_id}')
        for field in ('docPath', 'docPathEn'):
            if not (root / v[field].split('#', 1)[0]).is_file():
                raise ValueError(f"Missing guide: {v[field]}")
    if seen != set(expected):
        raise ValueError('Catalog misses Android menu entries: ' + ', '.join(sorted(set(expected) - seen)))
    return data


def escape_md(value: str) -> str:
    return value.replace('|', '\\|').replace('\n', ' ')


def render_markdown_table(data: dict, english: bool = False) -> str:
    lines = ['| Brand | Android menu profile | Default output | Status | Connection and scope |' if english else
             '| 品牌 | Android 菜单档位 | 默认投屏参数 | 状态 | 连接与范围 |', '| --- | --- | --- | --- | --- |']
    for v in data['vehicles']:
        brand, model = (v['brandEn'], v['modelsEn']) if english else (v['brand'], v['menuTitle'])
        status = v['statusLabelEn' if english else 'statusLabel']
        conn, note = (v['connectionEn'], v['notesEn']) if english else (v['connection'], v['notes'])
        guide = v['docPathEn' if english else 'docPath']
        label = 'Guide' if english else '连接说明'
        codec = 'H.264' if v['codec'] == 'H264' else v['codec']
        output = f"{v['width']}×{v['height']} · {v['fps']} FPS · {codec}"
        cells = (brand, model, output, status, conn + '. ' + note if english else conn + '。' + note)
        relative_guide = guide.removeprefix('docs/')
        lines.append('| ' + ' | '.join(escape_md(c) for c in cells) + f' [{label}]({relative_guide}) |')
    return '\n'.join(lines)


def render_brand_summary(data: dict, english: bool = False) -> str:
    groups = {}
    for v in data['vehicles']:
        groups.setdefault(v['brand'], []).append(v)
    lines = ['| Brand | Included models / display profiles |' if english else '| 品牌 | 内置型号与仪表档位 |', '| --- | --- |']
    for entries in groups.values():
        brand = entries[0]['brandEn' if english else 'brand']
        models = ('; ' if english else '；').join(v['modelsEn' if english else 'models'] for v in entries)
        lines.append(f'| **{escape_md(brand)}** | {escape_md(models)} |')
    return '\n'.join(lines)


def render_pages_html(data: dict) -> str:
    base, rows = data['repositoryBlobBase'].rstrip('/') + '/', []
    for v in data['vehicles']:
        esc = lambda value: html.escape(str(value), quote=True)
        output = f"{v['width']}×{v['height']} · {v['fps']} FPS · {v['codec']}"
        cls = 'test' if v['status'] == '实验' else ''
        rows.append(f'<li class="model" data-status="{esc(v["status"])}"><div class="model-main">'
                    f'<div class="model-name"><span class="model-brand">{esc(v["brand"])}</span>'
                    f'<strong>{esc(v["models"])}</strong></div><dl class="model-meta">'
                    f'<div><dt>连接</dt><dd>{esc(v["connection"])}</dd></div>'
                    f'<div><dt>默认输出</dt><dd>{esc(output)}</dd></div></dl></div>'
                    f'<span class="state {cls}">{esc(v["statusLabel"])}</span>'
                    f'<details class="model-details"><summary>适配说明</summary><p>{esc(v["notes"])} '
                    f'<a class="text-link" href="{esc(base + v["docPath"])}">连接说明</a></p></details></li>')
    return '\n'.join(rows)


def replace_block(content: str, begin: str, end: str, replacement: str, label: str) -> str:
    if begin not in content or end not in content:
        raise ValueError(f'Missing markers {begin} .. {end} in {label}')
    pre, rest = content.split(begin, 1)
    _, post = rest.split(end, 1)
    return f'{pre}{begin}\n{replacement}\n{end}{post}'


def sync_file(path: Path, content: str, check_only: bool, dirty: list[str]) -> None:
    if path.read_text(encoding='utf-8') != content:
        if check_only:
            dirty.append(str(path))
        else:
            path.write_text(content, encoding='utf-8')


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--pages-dir', type=Path, help='Explicit GitHub Pages checkout to update')
    parser.add_argument('--check', action='store_true', help='Verify without modifying files')
    args = parser.parse_args()
    root, dirty = Path(__file__).resolve().parents[1], []
    data = load_dataset(root)
    for filename, english, begin, end, render in (
        ('docs/COMPATIBILITY-REFERENCE.md', False, BEGIN_MD, END_MD, render_markdown_table),
        ('docs/COMPATIBILITY-REFERENCE.en.md', True, BEGIN_MD, END_MD, render_markdown_table),
        ('README.md', False, BEGIN_SUMMARY, END_SUMMARY, render_brand_summary),
        ('README.en.md', True, BEGIN_SUMMARY, END_SUMMARY, render_brand_summary),
    ):
        path = root / filename
        updated = replace_block(path.read_text(encoding='utf-8'), begin, end, render(data, english), filename)
        sync_file(path, updated, args.check, dirty)
    if args.pages_dir is not None:
        sync_file(args.pages_dir / 'vehicles.json', json.dumps(data, ensure_ascii=False, indent=2) + '\n', args.check, dirty)
        path = args.pages_dir / 'index.html'
        updated = replace_block(path.read_text(encoding='utf-8'), BEGIN_HTML, END_HTML, render_pages_html(data), 'index.html')
        updated = re.sub(r'(<p class="model-count" id="model-matches" role="status">)显示 \d+ 条适配记录(</p>)',
                         rf"\g<1>显示 {len(data['vehicles'])} 条适配记录\g<2>", updated, count=1)
        sync_file(path, updated, args.check, dirty)
    if dirty:
        print('Out-of-sync Android instrument documents:\n' + '\n'.join(dirty), file=sys.stderr)
        return 1
    brands = len({v['brand'] for v in data['vehicles']})
    print(f"OK: {brands} brands and {len(data['vehicles'])} instrument profiles match the Android menu.")
    return 0


if __name__ == '__main__':
    raise SystemExit(main())

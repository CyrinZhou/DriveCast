#!/usr/bin/env python3
"""Regenerate the English receiver from the Chinese player and its translation map."""
import json,re
from pathlib import Path
root=Path(__file__).resolve().parents[1]
replacements=json.loads((root/'Tools/localization/browser.en.json').read_text(encoding='utf-8'))
s=(root/'App/BrowserReceiverPage.swift').read_text(encoding='utf-8').split('#"""',1)[1].split('"""#',1)[0].strip()
for z,e in sorted(replacements.items(),key=lambda x:-len(x[0])):s=s.replace(z,e)
s=s.replace('lang="zh-CN"','lang="en"')
if re.search('[\u3400-\u9fff]', s):
 raise SystemExit('Untranslated browser text remains; update Tools/localization/browser.en.json before generating.')
p=root/'App/Localization/Receiver.en.html';p.write_text(s+'\n',encoding='utf-8')

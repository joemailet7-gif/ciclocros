"""Review only explicitly configured public feeds. Never publish without editorial verification."""
import json
import os
import re
import xml.etree.ElementTree as ET
from pathlib import Path
from urllib.parse import urlparse
from urllib.request import Request, urlopen

def candidates(data):
    if b'<!DOCTYPE' in data.upper() or b'<!ENTITY' in data.upper():
        raise ValueError('DTD')
    root = ET.fromstring(data)
    for item in root.iter():
        if item.tag.split('}')[-1] not in ('entry','item'):
            continue
        title = item.findtext('{*}title', '')
        if not re.search(r'cyclo[ -]?cross|ciclocr[oòó]s|veldrijden|x2o|superprestige', title, re.I):
            continue
        for link in item.findall('{*}link'):
            url = (link.get('href') or link.text or '').strip()
            if urlparse(url).scheme == 'https' and urlparse(url).hostname:
                yield url
                break

if __name__ == '__main__':
    known = {row['url'] for row in json.loads(Path('data/news.json').read_text(encoding='utf-8'))}
    found = set()
    for url in os.environ['CX_RSS'].split():
        if urlparse(url).scheme != 'https':
            raise ValueError('HTTPS')
        with urlopen(Request(url, headers={'User-Agent':'Ciclocros/2.0 RSS reader'}), timeout=12) as res:
            found.update(candidates(res.read(2_000_000)))
    Path('candidats.json').write_text(json.dumps(sorted(found-known), indent=2), encoding='utf-8')

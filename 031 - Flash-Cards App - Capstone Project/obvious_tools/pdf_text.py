#!/usr/bin/env python3
"""Minimal text extractor for Skia/PDF files (browser 'print to PDF') with ToUnicode maps. Usage: python3 -I pdf_text.py file.pdf"""
import re
import sys
import zlib

d = open(sys.argv[1], "rb").read()
objs = {}
for m in re.finditer(rb"(\d+) 0 obj(.*?)endobj", d, re.S):
    body = m.group(2)
    s = re.search(rb"stream\r?\n(.*)\r?\nendstream", body, re.S)
    data = s.group(1) if s else None
    if data is not None and b"FlateDecode" in body[:s.start()]:
        data = zlib.decompress(data)
    objs[int(m.group(1))] = (body[:s.start()] if s else body, data)


def cmap(data):
    mp = {}
    for blk in re.findall(rb"beginbfchar(.*?)endbfchar", data, re.S):
        for a, b in re.findall(rb"<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]+)>", blk):
            mp[int(a, 16)] = bytes.fromhex(b.decode()).decode("utf-16-be", "replace")
    for blk in re.findall(rb"beginbfrange(.*?)endbfrange", data, re.S):
        for a, b, c in re.findall(rb"<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]+)>\s*<([0-9A-Fa-f]+)>", blk):
            base = int(c, 16)
            for i in range(int(a, 16), int(b, 16) + 1):
                mp[i] = chr(base + i - int(a, 16))
    return mp


fonts = {}  # obj number of the font -> cmap
for n, (head, _) in objs.items():
    m = re.search(rb"/ToUnicode (\d+) 0 R", head)
    if m and int(m.group(1)) in objs:
        fonts[n] = cmap(objs[int(m.group(1))][1])
name_to_font = {}
for n, (head, _) in objs.items():
    for nm, num in re.findall(rb"/(F\d+) (\d+) 0 R", head):
        if int(num) in fonts:
            name_to_font[nm.decode()] = fonts[int(num)]

for n, (head, data) in sorted(objs.items()):
    if not data or b"BT" not in data:
        continue
    cur, out, lasty = {}, [], None
    for tok in re.finditer(rb"/(F\d+) [\d.]+ Tf|([\d.\-]+) ([\d.\-]+) Td|[\d.\-]+ [\d.\-]+ [\d.\-]+ [\d.\-]+ ([\d.\-]+) ([\d.\-]+) Tm|\[(.*?)\] TJ|<([0-9A-Fa-f]+)> Tj", data, re.S):
        if tok.group(1):
            cur = name_to_font.get(tok.group(1).decode(), {})
        elif tok.group(5):
            y = tok.group(5)
            if y != lasty:
                out.append("\n")
            lasty = y
        elif tok.group(6) is not None or tok.group(7):
            hexes = re.findall(rb"<([0-9A-Fa-f]+)>", tok.group(6)) if tok.group(6) is not None else [tok.group(7)]
            for h in hexes:
                for i in range(0, len(h), 4):
                    out.append(cur.get(int(h[i:i + 4], 16), "?"))
    print("".join(out))
    print("------ page ------")

#!/usr/bin/env python3
"""Append JPM2 fragments without rotating released addresses. Input: parser-exported JVM class keys."""
import argparse,re,secrets
from pathlib import Path
from generate import ROOT,HERE,make_entry,write_new
BASE=ROOT/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/jpm/JpmAddressData.java'
EXTRA=BASE.with_name('JpmAddressDataV7.java')
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--classes',type=Path,required=True);args=ap.parse_args()
    pattern=r'b\.add\("([^"]+)", "([^"]+)", "([^"]+)"\);'
    old={k:(h,d) for k,h,d in re.findall(pattern,BASE.read_text())}
    extra={k:(h,d) for k,h,d in re.findall(pattern,EXTRA.read_text())} if EXTRA.exists() else {}
    seen={h for h,d in list(old.values())+list(extra.values())}
    keys=set(args.classes.read_text().splitlines())|{f'floor:{n}:66' for n in range(11,41)}
    keys={k.strip() for k in keys if k.strip()}
    if any(not re.fullmatch(r'[A-Za-z0-9_.$:-]+',k) for k in keys):raise ValueError('Invalid key')
    for k in sorted(keys-old.keys()-extra.keys()):
        while True:
            h,d,_=make_entry(k,secrets.token_hex(8))
            if h not in seen:break
        extra[k]=(h,d);seen.add(h)
    rows=sorted(extra.items()); chunks=[rows[i:i+32] for i in range(0,len(rows),32)]
    lines=['// SPDX-License-Identifier: GPL-3.0-or-later','// Generated extension. Existing JPM2 address data is untouched.','package com.shatteredpixel.shatteredpixeldungeon.jpm;','final class JpmAddressDataV7 {','    static void load(JpmFragmentBook.Builder b) {']
    lines += [f'        load{i}(b);' for i in range(len(chunks))]+['    }']
    for i,ch in enumerate(chunks):
        lines += [f'    private static void load{i}(JpmFragmentBook.Builder b) {{']+[f'        b.add("{k}", "{h}", "{d}");' for k,(h,d) in ch]+['    }']
    lines+=['}'];write_new(EXTRA,'\n'.join(lines)+'\n');write_new(HERE/'keys.txt','\n'.join(sorted(set(old)|set(extra)))+'\n');print(f'Preserved {len(old)} base addresses; {len(extra)} extension addresses.')
if __name__=='__main__':main()

#!/usr/bin/env python3
"""Generate twelve pixel-art matrices and write only their atlas cells."""
from pathlib import Path
from PIL import Image,ImageDraw
import json
ROOT=Path(__file__).resolve().parents[2]; HERE=Path(__file__).parent
ATLAS=ROOT/'core/src/main/assets/sprites/items.png'
im=Image.open(ATLAS).convert('RGBA'); records={}
colors=['#79c6db','#77c07b','#e3b15e','#b8a6f1','#9299b0','#f18c69']
for i,c in enumerate(colors):
    a=Image.new('RGBA',(16,16));d=ImageDraw.Draw(a)
    d.ellipse((3,6,12,14),outline='#4d342b',width=2);d.ellipse((4,7,11,13),outline='#d4ab58',width=1)
    d.polygon([(5,3),(8,1),(11,3),(11,6),(8,8),(5,6)],fill=c,outline='#292638');d.point((7,3),fill='#f8e5c2');d.point((7,4),fill='#f8e5c2')
    records[981+i]=a
for i in range(6):
    a=Image.new('RGBA',(16,16));d=ImageDraw.Draw(a)
    d.rounded_rectangle((2,0,13,15),radius=1,fill='#ccb38d',outline='#49343d');d.rectangle((4,2,11,13),fill='#342b46')
    if i//2==0:
        d.ellipse((4,4,11,11),outline='#e7bf6d',width=1);d.line((7,4,7,11),fill='#e7bf6d');d.line((4,7,11,7),fill='#e7bf6d');d.point((7,7),fill='#fff4bb')
    elif i//2==1:
        d.polygon([(4,3),(6,5),(9,5),(11,3),(10,10),(8,12),(5,10)],fill='#b14c47');d.point((6,7),fill='#ffdb73');d.point((9,7),fill='#ffdb73')
    else:
        d.ellipse((4,3,11,10),fill='#b5c8ee');d.ellipse((7,2,12,8),fill='#342b46');d.point((5,12),fill='#d8bb72');d.point((10,11),fill='#d8bb72')
    if i%2:a=a.transpose(Image.Transpose.ROTATE_180)
    records[960+i]=a
out={}
for slot,a in records.items():
    x=slot%16*16;y=slot//16*16
    im.paste(a,(x,y));out[str(slot)]=[[list(a.getpixel((x,y))) for x in range(16)] for y in range(16)]
im.save(ATLAS);(HERE/'matrices.json').write_text(json.dumps(out,separators=(',',':'))+'\n')
preview=Image.new('RGBA',(6*16,2*16),'#222025')
for i in range(6):preview.alpha_composite(records[981+i],(i*16,0));preview.alpha_composite(records[960+i],(i*16,16))
preview.resize((576,192),Image.Resampling.NEAREST).save(HERE/'preview.png')

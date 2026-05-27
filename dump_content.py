# -*- coding: utf-8 -*-
from docx import Document
import re

doc = Document(r'F:\26毕设2\基于hadoop的仓库管理系统\2201010584-张云欣-基于Hadoop的仓库管理系统的设计与实现.docx')

current_chapter = ""
output = []

for i, p in enumerate(doc.paragraphs):
    text = p.text.strip()
    style_name = p.style.name if p.style else ""
    
    m = re.match(r'^(\d)\s+\S', text)
    if m or (style_name and 'Heading 1' in style_name and text):
        output.append(f"\n{'='*60}")
    
    if text:
        prefix = f"[{style_name}]" if 'Heading' in style_name else ""
        output.append(f"P{i:03d} {prefix} {text[:120]}")

with open(r'F:\26毕设2\基于hadoop的仓库管理系统\content_dump.txt', 'w', encoding='utf-8') as f:
    f.write('\n'.join(output))

print(f"Dumped {len(output)} lines to content_dump.txt")

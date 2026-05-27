# -*- coding: utf-8 -*-
from docx import Document
import re

doc = Document(r'F:\26毕设2\基于hadoop的仓库管理系统\2201010584-张云欣-基于Hadoop的仓库管理系统的设计与实现.docx')

current_chapter = "Front Matter"
chapter_chars = {}
chapter_texts = {}

for p in doc.paragraphs:
    text = p.text.strip()
    style_name = p.style.name if p.style else ""
    
    if style_name and ('Heading' in style_name or 'heading' in style_name):
        level = 0
        if '1' in style_name:
            level = 1
        elif '2' in style_name:
            level = 2
        
        if level == 1 and text:
            current_chapter = text
            if current_chapter not in chapter_chars:
                chapter_chars[current_chapter] = 0
                chapter_texts[current_chapter] = []
    
    if text:
        if current_chapter not in chapter_chars:
            chapter_chars[current_chapter] = 0
            chapter_texts[current_chapter] = []
        chapter_chars[current_chapter] += len(text)
        chapter_texts[current_chapter].append(text[:80])

print("=== Chapter Word Distribution ===")
total = 0
for chapter, chars in chapter_chars.items():
    cn = 0
    for t in chapter_texts.get(chapter, []):
        cn += len(re.findall(r'[\u4e00-\u9fff]', t))
    print(f"{chapter}: {chars} chars")
    total += chars

print(f"\nTotal: {total} chars")
print(f"\n=== Heading Styles Found ===")
for p in doc.paragraphs:
    style_name = p.style.name if p.style else ""
    if style_name and ('Heading' in style_name or 'heading' in style_name):
        print(f"  [{style_name}] {p.text.strip()[:60]}")

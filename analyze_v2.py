# -*- coding: utf-8 -*-
from docx import Document
import re

doc = Document(r'F:\26毕设2\基于hadoop的仓库管理系统\2201010584-张云欣-基于Hadoop的仓库管理系统的设计与实现.docx')

current_chapter = "封面/摘要"
chapters = {}
chapter_order = []

for p in doc.paragraphs:
    text = p.text.strip()
    style_name = p.style.name if p.style else ""
    
    m = re.match(r'^第[一二三四五六七八九十]+章', text)
    m2 = re.match(r'^(\d)\s+\S', text)
    
    if m or m2 or (style_name and 'Heading 1' in style_name and text):
        current_chapter = text[:30]
        if current_chapter not in chapters:
            chapters[current_chapter] = 0
            chapter_order.append(current_chapter)
    
    if text:
        if current_chapter not in chapters:
            chapters[current_chapter] = 0
            chapter_order.append(current_chapter)
        chapters[current_chapter] += len(text)

print("=== Per-Chapter Character Count ===")
total = 0
for ch in chapter_order:
    c = chapters[ch]
    print(f"  {ch}: {c} chars")
    total += c
print(f"\n  TOTAL: {total} chars")

print("\n=== Simulated Word Count (like Word) ===")
all_text = ""
for p in doc.paragraphs:
    all_text += p.text + "\n"
for table in doc.tables:
    for row in table.rows:
        for cell in row.cells:
            for p in cell.paragraphs:
                all_text += p.text + "\n"

cn_chars = len(re.findall(r'[\u4e00-\u9fff\u3000-\u303f\uff00-\uffef]', all_text))
en_words = len(re.findall(r'[a-zA-Z]+', all_text))
numbers = len(re.findall(r'\d+', all_text))
punctuation = len(re.findall(r'[，。；：！？、""''（）【】《》…—\.\,\;\:\!\?\(\)\[\]\{\}]', all_text))

print(f"  Chinese chars (CJK+fullwidth): {cn_chars}")
print(f"  English words: {en_words}")
print(f"  Numbers: {numbers}")
print(f"  Punctuation: {punctuation}")
print(f"  Estimated Word count: {cn_chars + en_words + numbers}")

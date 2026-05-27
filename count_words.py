# -*- coding: utf-8 -*-
from docx import Document
import re

doc = Document(r'F:\26毕设2\基于hadoop的仓库管理系统\2201010584-张云欣-基于Hadoop的仓库管理系统的设计与实现.docx')

total_chars = 0
chinese_chars = 0
english_words = 0
paras = 0

for p in doc.paragraphs:
    text = p.text.strip()
    if text:
        total_chars += len(text)
        chinese_chars += len(re.findall(r'[\u4e00-\u9fff]', text))
        english_words += len(re.findall(r'[a-zA-Z]+', text))
        paras += 1

table_chars = 0
table_cn = 0
for table in doc.tables:
    for row in table.rows:
        for cell in row.cells:
            for p in cell.paragraphs:
                text = p.text.strip()
                if text:
                    table_chars += len(text)
                    table_cn += len(re.findall(r'[\u4e00-\u9fff]', text))

print(f"=== Word Count Analysis ===")
print(f"Paragraphs with text: {paras}")
print(f"Body total chars: {total_chars}")
print(f"Body Chinese chars: {chinese_chars}")
print(f"Body English words: {english_words}")
print(f"Body CN+EN: {chinese_chars + english_words}")
print(f"Table chars: {table_chars}")
print(f"Table Chinese chars: {table_cn}")
print(f"Grand total chars: {total_chars + table_chars}")
print(f"Grand total CN+EN: {chinese_chars + english_words + table_cn}")

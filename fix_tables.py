# -*- coding: utf-8 -*-
import sys, io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

from docx import Document
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
from docx.shared import Pt, Emu

FILE = r'F:\26毕设2\基于hadoop的仓库管理系统\基于Hadoop的仓库管理系统_毕业论文.docx'

def clear_all_borders(element):
    """Remove all existing border settings from a table/row/cell element"""
    for borders in element.findall(qn('w:tblBorders')):
        element.remove(borders)
    for borders in element.findall(qn('w:tcBorders')):
        element.remove(borders)

def set_cell_border(cell, top=None, bottom=None, left=None, right=None):
    """Set borders for a single cell"""
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    for old in tcPr.findall(qn('w:tcBorders')):
        tcPr.remove(old)
    
    borders = parse_xml(f'<w:tcBorders {nsdecls("w")}></w:tcBorders>')
    
    if top:
        sz, color = top
        borders.append(parse_xml(
            f'<w:top {nsdecls("w")} w:val="single" w:sz="{sz}" w:space="0" w:color="{color}"/>'))
    else:
        borders.append(parse_xml(
            f'<w:top {nsdecls("w")} w:val="nil"/>'))
    
    if bottom:
        sz, color = bottom
        borders.append(parse_xml(
            f'<w:bottom {nsdecls("w")} w:val="single" w:sz="{sz}" w:space="0" w:color="{color}"/>'))
    else:
        borders.append(parse_xml(
            f'<w:bottom {nsdecls("w")} w:val="nil"/>'))
    
    borders.append(parse_xml(f'<w:left {nsdecls("w")} w:val="nil"/>'))
    borders.append(parse_xml(f'<w:right {nsdecls("w")} w:val="nil"/>'))
    
    tcPr.append(borders)

def convert_to_three_line_table(table):
    """Convert a table to three-line table format"""
    num_rows = len(table.rows)
    if num_rows == 0:
        return
    
    tbl = table._tbl
    tblPr = tbl.tblPr
    if tblPr is None:
        tblPr = parse_xml(f'<w:tblPr {nsdecls("w")}></w:tblPr>')
        tbl.insert(0, tblPr)
    
    for old in tblPr.findall(qn('w:tblBorders')):
        tblPr.remove(old)
    
    tblBorders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>'
        f'<w:top w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
        f'<w:left w:val="nil"/>'
        f'<w:bottom w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
        f'<w:right w:val="nil"/>'
        f'<w:insideH w:val="nil"/>'
        f'<w:insideV w:val="nil"/>'
        f'</w:tblBorders>'
    )
    tblPr.append(tblBorders)
    
    for style_el in tblPr.findall(qn('w:tblStyle')):
        tblPr.remove(style_el)
    
    for ri, row in enumerate(table.rows):
        for cell in row.cells:
            tc = cell._tc
            tcPr = tc.get_or_add_tcPr()
            for old in tcPr.findall(qn('w:tcBorders')):
                tcPr.remove(old)
            
            for old_shd in tcPr.findall(qn('w:shd')):
                tcPr.remove(old_shd)
            shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="FFFFFF" w:val="clear"/>')
            tcPr.append(shd)
    
    for cell in table.rows[0].cells:
        set_cell_border(cell,
                        top=(12, '000000'),
                        bottom=(6, '000000'))
    
    if num_rows > 1:
        for cell in table.rows[-1].cells:
            set_cell_border(cell,
                            bottom=(12, '000000'))
    
    for ri in range(1, num_rows - 1):
        for cell in table.rows[ri].cells:
            set_cell_border(cell)

def main():
    print("Loading document...")
    doc = Document(FILE)
    
    table_count = len(doc.tables)
    print(f"Found {table_count} tables, converting to three-line format...")
    
    for i, table in enumerate(doc.tables):
        convert_to_three_line_table(table)
        print(f"  Table {i+1}/{table_count} converted")
    
    doc.save(FILE)
    print(f"Done! Saved to: {FILE}")

if __name__ == '__main__':
    main()

from __future__ import annotations

import html
import re
import sys
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    HRFlowable,
    KeepTogether,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_INPUT = ROOT / "REPORT.md"
DEFAULT_OUTPUT = ROOT / "output" / "pdf" / "WangBoyi202583930023.pdf"

NAVY = colors.HexColor("#17324D")
BLUE = colors.HexColor("#24577D")
MUTED = colors.HexColor("#52616B")
PALE_BLUE = colors.HexColor("#EDF3F7")
GRID = colors.HexColor("#D9D9D9")


def register_fonts() -> tuple[str, str, str]:
    regular = Path(r"C:\Windows\Fonts\arial.ttf")
    bold = Path(r"C:\Windows\Fonts\arialbd.ttf")
    code = Path(r"C:\Windows\Fonts\consola.ttf")
    if regular.exists() and bold.exists():
        pdfmetrics.registerFont(TTFont("ReportSans", regular))
        pdfmetrics.registerFont(TTFont("ReportSans-Bold", bold))
        sans = "ReportSans"
        sans_bold = "ReportSans-Bold"
    else:
        sans = "Helvetica"
        sans_bold = "Helvetica-Bold"

    if code.exists():
        pdfmetrics.registerFont(TTFont("ReportMono", code))
        mono = "ReportMono"
    else:
        mono = "Courier"
    return sans, sans_bold, mono


SANS, SANS_BOLD, MONO = register_fonts()


def inline_markup(text: str) -> str:
    escaped = html.escape(text, quote=False)
    escaped = re.sub(
        r"\[([^\]]+)\]\((https?://[^)]+)\)",
        r'<link href="\2" color="#24577D"><u>\1</u></link>',
        escaped,
    )
    escaped = re.sub(
        r"\*\*(.+?)\*\*",
        r"<b>\1</b>",
        escaped,
    )
    escaped = re.sub(
        r"`([^`]+)`",
        rf'<font name="{MONO}" size="8.5">\1</font>',
        escaped,
    )
    return escaped


def build_styles() -> dict[str, ParagraphStyle]:
    base = getSampleStyleSheet()
    return {
        "title": ParagraphStyle(
            "ReportTitle",
            parent=base["Title"],
            fontName=SANS_BOLD,
            fontSize=29,
            leading=34,
            textColor=NAVY,
            alignment=TA_CENTER,
            spaceAfter=8,
        ),
        "subtitle": ParagraphStyle(
            "ReportSubtitle",
            parent=base["Heading2"],
            fontName=SANS,
            fontSize=15,
            leading=21,
            textColor=MUTED,
            alignment=TA_CENTER,
            spaceAfter=24,
        ),
        "metadata": ParagraphStyle(
            "Metadata",
            parent=base["BodyText"],
            fontName=SANS,
            fontSize=10.5,
            leading=17,
            textColor=colors.black,
            alignment=TA_CENTER,
            spaceAfter=2,
        ),
        "h1": ParagraphStyle(
            "H1",
            parent=base["Heading1"],
            fontName=SANS_BOLD,
            fontSize=17,
            leading=21,
            textColor=NAVY,
            spaceBefore=14,
            spaceAfter=8,
            keepWithNext=True,
        ),
        "h2": ParagraphStyle(
            "H2",
            parent=base["Heading2"],
            fontName=SANS_BOLD,
            fontSize=13,
            leading=17,
            textColor=BLUE,
            spaceBefore=11,
            spaceAfter=6,
            keepWithNext=True,
        ),
        "h3": ParagraphStyle(
            "H3",
            parent=base["Heading3"],
            fontName=SANS_BOLD,
            fontSize=11,
            leading=15,
            textColor=NAVY,
            spaceBefore=9,
            spaceAfter=4,
            keepWithNext=True,
        ),
        "body": ParagraphStyle(
            "Body",
            parent=base["BodyText"],
            fontName=SANS,
            fontSize=10.2,
            leading=15,
            textColor=colors.black,
            alignment=TA_LEFT,
            spaceAfter=8,
        ),
        "bullet": ParagraphStyle(
            "Bullet",
            parent=base["BodyText"],
            fontName=SANS,
            fontSize=10.2,
            leading=14,
            leftIndent=14,
            firstLineIndent=-9,
            bulletIndent=4,
            bulletFontName=SANS,
            spaceAfter=3,
        ),
        "code": ParagraphStyle(
            "Code",
            parent=base["Code"],
            fontName=MONO,
            fontSize=8.2,
            leading=11,
            leftIndent=7,
            rightIndent=7,
            borderColor=GRID,
            borderWidth=0.6,
            borderPadding=7,
            backColor=colors.HexColor("#F7F8F9"),
            spaceBefore=4,
            spaceAfter=9,
        ),
        "table": ParagraphStyle(
            "TableCell",
            parent=base["BodyText"],
            fontName=SANS,
            fontSize=8.3,
            leading=10.5,
            textColor=colors.black,
            spaceAfter=0,
        ),
        "table_header": ParagraphStyle(
            "TableHeader",
            parent=base["BodyText"],
            fontName=SANS_BOLD,
            fontSize=8.3,
            leading=10.5,
            textColor=colors.white,
            spaceAfter=0,
        ),
    }


STYLES = build_styles()


def parse_table(lines: list[str]) -> Table:
    rows: list[list[str]] = []
    for raw in lines:
        stripped = raw.strip().strip("|")
        cells = [cell.strip() for cell in stripped.split("|")]
        if all(re.fullmatch(r":?-{3,}:?", cell) for cell in cells):
            continue
        rows.append(cells)

    column_count = max(len(row) for row in rows)
    normalized = [row + [""] * (column_count - len(row)) for row in rows]
    data = []
    for row_index, row in enumerate(normalized):
        style = STYLES["table_header"] if row_index == 0 else STYLES["table"]
        data.append([Paragraph(inline_markup(cell), style) for cell in row])

    available_width = A4[0] - 42 * mm
    widths = [available_width / column_count] * column_count
    table = Table(data, colWidths=widths, hAlign="LEFT", repeatRows=1)
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), NAVY),
                ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
                ("GRID", (0, 0), (-1, -1), 0.5, GRID),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("LEFTPADDING", (0, 0), (-1, -1), 6),
                ("RIGHTPADDING", (0, 0), (-1, -1), 6),
                ("TOPPADDING", (0, 0), (-1, -1), 6),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, PALE_BLUE]),
            ],
        ),
    )
    return table


def markdown_flowables(markdown: str) -> list[object]:
    lines = markdown.splitlines()
    flowables: list[object] = []
    paragraph_lines: list[str] = []
    index = 0

    def flush_paragraph() -> None:
        nonlocal paragraph_lines
        if paragraph_lines:
            flowables.append(Paragraph(inline_markup(" ".join(paragraph_lines)), STYLES["body"]))
            paragraph_lines = []

    while index < len(lines):
        line = lines[index]
        stripped = line.strip()

        if stripped == "<!-- pagebreak -->":
            flush_paragraph()
            flowables.append(PageBreak())
            index += 1
            continue

        if stripped.startswith("```"):
            flush_paragraph()
            index += 1
            code_lines: list[str] = []
            while index < len(lines) and not lines[index].strip().startswith("```"):
                code_lines.append(lines[index])
                index += 1
            if index < len(lines):
                index += 1
            flowables.append(KeepTogether(Preformatted("\n".join(code_lines), STYLES["code"])))
            continue

        if stripped.startswith("|"):
            flush_paragraph()
            table_lines: list[str] = []
            while index < len(lines) and lines[index].strip().startswith("|"):
                table_lines.append(lines[index])
                index += 1
            flowables.append(Spacer(1, 2))
            flowables.append(parse_table(table_lines))
            flowables.append(Spacer(1, 9))
            continue

        heading_match = re.match(r"^(#{1,3})\s+(.+)$", stripped)
        if heading_match:
            flush_paragraph()
            level = len(heading_match.group(1))
            text = heading_match.group(2)
            if level == 1:
                flowables.append(Paragraph(inline_markup(text), STYLES["title"]))
                if index + 1 < len(lines) and lines[index + 1].strip().startswith("## "):
                    subtitle = lines[index + 1].strip()[3:]
                    flowables.append(Paragraph(inline_markup(subtitle), STYLES["subtitle"]))
                    index += 1
            elif level == 2:
                flowables.append(Paragraph(inline_markup(text), STYLES["h1"]))
            else:
                flowables.append(Paragraph(inline_markup(text), STYLES["h2"]))
            index += 1
            continue

        if stripped.startswith("- "):
            flush_paragraph()
            item_lines = [stripped[2:]]
            index += 1
            while index < len(lines):
                continuation = lines[index].strip()
                if not continuation or continuation.startswith(("#", "|", "```", "<!--")):
                    break
                if continuation.startswith("- ") or re.match(r"^\d+\.\s+", continuation):
                    break
                item_lines.append(continuation)
                index += 1
            flowables.append(
                Paragraph(inline_markup(" ".join(item_lines)), STYLES["bullet"], bulletText="-"),
            )
            continue

        ordered_match = re.match(r"^\d+\.\s+(.+)$", stripped)
        if ordered_match:
            flush_paragraph()
            number = stripped.split(".", 1)[0]
            item_lines = [ordered_match.group(1)]
            index += 1
            while index < len(lines):
                continuation = lines[index].strip()
                if not continuation or continuation.startswith(("#", "|", "```", "<!--")):
                    break
                if continuation.startswith("- ") or re.match(r"^\d+\.\s+", continuation):
                    break
                item_lines.append(continuation)
                index += 1
            flowables.append(
                Paragraph(
                    inline_markup(" ".join(item_lines)),
                    STYLES["bullet"],
                    bulletText=f"{number}.",
                ),
            )
            continue

        if not stripped:
            flush_paragraph()
            index += 1
            continue

        if re.match(r"^\*\*.+:\*\*", line.strip()):
            flush_paragraph()
            flowables.append(Paragraph(inline_markup(line.strip()), STYLES["metadata"]))
            index += 1
            continue

        paragraph_lines.append(stripped)
        index += 1

    flush_paragraph()
    return flowables


def draw_header_footer(canvas, document) -> None:
    canvas.saveState()
    page_number = canvas.getPageNumber()
    if page_number > 1:
        canvas.setFont(SANS, 8)
        canvas.setFillColor(MUTED)
        canvas.drawString(21 * mm, A4[1] - 12 * mm, "Expense Ledger | CA1 Report")
        canvas.setStrokeColor(GRID)
        canvas.setLineWidth(0.5)
        canvas.line(21 * mm, A4[1] - 14 * mm, A4[0] - 21 * mm, A4[1] - 14 * mm)
    canvas.setFont(SANS, 8)
    canvas.setFillColor(MUTED)
    canvas.drawRightString(A4[0] - 21 * mm, 11 * mm, f"Page {page_number}")
    canvas.restoreState()


def main() -> None:
    input_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_INPUT
    output_path = Path(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_OUTPUT
    output_path.parent.mkdir(parents=True, exist_ok=True)

    markdown = input_path.read_text(encoding="utf-8")
    document = SimpleDocTemplate(
        str(output_path),
        pagesize=A4,
        leftMargin=21 * mm,
        rightMargin=21 * mm,
        topMargin=20 * mm,
        bottomMargin=18 * mm,
        title="Expense Ledger: CA1 Report",
        author="Wang Boyi",
        subject="Software Development Tools CA1",
    )
    flowables = markdown_flowables(markdown)
    if flowables:
        flowables.insert(2, Spacer(1, 7 * mm))
        flowables.insert(3, HRFlowable(width="38%", thickness=1.2, color=BLUE, hAlign="CENTER"))
    document.build(flowables, onFirstPage=draw_header_footer, onLaterPages=draw_header_footer)
    print(output_path)


if __name__ == "__main__":
    main()

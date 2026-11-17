"""Builds the SIS1 submission PDF (idea, flow chart, functionality list, GitHub link).

Usage:  python3 docs/make_sis1_pdf.py https://github.com/<you>/TableView
Needs:  pip install reportlab
"""
import sys
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import Image, ListFlowable, ListItem, PageBreak, Paragraph, Preformatted, SimpleDocTemplate, Spacer

root = Path(__file__).resolve().parent.parent
repo_url = sys.argv[1] if len(sys.argv) > 1 else "https://github.com/<your-username>/TableView"
out = root / "docs" / "SIS1_TableView.pdf"

ss = getSampleStyleSheet()
h1 = ParagraphStyle("h1", parent=ss["Title"], fontSize=20, spaceAfter=6)
h2 = ParagraphStyle("h2", parent=ss["Heading2"], textColor=colors.HexColor("#1E6B4A"), spaceBefore=12)
body = ParagraphStyle("body", parent=ss["BodyText"], fontSize=10.5, leading=15)
code = ParagraphStyle("code", parent=ss["Code"], fontSize=9, backColor=colors.HexColor("#F0F4F0"), leftIndent=6)

idea = (
    "TableView lets people reserve a table at a restaurant or a billiard hall in a few taps, see which hours are "
    "really free and keep all their bookings in one place. Today many venues still take reservations by phone call "
    "or messenger chat: nobody answers at peak time or after closing, and a group of friends often arrives and finds "
    "no free table or has to wait. This wastes people's evenings, and venues lose guests who give up and go "
    "elsewhere. The app is for friends, families, students and office groups who plan an evening out, and for venue "
    "owners who want their tables full. I see it as a small startup: start with a few partner venues in one city "
    "and grow from there."
)

features = [
    "User can browse a list of 12 restaurants and billiard halls with rating, price and address.",
    "User can search venues by name, street or tag.",
    "User can filter venues by category (All / Restaurants / Billiards) and show only favourites.",
    "User can sort venues by name or by rating.",
    "User can mark and unmark a venue as favourite.",
    "User can open a detail screen with description, tags and opening hours.",
    "User can choose a day, see free and already-booked hourly slots, choose 1-12 guests and book a table.",
    "User can see all bookings on the \"My bookings\" screen and cancel a booking.",
    "App shows loading, empty and error states (with a Try again button) and keeps search, filters and favourites after rotation.",
    "App supports light and dark theme.",
]

from PIL import Image as PILImage  # only to read the flow chart size

flow_png = root / "design" / "flowchart.png"
flow_w, flow_h = PILImage.open(flow_png).size

doc = SimpleDocTemplate(str(out), pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=2 * cm, bottomMargin=2 * cm,
                        title="Android Development SIS1 - TableView", author="Abitkhan Almas")
s = [
    Paragraph("Android Development. SIS1: Project Description", h1),
    Paragraph("<b>Project:</b> TableView &nbsp;&nbsp; <b>Student:</b> Abitkhan Almas &nbsp;&nbsp; <b>Course:</b> Android Development, KBTU, Fall 2026", body),
    Paragraph("1. Project idea", h2),
    Paragraph(idea, body),
    Paragraph("2. Flow chart", h2),
    Image(str(flow_png), width=17 * cm, height=17 * cm * flow_h / flow_w),
    Paragraph("3. Functionality list", h2),
    ListFlowable([ListItem(Paragraph(f, body)) for f in features], bulletType="1"),
    Paragraph("4. Android project setup", h2),
    Paragraph("Android Studio project created (Kotlin, Jetpack Compose, package <font face='Courier'>kz.kbtu.tableview</font>). "
              "The default <font face='Courier'>.gitignore</font> is present: <font face='Courier'>build/</font>, "
              "<font face='Courier'>.gradle/</font> and <font face='Courier'>local.properties</font> are not committed.", body),
    Paragraph("5. Git and GitHub", h2),
    Preformatted("git init\ngit add .\ngit commit -m \"Initial commit: project scaffold\"\n"
                 f"git remote add origin {repo_url}.git\ngit branch -M main\ngit push -u origin main", code),
    Spacer(1, 6),
    Paragraph(f"<b>GitHub repository:</b> <link href='{repo_url}' color='blue'>{repo_url}</link>", body),
    Paragraph("6. README.md", h2),
    Paragraph("README.md in the repository root contains the project name and description, the functionality list, "
              "the current folder structure and build/run instructions.", body),
    Paragraph("Deliverables checklist", h2),
    ListFlowable([ListItem(Paragraph(t, body)) for t in [
        "Project idea paragraph", "Flow chart", "Functionality list", "Android Studio project created",
        "Git repo initialized, initial commit made", "Pushed to GitHub, link submitted", "README.md in repo describing structure"]],
        bulletType="bullet"),
]
doc.build(s)
print("written", out)

import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.enum.shapes import MSO_SHAPE

def create_deck():
    prs = Presentation()
    # 16:9 Widescreen slides (13.33 x 7.5 inches)
    prs.slide_width = Inches(13.33)
    prs.slide_height = Inches(7.5)

    DARK_BG = RGBColor(11, 15, 23)       # #0b0f17 (Obsidian Dark)
    CARD_BG = RGBColor(19, 27, 38)       # #131b26 (Slate Card)
    TEXT_MAIN = RGBColor(248, 250, 252)  # #f8fafc (Pure White/Slate)
    TEXT_MUTED = RGBColor(148, 163, 184) # #94a3b8
    ACCENT_BLUE = RGBColor(56, 189, 248) # #38bdf8 (Cyan/Sky)
    ACCENT_INDIGO = RGBColor(99, 102, 241) # #6366f1
    ACCENT_EMERALD = RGBColor(52, 211, 153) # #34d399

    def add_background(slide):
        bg = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, Inches(13.33), Inches(7.5))
        bg.fill.solid()
        bg.fill.fore_color.rgb = DARK_BG
        bg.line.fill.background()
        return bg

    def add_header(slide, title_text, category="UCS503P • CAPSTONE PROJECT"):
        cat_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.5), Inches(11.7), Inches(0.4))
        tf_cat = cat_box.text_frame
        tf_cat.word_wrap = True
        p_cat = tf_cat.paragraphs[0]
        p_cat.text = category.upper()
        p_cat.font.name = "Arial"
        p_cat.font.size = Pt(11)
        p_cat.font.bold = True
        p_cat.font.color.rgb = ACCENT_BLUE

        title_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.85), Inches(11.7), Inches(0.8))
        tf = title_box.text_frame
        tf.word_wrap = True
        p = tf.paragraphs[0]
        p.text = title_text
        p.font.name = "Arial"
        p.font.size = Pt(26)
        p.font.bold = True
        p.font.color.rgb = TEXT_MAIN

    # ----------------------------------------------------
    # SLIDE 1: TITLE SLIDE
    # ----------------------------------------------------
    s1 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s1)

    t_box = s1.shapes.add_textbox(Inches(1.0), Inches(1.5), Inches(11.33), Inches(2.2))
    tf1 = t_box.text_frame
    tf1.word_wrap = True
    
    p0 = tf1.paragraphs[0]
    p0.text = "UCS503P PROJECT PRESENTATION"
    p0.font.name = "Arial"
    p0.font.size = Pt(14)
    p0.font.bold = True
    p0.font.color.rgb = ACCENT_BLUE
    p0.space_after = Pt(14)

    p1 = tf1.add_paragraph()
    p1.text = "Intelligent Placement Assistant"
    p1.font.name = "Arial"
    p1.font.size = Pt(40)
    p1.font.bold = True
    p1.font.color.rgb = TEXT_MAIN

    p2 = tf1.add_paragraph()
    p2.text = "A Retrieval-Augmented Generation (RAG) System for Campus Recruitment Support"
    p2.font.name = "Arial"
    p2.font.size = Pt(18)
    p2.font.color.rgb = ACCENT_INDIGO

    # Details Card
    card = s1.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(1.0), Inches(4.3), Inches(11.33), Inches(2.3))
    card.fill.solid()
    card.fill.fore_color.rgb = CARD_BG
    card.line.color.rgb = RGBColor(30, 41, 59)

    tf_c = card.text_frame
    tf_c.word_wrap = True
    
    pc1 = tf_c.paragraphs[0]
    pc1.text = "STUDENT & SUBMISSION DETAILS"
    pc1.font.name = "Arial"
    pc1.font.size = Pt(11)
    pc1.font.bold = True
    pc1.font.color.rgb = ACCENT_EMERALD
    pc1.space_after = Pt(8)

    pc2 = tf_c.add_paragraph()
    pc2.text = "Student: Oshish Madhan (Roll / Email: omadhan_be24@thapar.edu)"
    pc2.font.name = "Arial"
    pc2.font.size = Pt(14)
    pc2.font.bold = True
    pc2.font.color.rgb = TEXT_MAIN

    pc3 = tf_c.add_paragraph()
    pc3.text = "Department: Computer Science and Engineering, Thapar Institute of Engineering and Technology (TIET)"
    pc3.font.name = "Arial"
    pc3.font.size = Pt(13)
    pc3.font.color.rgb = TEXT_MUTED

    pc4 = tf_c.add_paragraph()
    pc4.text = "Submitted To: Dr. Shivani Mahendru | Tech Stack: Python (FastAPI + ChromaDB) & React"
    pc4.font.name = "Arial"
    pc4.font.size = Pt(13)
    pc4.font.bold = True
    pc4.font.color.rgb = ACCENT_BLUE

    # ----------------------------------------------------
    # SLIDE 2: PROBLEM STATEMENT
    # ----------------------------------------------------
    s2 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s2)
    add_header(s2, "Problem Statement & Why Base LLMs Fail")

    c1 = s2.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(1.8), Inches(5.6), Inches(4.8))
    c1.fill.solid()
    c1.fill.fore_color.rgb = CARD_BG
    c1.line.color.rgb = RGBColor(30, 41, 59)
    tf_c1 = c1.text_frame
    tf_c1.word_wrap = True
    
    p = tf_c1.paragraphs[0]
    p.text = "THE RECRUITMENT INFORMATION CHALLENGE"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = RGBColor(244, 63, 94)
    p.space_after = Pt(12)

    bullets1 = [
        "Fragmented Archives: Placement interview questions at TIET are scattered across old forum logs, unindexed PDF notices, and spreadsheets.",
        "Manual Overload: Candidates spend hours manually hunting for company-specific interview question patterns.",
        "Lack of Targeted Insights: Students struggle to identify which topics (SQL, Trees, System Design) are actually prioritized by specific visiting recruiters."
    ]
    for b in bullets1:
        pb = tf_c1.add_paragraph()
        pb.text = "• " + b
        pb.font.size = Pt(12.5)
        pb.font.color.rgb = TEXT_MAIN
        pb.space_after = Pt(10)

    c2 = s2.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(6.8), Inches(1.8), Inches(5.6), Inches(4.8))
    c2.fill.solid()
    c2.fill.fore_color.rgb = CARD_BG
    c2.line.color.rgb = RGBColor(30, 41, 59)
    tf_c2 = c2.text_frame
    tf_c2.word_wrap = True
    
    p = tf_c2.paragraphs[0]
    p.text = "WHY GENERIC AI / BASE LLMS FAIL"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_BLUE
    p.space_after = Pt(12)

    bullets2 = [
        "Severe Hallucinations: Generic ChatGPT or base Gemini have no knowledge of proprietary Thapar placement drives.",
        "Invented Questions: When asked 'What does American Express ask at Thapar?', base models make up generic textbook questions.",
        "Zero Source Attribution: Base LLMs cannot cite real candidates, specific roles, batch years, or verified campus interview rounds.",
        "Our Solution: Grounded RAG utilizing a verified local repository of 9,302 authentic campus interview questions."
    ]
    for b in bullets2:
        pb = tf_c2.add_paragraph()
        pb.text = "• " + b
        pb.font.size = Pt(12.5)
        pb.font.color.rgb = TEXT_MAIN
        pb.space_after = Pt(10)

    # ----------------------------------------------------
    # SLIDE 3: DATASET OVERVIEW
    # ----------------------------------------------------
    s3 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s3)
    add_header(s3, "Dataset Scale: TietPrep Placement Archive")

    metrics = [
        ("9,302", "Total Questions", "Atomic verified interview questions cataloged"),
        ("212", "Recruiting Companies", "Top MNCs & startups visiting Thapar drives"),
        ("317", "Company-Role Drives", "Targeted hiring events across 27 distinct job roles"),
        ("16", "Candidate Experiences", "100% verified on-campus placement offers with advice")
    ]
    for i, (m_val, m_title, m_desc) in enumerate(metrics):
        col = i % 4
        x = Inches(0.8 + col * 2.95)
        card = s3.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, Inches(1.8), Inches(2.8), Inches(2.2))
        card.fill.solid()
        card.fill.fore_color.rgb = CARD_BG
        card.line.color.rgb = RGBColor(30, 41, 59)
        tfc = card.text_frame
        tfc.word_wrap = True

        p1 = tfc.paragraphs[0]
        p1.text = m_val
        p1.font.size = Pt(32)
        p1.font.bold = True
        p1.font.color.rgb = ACCENT_BLUE

        p2 = tfc.add_paragraph()
        p2.text = m_title
        p2.font.size = Pt(13)
        p2.font.bold = True
        p2.font.color.rgb = TEXT_MAIN

        p3 = tfc.add_paragraph()
        p3.text = m_desc
        p3.font.size = Pt(10.5)
        p3.font.color.rgb = TEXT_MUTED

    # Bottom distributions card
    bot_card = s3.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(4.3), Inches(11.6), Inches(2.4))
    bot_card.fill.solid()
    bot_card.fill.fore_color.rgb = CARD_BG
    bot_card.line.color.rgb = RGBColor(30, 41, 59)
    tf_b = bot_card.text_frame
    tf_b.word_wrap = True

    p = tf_b.paragraphs[0]
    p.text = "KEY METRIC DISTRIBUTIONS"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_EMERALD
    p.space_after = Pt(8)

    dbullets = [
        "Category Breakdown: 5,108 Technical (54.9%) • 2,536 Additional Practice (27.3%) • 1,658 HR & Behavioral (17.8%).",
        "Top Recruiting Companies: American Express (321 Qs) • Deloitte (225 Qs) • Blackrock (146 Qs) • IBM (146 Qs) • ProcDna (138 Qs).",
        "Target Graduation Batches: Batch 2026 (6,099 Qs) • Batch 2027 (2,904 Qs) • Batch 2028 (299 Qs)."
    ]
    for b in dbullets:
        pb = tf_b.add_paragraph()
        pb.text = "• " + b
        pb.font.size = Pt(13)
        pb.font.color.rgb = TEXT_MAIN
        pb.space_after = Pt(6)

    # ----------------------------------------------------
    # SLIDE 4: SYSTEM ARCHITECTURE
    # ----------------------------------------------------
    s4 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s4)
    add_header(s4, "End-to-End System Architecture")

    steps = [
        ("1. Data Ingestion", "prepare_documents.py parses raw JSON into atomic question documents with stable IDs ({record_id}_q{index})."),
        ("2. Vector Embeddings", "SentenceTransformers (all-MiniLM-L6-v2) encodes 9,302 questions into 384-dim normalized vectors in ChromaDB."),
        ("3. Dual Retrieval", "Cosine semantic similarity for natural language queries + exhaustive scan for complete keyword queries."),
        ("4. Grounded LLM", "Google Gemini (gemini-3.5-flash-lite) called with strict system grounding and source attribution rules."),
        ("5. FastAPI Backend", "Python FastAPI + Pydantic v2 REST endpoints exposing Chat, Question Library, Filters, and Analytics."),
        ("6. React UI", "Vite + TypeScript dark obsidian interface with 3 dedicated pages: Assistant, Library, and Insights.")
    ]
    for i, (title, desc) in enumerate(steps):
        row = i // 3
        col = i % 3
        x = Inches(0.8 + col * 3.95)
        y = Inches(1.8 + row * 2.5)

        card = s4.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, y, Inches(3.8), Inches(2.2))
        card.fill.solid()
        card.fill.fore_color.rgb = CARD_BG
        card.line.color.rgb = RGBColor(30, 41, 59)
        tfc = card.text_frame
        tfc.word_wrap = True

        p1 = tfc.paragraphs[0]
        p1.text = title
        p1.font.size = Pt(14)
        p1.font.bold = True
        p1.font.color.rgb = ACCENT_BLUE
        p1.space_after = Pt(6)

        p2 = tfc.add_paragraph()
        p2.text = desc
        p2.font.size = Pt(11.5)
        p2.font.color.rgb = TEXT_MAIN

    # ----------------------------------------------------
    # SLIDE 5: PYTHON FASTAPI & CHROMADB BACKEND
    # ----------------------------------------------------
    s5 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s5)
    add_header(s5, "Python FastAPI & ChromaDB Vector Backend")

    c_left = s5.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(1.8), Inches(5.6), Inches(4.8))
    c_left.fill.solid()
    c_left.fill.fore_color.rgb = CARD_BG
    c_left.line.color.rgb = RGBColor(30, 41, 59)
    tfl = c_left.text_frame
    tfl.word_wrap = True

    p = tfl.paragraphs[0]
    p.text = "CORE PYTHON RAG PIPELINE"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_INDIGO
    p.space_after = Pt(10)

    jbullets = [
        "FastAPI + Uvicorn (Python 3.13): High-performance REST backend with Pydantic v2 schema validation.",
        "SentenceTransformers (all-MiniLM-L6-v2): Generates 384-dimensional normalized embeddings cached once per process.",
        "Persistent ChromaDB Vector Store: Stores all 9,302 questions with idempotent batch upserts and zero duplicate records.",
        "Modular Package Structure: Clean separation across ingestion/, retrieval/, llm/, analytics/, and API routes."
    ]
    for b in jbullets:
        pb = tfl.add_paragraph()
        pb.text = "• " + b
        pb.font.size = Pt(12)
        pb.font.color.rgb = TEXT_MAIN
        pb.space_after = Pt(8)

    c_right = s5.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(6.8), Inches(1.8), Inches(5.6), Inches(4.8))
    c_right.fill.solid()
    c_right.fill.fore_color.rgb = CARD_BG
    c_right.line.color.rgb = RGBColor(30, 41, 59)
    tfr = c_right.text_frame
    tfr.word_wrap = True

    p = tfr.paragraphs[0]
    p.text = "RETRIEVAL, LLM & ANALYTICS"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_BLUE
    p.space_after = Pt(10)

    jbullets2 = [
        "Dual-Mode PlacementRetriever: Combines ChromaDB cosine vector search with exhaustive filtered keyword scanning.",
        "Resilient GeminiGenerator: Connects to Google Gemini API (google-genai) with multi-model failover & secret redaction.",
        "In-Memory Analytics Caching: Sub-5ms response times for topic frequency, company ranking, and batch statistics.",
        "REST API Contracts: /api/chat, /api/questions, /api/filters, /api/analytics/dashboard, and /api/health."
    ]
    for b in jbullets2:
        pb = tfr.add_paragraph()
        pb.text = "• " + b
        pb.font.size = Pt(12)
        pb.font.color.rgb = TEXT_MAIN
        pb.space_after = Pt(8)

    # ----------------------------------------------------
    # SLIDE 6: THE THREE APPLICATION VIEWS
    # ----------------------------------------------------
    s6 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s6)
    add_header(s6, "Full-Stack Application Views (React + Vite + TypeScript)")

    v_cards = [
        ("Page 1: AI Assistant", [
            "Natural Language RAG chat interface with conversational context.",
            "Expandable Source Evidence Pills showing exact verbatim questions, target companies, roles, and similarity match %.",
            "Faceted target filters (Company, Role, Category, Top-K count).",
            "Zero-Crash Local Fallback Mode when offline."
        ]),
        ("Page 2: Question Library", [
            "Complete searchable question bank containing all 9,302 items.",
            "Instant keyword filtering (e.g. HashMap, Two Sum, SQL, OS).",
            "Faceted dropdowns: Company (212), Role (27), Batch, Category.",
            "One-click 'Copy Question' and 'Ask AI About This' actions.",
            "Deterministic server-side pagination (20, 50, 100 per page)."
        ]),
        ("Page 3: Interview Insights", [
            "High-Frequency Topic Radar (SQL: 148, Python: 115, ML: 94).",
            "Recruiter Leaderboards (American Express, Deloitte, IBM).",
            "Category breakdown (54.9% Tech, 27.3% Practice, 17.8% HR).",
            "Verified senior candidate tips and interview advice logs.",
            "Clickable charts that cross-navigate directly to the Library."
        ])
    ]
    for i, (v_title, v_bullets) in enumerate(v_cards):
        x = Inches(0.8 + i * 3.95)
        card = s6.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, x, Inches(1.8), Inches(3.8), Inches(4.8))
        card.fill.solid()
        card.fill.fore_color.rgb = CARD_BG
        card.line.color.rgb = RGBColor(30, 41, 59)
        tfc = card.text_frame
        tfc.word_wrap = True

        p1 = tfc.paragraphs[0]
        p1.text = v_title
        p1.font.size = Pt(15)
        p1.font.bold = True
        p1.font.color.rgb = ACCENT_BLUE
        p1.space_after = Pt(10)

        for b in v_bullets:
            pb = tfc.add_paragraph()
            pb.text = "• " + b
            pb.font.size = Pt(11.5)
            pb.font.color.rgb = TEXT_MAIN
            pb.space_after = Pt(8)

    # ----------------------------------------------------
    # SLIDE 7: VERIFICATION & TESTING
    # ----------------------------------------------------
    s7 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s7)
    add_header(s7, "Testing, Verification & Performance Benchmarks")

    t_card = s7.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(1.8), Inches(6.0), Inches(4.8))
    t_card.fill.solid()
    t_card.fill.fore_color.rgb = CARD_BG
    t_card.line.color.rgb = RGBColor(30, 41, 59)
    tft = t_card.text_frame
    tft.word_wrap = True

    p = tft.paragraphs[0]
    p.text = "TEST SUITE BREAKDOWN (100% PASS RATE)"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_EMERALD
    p.space_after = Pt(10)

    t_rows = [
        "test_prepare_documents: 9/9 Passed (Schema & ID stability)",
        "test_embeddings: 11/11 Passed (384-dim, normalization, batching + smoke)",
        "test_index_chroma: 5/5 Passed (Idempotency & collection setup)",
        "test_retriever: 6/6 Passed (Semantic & keyword retrieval)",
        "test_generator: 3/3 Passed (Grounding prompts & key redaction)",
        "test_analytics: 3/3 Passed (Topic counts & company ranking)",
        "test_api: 11/11 Passed (Full REST endpoint integration)",
        "Total Test Cases: 48 / 48 Passed (100% Success)"
    ]
    for r in t_rows:
        pr = tft.add_paragraph()
        pr.text = "✓ " + r
        pr.font.size = Pt(11.5)
        pr.font.color.rgb = TEXT_MAIN
        pr.space_after = Pt(6)

    p_card = s7.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(7.2), Inches(1.8), Inches(5.3), Inches(4.8))
    p_card.fill.solid()
    p_card.fill.fore_color.rgb = CARD_BG
    p_card.line.color.rgb = RGBColor(30, 41, 59)
    tfp = p_card.text_frame
    tfp.word_wrap = True

    p = tfp.paragraphs[0]
    p.text = "PERFORMANCE BENCHMARKS"
    p.font.size = Pt(12)
    p.font.bold = True
    p.font.color.rgb = ACCENT_BLUE
    p.space_after = Pt(10)

    p_metrics = [
        "ChromaDB Semantic Search: 12ms – 25ms per Top-5 query",
        "Full Dataset Keyword Scan: 20ms – 35ms across 9,302 questions",
        "Analytics Dashboard Latency: 2ms – 4ms (in-memory cached)",
        "Gemini Generation Latency: 1.1s – 2.2s using gemini-3.5-flash-lite",
        "Frontend Production Bundle: 364ms build time (81.5KB gzip)"
    ]
    for m in p_metrics:
        pm = tfp.add_paragraph()
        pm.text = "⚡ " + m
        pm.font.size = Pt(12)
        pm.font.color.rgb = TEXT_MAIN
        pm.space_after = Pt(8)

    # ----------------------------------------------------
    # SLIDE 8: VIVA Q&A DEFENSE
    # ----------------------------------------------------
    s8 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s8)
    add_header(s8, "Technical Justifications & Viva Defense")

    qa_list = [
        ("Q: Why RAG instead of Fine-Tuning an LLM?",
         "Fine-tuning is expensive, suffers from catastrophic forgetting, and cannot guarantee source citation. RAG grounds every response dynamically on real verifiable documents without training overhead."),
        ("Q: Why Python FastAPI + ChromaDB for the Backend?",
         "Python natively supports SentenceTransformers (all-MiniLM-L6-v2), ChromaDB, and the Google GenAI SDK with minimal boilerplate, while FastAPI provides async performance and Pydantic v2 validation."),
        ("Q: How does the system handle internet or API outages?",
         "Built-in Local RAG Fallback mode. If the Gemini API key is missing or quota is exhausted, the local search engine still retrieves and displays all relevant questions with zero errors."),
        ("Q: How did you prevent LLM hallucinations?",
         "Using strict system prompt negative constraints, demanding direct source citations for all claims, and providing only the top retrieved questions as the sole context source.")
    ]
    for i, (q, a) in enumerate(qa_list):
        y = Inches(1.8 + i * 1.3)
        q_box = s8.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), y, Inches(11.7), Inches(1.15))
        q_box.fill.solid()
        q_box.fill.fore_color.rgb = CARD_BG
        q_box.line.color.rgb = RGBColor(30, 41, 59)
        tfq = q_box.text_frame
        tfq.word_wrap = True

        pq = tfq.paragraphs[0]
        pq.text = q
        pq.font.size = Pt(12)
        pq.font.bold = True
        pq.font.color.rgb = ACCENT_BLUE

        pa = tfq.add_paragraph()
        pa.text = a
        pa.font.size = Pt(11)
        pa.font.color.rgb = TEXT_MAIN

    # ----------------------------------------------------
    # SLIDE 9: CONCLUSION & ROADMAP
    # ----------------------------------------------------
    s9 = prs.slides.add_slide(prs.slide_layouts[6])
    add_background(s9)
    add_header(s9, "Conclusion & Final Stage Roadmap")

    c_c = s9.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(1.8), Inches(11.7), Inches(4.8))
    c_c.fill.solid()
    c_c.fill.fore_color.rgb = CARD_BG
    c_c.line.color.rgb = RGBColor(30, 41, 59)
    tfc = c_c.text_frame
    tfc.word_wrap = True

    p = tfc.paragraphs[0]
    p.text = "PROTOTYPE CONCLUSION & DELIVERABLES"
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = ACCENT_EMERALD
    p.space_after = Pt(10)

    p1 = tfc.add_paragraph()
    p1.text = "• Successfully delivered a fully functional, verified RAG placement assistant powered by 9,302 real campus interview questions across 212 recruiting companies."
    p1.font.size = Pt(13)
    p1.font.color.rgb = TEXT_MAIN
    p1.space_after = Pt(8)

    p2 = tfc.add_paragraph()
    p2.text = "• Python FastAPI + ChromaDB backend coupled with modern React TypeScript UI, achieving 100% test pass rate across 48 automated tests."
    p2.font.size = Pt(13)
    p2.font.color.rgb = TEXT_MAIN
    p2.space_after = Pt(16)

    p_road = tfc.add_paragraph()
    p_road.text = "FINAL PHASE ROADMAP"
    p_road.font.size = Pt(13)
    p_road.font.bold = True
    p_road.font.color.rgb = ACCENT_BLUE
    p_road.space_after = Pt(10)

    r_items = [
        "Automated Resume Matcher: Compares student resume keywords against specific company question archives to flag missing preparation areas.",
        "Interactive Coding Sandbox: Browser-based code runner for students to immediately practice retrieved technical questions.",
        "Docker Containerization: Single-command deployment pipeline for campus hosting."
    ]
    for r in r_items:
        pr = tfc.add_paragraph()
        pr.text = "• " + r
        pr.font.size = Pt(13)
        pr.font.color.rgb = TEXT_MAIN
        pr.space_after = Pt(8)

    out_path = "presentation/Intelligent_Placement_Assistant_UCS503P.pptx"
    prs.save(out_path)
    print("PowerPoint presentation generated successfully at:", out_path)

if __name__ == "__main__":
    create_deck()

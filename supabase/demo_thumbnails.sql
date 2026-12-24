-- ============================================================================
-- Pathshala — demo_thumbnails.sql
-- Puts the generated demo thumbnail photos on the demo courses/classes
-- (live backend rows; Sir can replace any of them anytime from Admin
-- via the photo-upload picker). Images live in the repo at
-- assets/thumbnails/*.png and are served from GitHub raw.
-- APPLY ORDER: 0006_align_live -> demo_content -> 0005_thumbnails
-- -> demo_thumbnails (this file). Idempotent: safe to re-run.
-- ============================================================================

-- Demo course thumbnails (7)
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-01-hsc-physics.png' where id = '10000000-0000-4000-8000-000000000001'; -- HSC পদার্থবিজ্ঞান ১ম পত্র
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-02-hsc-chemistry.png' where id = '10000000-0000-4000-8000-000000000002'; -- HSC রসায়ন ১ম পত্র
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-03-hsc-higher-math.png' where id = '10000000-0000-4000-8000-000000000003'; -- HSC উচ্চতর গণিত ১ম পত্র
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-04-admission-a-unit.png' where id = '10000000-0000-4000-8000-000000000004'; -- বিশ্ববিদ্যালয় ভর্তি A Unit
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-05-gst-admission.png' where id = '10000000-0000-4000-8000-000000000005'; -- GST গুচ্ছ ভর্তি প্রস্তুতি
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-06-ssc-math.png' where id = '10000000-0000-4000-8000-000000000006'; -- SSC গণিত
update public.courses set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/course-07-free-admission-start.png' where id = '10000000-0000-4000-8000-000000000007'; -- ফ্রি: ভর্তি প্রস্তুতি শুরু

-- Demo class thumbnails: every class in a chapter gets that
-- chapter's photo (20 chapters, 40 classes)
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-01-vector.png' where chapter_id = '20000000-0000-4000-8000-000000000001'; -- HSC পদার্থবিজ্ঞান ১ম পত্র / ভেক্টর
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-02-gotibidya.png' where chapter_id = '20000000-0000-4000-8000-000000000002'; -- HSC পদার্থবিজ্ঞান ১ম পত্র / গতিবিদ্যা
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-03-newtonian-mechanics.png' where chapter_id = '20000000-0000-4000-8000-000000000003'; -- HSC পদার্থবিজ্ঞান ১ম পত্র / নিউটনীয় বলবিদ্যা
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-04-gunogoto-roshayon.png' where chapter_id = '20000000-0000-4000-8000-000000000004'; -- HSC রসায়ন ১ম পত্র / গুণগত রসায়ন
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-05-periodic-properties.png' where chapter_id = '20000000-0000-4000-8000-000000000005'; -- HSC রসায়ন ১ম পত্র / মৌলের পর্যায়বৃত্ত ধর্ম
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-06-chemical-change.png' where chapter_id = '20000000-0000-4000-8000-000000000006'; -- HSC রসায়ন ১ম পত্র / রাসায়নিক পরিবর্তন
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-07-matrix-determinant.png' where chapter_id = '20000000-0000-4000-8000-000000000007'; -- HSC উচ্চতর গণিত ১ম পত্র / ম্যাট্রিক্স ও নির্ণায়ক
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-08-straight-line.png' where chapter_id = '20000000-0000-4000-8000-000000000008'; -- HSC উচ্চতর গণিত ১ম পত্র / সরলরেখা
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-09-differentiation.png' where chapter_id = '20000000-0000-4000-8000-000000000009'; -- HSC উচ্চতর গণিত ১ম পত্র / অন্তরীকরণ
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-10-physics-mcq.png' where chapter_id = '20000000-0000-4000-8000-000000000010'; -- বিশ্ববিদ্যালয় ভর্তি A Unit / পদার্থবিজ্ঞান MCQ
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-11-chemistry-mcq.png' where chapter_id = '20000000-0000-4000-8000-000000000011'; -- বিশ্ববিদ্যালয় ভর্তি A Unit / রসায়ন MCQ
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-12-math-mcq.png' where chapter_id = '20000000-0000-4000-8000-000000000012'; -- বিশ্ববিদ্যালয় ভর্তি A Unit / গণিত MCQ
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-13-bangla.png' where chapter_id = '20000000-0000-4000-8000-000000000013'; -- GST গুচ্ছ ভর্তি প্রস্তুতি / বাংলা
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-14-english.png' where chapter_id = '20000000-0000-4000-8000-000000000014'; -- GST গুচ্ছ ভর্তি প্রস্তুতি / ইংরেজি
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-15-science-combined.png' where chapter_id = '20000000-0000-4000-8000-000000000015'; -- GST গুচ্ছ ভর্তি প্রস্তুতি / বিজ্ঞান সমন্বিত
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-16-algebra.png' where chapter_id = '20000000-0000-4000-8000-000000000016'; -- SSC গণিত / বীজগণিত
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-17-geometry.png' where chapter_id = '20000000-0000-4000-8000-000000000017'; -- SSC গণিত / জ্যামিতি
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-18-trigonometry.png' where chapter_id = '20000000-0000-4000-8000-000000000018'; -- SSC গণিত / ত্রিকোণমিতি
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-19-start-here.png' where chapter_id = '20000000-0000-4000-8000-000000000019'; -- ফ্রি: ভর্তি প্রস্তুতি শুরু / শুরু করো
update public.classes set thumbnail_url = 'https://raw.githubusercontent.com/mdhasibulislam-dotcom/pathshala-android/main/assets/thumbnails/class-20-study-routine.png' where chapter_id = '20000000-0000-4000-8000-000000000020'; -- ফ্রি: ভর্তি প্রস্তুতি শুরু / পড়ার রুটিন

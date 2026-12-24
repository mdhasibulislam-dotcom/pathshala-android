package com.mdhasibulislam.pathshala

// Frontend-round data model. IDs are stable strings so the backend round can
// swap them for Supabase UUIDs without touching the UI. Entities that only
// make sense server-side (Enrollment, Attempt, Invoice, Teacher, Chapter)
// are still represented by ID references + labels here; see README.

enum class CourseCategory(val label: String) {
    ADMISSION("ভর্তি"), HSC("HSC"), SSC("SSC"), FREE("ফ্রি")
}

enum class ClassType(val label: String) {
    VIDEO("Video"), PDF("PDF"), EXAM("MCQ")
}

enum class PaymentMethod(val label: String) { BKASH("bKash"), NAGAD("Nagad") }

enum class PaymentStatus(val label: String) {
    PENDING("Pending"), APPROVED("Approved"), REJECTED("Rejected")
}

enum class ExamKind { LIVE, PRACTICE, UPCOMING, PAST }

data class Course(
    val id: String,
    val title: String,
    val teacher: String,
    val category: CourseCategory,
    val price: Int,
    val oldPrice: Int,
    val rating: Double,
    val shortName: String,
    val validityLabel: String,
    val published: Boolean = true
) {
    val tag: String get() = category.label
}

data class ClassItem(
    val id: String,
    val courseId: String,
    val chapter: String,
    val title: String,
    val type: ClassType,
    val teacher: String = "আরিফ স্যার",
    val durationSec: Int = 0,
    val pageCount: Int = 0,
    val questionCount: Int = 0,
    val isFreePreview: Boolean = false,
    val isLive: Boolean = false,
    val liveScheduleLabel: String = "",
    // Admin-only source links. Never rendered on the student side; the
    // backend round will replace these with signed streaming/file URLs.
    val videoUrl: String? = null,
    val pdfUrl: String? = null
) {
    val durationLabel: String
        get() = when (type) {
            ClassType.VIDEO -> "${bnNum(durationSec / 60)} মিনিট"
            ClassType.PDF -> "PDF · ${bnNum(pageCount)} পৃষ্ঠা"
            ClassType.EXAM -> "${bnNum(questionCount)} প্রশ্ন · ${bnNum(durationSec / 60)} মিনিট"
        }
}

data class Payment(
    val id: String,
    val studentId: String,
    val studentName: String,
    val courseId: String,
    val courseTitle: String,
    val method: PaymentMethod,
    val senderNumber: String,
    val trxId: String,
    val amount: Int,
    val status: PaymentStatus,
    val rejectReason: String? = null
)

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val courseId: String,
    val courseTitle: String,
    val progress: Int,
    val access: Boolean = true
)

data class Mcq(
    val id: String,
    val question: String,
    val options: List<String>,
    val correct: Int,
    val explanation: String,
    val tag: String = "ভর্তি"
)

data class Notice(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val tag: String
)

data class ExamItem(
    val id: String,
    val title: String,
    val kind: ExamKind,
    val durationMinutes: Int,
    val totalMarks: Int,
    val scheduleLabel: String = "",
    val pastScore: Int? = null
)

data class MeritRow(val rank: Int, val name: String, val score: Int, val me: Boolean)

const val DEMO_STUDENT_ID = "ST-1042"

// Demo class video source (owner's own long video) carried in the data layer
// for every demo video class. Admin/data only — never rendered to students;
// no embed/WebView/link display on the student side.
const val DEMO_VIDEO_URL = "https://youtu.be/Lx_aDB_ezfU"

val demoCourses = listOf(
    Course("course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", "আরিফ স্যার", CourseCategory.ADMISSION, 1499, 2500, 4.9, "পদার্থ", "মেয়াদ: ৩১ ডিসেম্বর ২০২৭"),
    Course("course-chemistry", "রসায়ন HSC ফাইনাল রিভিশন", "নুসরাত ম্যাম", CourseCategory.HSC, 999, 1800, 4.9, "রসায়ন", "মেয়াদ: ৩০ জুন ২০২৭"),
    Course("course-math", "উচ্চতর গণিত MCQ প্র্যাকটিস", "তানভীর স্যার", CourseCategory.ADMISSION, 799, 1500, 4.8, "গণিত", "মেয়াদ: ৩১ ডিসেম্বর ২০২৭"),
    Course("course-biology", "জীববিজ্ঞান SSC সম্পূর্ণ কোর্স", "সাদিয়া ম্যাম", CourseCategory.SSC, 699, 1200, 4.8, "জীব", "মেয়াদ: ৩১ মার্চ ২০২৭"),
    Course("course-vector-free", "ভেক্টর ফ্রি ক্লাস সিরিজ", "আরিফ স্যার", CourseCategory.FREE, 0, 0, 5.0, "ভেক্টর", "সবার জন্য উন্মুক্ত")
)

val demoClasses = listOf(
    ClassItem("cls-phy-1", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ১ · বল ও নিউটনের সূত্র", ClassType.VIDEO, durationSec = 48 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-phy-2", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ২ · ভরবেগ ও ঘাত বল", ClassType.VIDEO, durationSec = 52 * 60, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-phy-3", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ৩ · ঘর্ষণ বল", ClassType.VIDEO, durationSec = 45 * 60, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-phy-4", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ৪ · কেন্দ্রমুখী বল ও বাঁকা পথে গতি", ClassType.VIDEO, durationSec = 50 * 60, isLive = true, liveScheduleLabel = "আজ রাত ৯টা", videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-phy-pdf", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "Lecture sheet · নিউটনীয় বলবিদ্যা", ClassType.PDF, pageCount = 12),
    ClassItem("cls-phy-exam", "course-physics", "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "অধ্যায়ভিত্তিক MCQ টেস্ট", ClassType.EXAM, durationSec = 10 * 60, questionCount = 10),
    ClassItem("cls-phy-5", "course-physics", "অধ্যায় ৪ · কাজ, ক্ষমতা ও শক্তি", "ক্লাস ১ · কাজ ও শক্তির ধারণা", ClassType.VIDEO, durationSec = 46 * 60, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-chem-1", "course-chemistry", "অধ্যায় ২ · গুণগত রসায়ন", "ক্লাস ১ · পরমাণুর মৌলিক কণিকা", ClassType.VIDEO, teacher = "নুসরাত ম্যাম", durationSec = 55 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-chem-pdf", "course-chemistry", "অধ্যায় ২ · গুণগত রসায়ন", "Lecture sheet · গুণগত রসায়ন", ClassType.PDF, teacher = "নুসরাত ম্যাম", pageCount = 10),
    ClassItem("cls-math-1", "course-math", "অধ্যায় ১ · ম্যাট্রিক্স ও নির্ণায়ক", "ক্লাস ১ · ম্যাট্রিক্সের যোগ-বিয়োগ", ClassType.VIDEO, teacher = "তানভীর স্যার", durationSec = 42 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-math-exam", "course-math", "অধ্যায় ১ · ম্যাট্রিক্স ও নির্ণায়ক", "ম্যাট্রিক্স MCQ সেট ১", ClassType.EXAM, teacher = "তানভীর স্যার", durationSec = 10 * 60, questionCount = 10),
    ClassItem("cls-bio-1", "course-biology", "অধ্যায় ১ · জীবন পাঠ", "ক্লাস ১ · জীববিজ্ঞানের শাখাসমূহ", ClassType.VIDEO, teacher = "সাদিয়া ম্যাম", durationSec = 38 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-vector-1", "course-vector-free", "ভেক্টর · ফ্রি সিরিজ", "ক্লাস ১ · ভেক্টরের ধারণা ও প্রকারভেদ", ClassType.VIDEO, durationSec = 44 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL),
    ClassItem("cls-vector-2", "course-vector-free", "ভেক্টর · ফ্রি সিরিজ", "ক্লাস ২ · ডট ও ক্রস গুণন", ClassType.VIDEO, durationSec = 47 * 60, isFreePreview = true, videoUrl = DEMO_VIDEO_URL)
)

val demoPayments = listOf(
    Payment("pay-1", "ST-1045", "রাকিব হাসান", "course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", PaymentMethod.BKASH, "01XXXXXXXXX", "BKX8H2K9LM", 1499, PaymentStatus.PENDING),
    Payment("pay-2", "ST-1046", "ফারিয়া আক্তার", "course-chemistry", "রসায়ন HSC ফাইনাল রিভিশন", PaymentMethod.NAGAD, "01XXXXXXXXX", "NG71KD03PX", 999, PaymentStatus.PENDING),
    Payment("pay-3", "ST-1047", "সাকিব আল হাসান", "course-math", "উচ্চতর গণিত MCQ প্র্যাকটিস", PaymentMethod.BKASH, "01XXXXXXXXX", "BKQ2M7Z81A", 799, PaymentStatus.PENDING),
    Payment("pay-4", "ST-1048", "মেহজাবিন চৌধুরী", "course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", PaymentMethod.BKASH, "01XXXXXXXXX", "BKP90XW34T", 1499, PaymentStatus.APPROVED)
)

val demoStudents = listOf(
    Student(DEMO_STUDENT_ID, "হাসিবুল ইসলাম", "01XXXXXXXXX", "course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 68),
    Student("ST-1043", "তানভীর হাসান", "01XXXXXXXXX", "course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 82),
    Student("ST-1044", "সাদিয়া আফরিন", "01XXXXXXXXX", "course-chemistry", "রসায়ন HSC রিভিশন", 74),
    Student("ST-1045", "রাকিব হাসান", "01XXXXXXXXX", "course-physics", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 15),
    Student("ST-1046", "ফারিয়া আক্তার", "01XXXXXXXXX", "course-chemistry", "রসায়ন HSC রিভিশন", 41)
)

val demoMcqs = listOf(
    Mcq("mcq-1", "কোনটি আইসোইলেকট্রনিক যুগল?", listOf("Na⁺ ও Mg²⁺", "O²⁻ ও F⁻", "Ca²⁺ ও Cl⁻", "K⁺ ও S²⁻"), 1, "O²⁻ ও F⁻ — দুটোরই ইলেকট্রন সংখ্যা ১০টি, তাই আইসোইলেকট্রনিক।", "রসায়ন · গুণগত"),
    Mcq("mcq-2", "কেন্দ্রমুখী বলের সূত্র কোনটি?", listOf("F = mv/r", "F = mv²/r", "F = mvr", "F = mv²r"), 1, "কেন্দ্রমুখী বল F = mv²/r। বেগ দ্বিগুণ হলে বল চার গুণ হয়।", "পদার্থ · নিউটনীয়"),
    Mcq("mcq-3", "ভেক্টর A ও B-এর ডট গুণফল শূন্য হলে তাদের মধ্যবর্তী কোণ কত?", listOf("0°", "45°", "90°", "180°"), 2, "A·B = AB cosθ = 0 হলে cosθ = 0, অর্থাৎ θ = 90°।", "পদার্থ · ভেক্টর"),
    Mcq("mcq-4", "pH = 3 হলে দ্রবণে H⁺-এর ঘনমাত্রা কত?", listOf("10⁻³ M", "3 M", "10³ M", "0.3 M"), 0, "pH = -log[H⁺], তাই [H⁺] = 10⁻³ M।", "রসায়ন · pH"),
    Mcq("mcq-5", "ম্যাট্রিক্সের নির্ণায়ক শূন্য হলে ম্যাট্রিক্সটি—", listOf("অভেদ ম্যাট্রিক্স", "ব্যতিক্রমী (singular)", "প্রতিসম", "শূন্য ম্যাট্রিক্স"), 1, "নির্ণায়ক শূন্য হলে ম্যাট্রিক্স ব্যতিক্রমী, এর বিপরীত ম্যাট্রিক্স থাকে না।", "গণিত · ম্যাট্রিক্স"),
    Mcq("mcq-6", "কাজের একক কোনটি?", listOf("ওয়াট", "নিউটন", "জুল", "প্যাসকেল"), 2, "কাজের SI একক জুল (J)। ওয়াট ক্ষমতার একক।", "পদার্থ · কাজ-শক্তি"),
    Mcq("mcq-7", "কোনটি তেজস্ক্রিয় আইসোটোপ?", listOf("C-12", "C-14", "O-16", "H-1"), 1, "C-14 তেজস্ক্রিয়, কার্বন ডেটিং-এ ব্যবহৃত হয়।", "রসায়ন · গুণগত"),
    Mcq("mcq-8", "sin²θ + cos²θ = ?", listOf("0", "2", "1", "tanθ"), 2, "মৌলিক ত্রিকোণমিতিক অভেদ: sin²θ + cos²θ = 1।", "গণিত · ত্রিকোণমিতি"),
    Mcq("mcq-9", "মুক্তিবেগের মান পৃথিবীর ক্ষেত্রে প্রায়—", listOf("7.9 km/s", "11.2 km/s", "3×10⁸ m/s", "9.8 m/s"), 1, "পৃথিবীর মুক্তিবেগ প্রায় 11.2 km/s।", "পদার্থ · মহাকর্ষ"),
    Mcq("mcq-10", "কোন যৌগে হাইড্রোজেন বন্ধন থাকে?", listOf("CH₄", "H₂O", "CO₂", "NaCl"), 1, "পানিতে (H₂O) অণুগুলোর মধ্যে হাইড্রোজেন বন্ধন থাকে।", "রসায়ন · বন্ধন")
)

val demoExams = listOf(
    ExamItem("exam-live-chem", "গুণগত রসায়ন — মডেল টেস্ট ২", ExamKind.LIVE, 10, demoMcqs.size, "শেষ হতে বাকি ৪২ মিনিট"),
    ExamItem("exam-up-vector", "ভেক্টর — অধ্যায়ভিত্তিক টেস্ট", ExamKind.UPCOMING, 20, 20, "আগামীকাল ১০টা"),
    ExamItem("exam-up-matrix", "উচ্চতর গণিত — ম্যাট্রিক্স ও নির্ণায়ক", ExamKind.UPCOMING, 25, 25, "শুক্রবার রাত ৯টা"),
    ExamItem("exam-up-physics", "পদার্থবিজ্ঞান — সাপ্তাহিক মডেল টেস্ট", ExamKind.UPCOMING, 50, 50, "রবিবার ১০টা"),
    ExamItem("exam-practice-physics", "পদার্থবিজ্ঞান অধ্যায়ভিত্তিক প্র্যাকটিস", ExamKind.PRACTICE, 10, demoMcqs.size),
    ExamItem("exam-practice-chem", "রসায়ন MCQ প্র্যাকটিস", ExamKind.PRACTICE, 10, demoMcqs.size),
    ExamItem("exam-practice-math", "গণিত শর্টকাট প্র্যাকটিস", ExamKind.PRACTICE, 10, demoMcqs.size),
    ExamItem("exam-past-newton", "নিউটনীয় বলবিদ্যা — অধ্যায় টেস্ট", ExamKind.PAST, 10, demoMcqs.size, "গত সপ্তাহে", pastScore = 8),
    ExamItem("exam-past-chem1", "গুণগত রসায়ন — মডেল টেস্ট ১", ExamKind.PAST, 10, demoMcqs.size, "২ সপ্তাহ আগে", pastScore = 7)
)

// Demo cohort scores (out of demoMcqs.size) used to compute merit rank.
val demoMeritCohort = listOf(
    "তানভীর হাসান" to 10, "সাদিয়া আফরিন" to 9, "রাকিব হাসান" to 9,
    "ফারিয়া আক্তার" to 8, "মেহজাবিন চৌধুরী" to 8, "সাকিব আল হাসান" to 7,
    "নুসরাত জাহান" to 7, "আরিফুল ইসলাম" to 6, "তামিম হোসেন" to 6,
    "শারমিন আক্তার" to 5, "রিফাত হাসান" to 5, "জান্নাতুল ফেরদৌস" to 4
)

val demoNotices = listOf(
    Notice("notice-1", "আজ রাত ৯টায় ভেক্টর লাইভ ক্লাস", "পদার্থবিজ্ঞান ভর্তি ব্যাচের ভেক্টর লাইভ ক্লাস আজ রাত ৯টায় শুরু হবে। ক্লাসের আগে অধ্যায়ের Lecture sheet দেখে নিও।", "২ ঘণ্টা আগে", "লাইভ ক্লাস"),
    Notice("notice-2", "গুণগত রসায়ন মডেল টেস্ট ২ চলমান", "মডেল টেস্ট ২ এখন চলছে। ১০টি MCQ, সময় ১০ মিনিট। সময়ের মধ্যে উত্তর দিয়ে জমা দাও।", "৫ ঘণ্টা আগে", "পরীক্ষা"),
    Notice("notice-3", "নতুন কোর্স: উচ্চতর গণিত MCQ প্র্যাকটিস", "৫০টি MCQ সেট নিয়ে নতুন প্র্যাকটিস কোর্স এসেছে। ভর্তি পরীক্ষার্থীদের জন্য বিশেষ ছাড় চলছে।", "গতকাল", "কোর্স"),
    Notice("notice-4", "ঈদের ছুটিতে ক্লাস বন্ধ থাকবে", "আগামী শুক্রবার থেকে তিন দিন লাইভ ক্লাস বন্ধ থাকবে। রেকর্ডেড ক্লাস ও পরীক্ষা যথারীতি চলবে।", "২ দিন আগে", "সাধারণ")
)

fun bnNum(n: Int): String = n.toString().map { c ->
    if (c.isDigit()) "০১২৩৪৫৬৭৮৯"[c - '0'] else c
}.joinToString("")

/** Convert Bangla digits in user input to ASCII digits, dropping other chars. */
fun asciiDigits(s: String): String = s.mapNotNull { c ->
    when {
        c.isDigit() -> c
        c in '০'..'৯' -> '0' + (c - '০')
        else -> null
    }
}.joinToString("")

/** BD lakh-style grouping: 100000 -> ৳১,০০,০০০ */
fun bnMoney(n: Int): String {
    val s = n.toString()
    val grouped = if (s.length <= 3) s else {
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val parts = mutableListOf<String>()
        while (rest.length > 2) {
            parts.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) parts.add(0, rest)
        (parts + last3).joinToString(",")
    }
    return "৳" + grouped.map { c -> if (c.isDigit()) "০১২৩৪৫৬৭৮৯"[c - '0'] else c }.joinToString("")
}

package com.mdhasibulislam.pathshala

import androidx.compose.ui.graphics.Color

data class Course(
    val id: Int,
    val title: String,
    val teacher: String,
    val category: String,
    val tag: String,
    val price: Int,
    val oldPrice: Int,
    val totalClasses: Int,
    val totalExams: Int,
    val rating: String,
    val color: Color,
    val shortName: String,
    val expiry: String,
    val published: Boolean = true
)

data class ClassItem(
    val id: Int,
    val courseId: Int,
    val chapter: String,
    val title: String,
    val duration: String,
    val type: String, // video, pdf, exam
    val teacher: String = "আরিফ স্যার"
)

data class Payment(
    val id: Int,
    val student: String,
    val course: String,
    val method: String,
    val trxId: String,
    val amount: Int,
    var status: String // Pending, Approved, Rejected
)

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val course: String,
    val progress: Int,
    var access: Boolean = true
)

data class Mcq(
    val question: String,
    val options: List<String>,
    val correct: Int,
    val explanation: String
)

data class Notice(val id: Int, val title: String, val body: String, val time: String, val tag: String)

val demoCourses = listOf(
    Course(1, "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", "আরিফ স্যার", "ভর্তি", "ভর্তি", 1499, 2500, 120, 40, "4.9", Color(0xFF14532D), "পদার্থ", "মেয়াদ: ৩১ ডিসেম্বর ২০২৭"),
    Course(2, "রসায়ন HSC ফাইনাল রিভিশন", "নুসরাত ম্যাম", "HSC", "HSC", 999, 1800, 85, 30, "4.9", Color(0xFF7C4A12), "রসায়ন", "মেয়াদ: ৩০ জুন ২০২৭"),
    Course(3, "উচ্চতর গণিত MCQ প্র্যাকটিস", "তানভীর স্যার", "ভর্তি", "ভর্তি", 799, 1500, 50, 50, "4.8", Color(0xFF1D4E6B), "গণিত", "মেয়াদ: ৩১ ডিসেম্বর ২০২৭"),
    Course(4, "জীববিজ্ঞান SSC সম্পূর্ণ কোর্স", "সাদিয়া ম্যাম", "SSC", "SSC", 699, 1200, 60, 25, "4.8", Color(0xFF5B3A8E), "জীব", "মেয়াদ: ৩১ মার্চ ২০২৭"),
    Course(5, "ভেক্টর ফ্রি ক্লাস সিরিজ", "আরিফ স্যার", "ফ্রি", "ফ্রি", 0, 0, 8, 4, "5.0", Color(0xFF0B6E4F), "ভেক্টর", "সবার জন্য উন্মুক্ত")
)

val demoClasses = listOf(
    ClassItem(1, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ১ · বল ও নিউটনের সূত্র", "৪৮ মিনিট", "video"),
    ClassItem(2, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ২ · ভরবেগ ও ঘাত বল", "৫২ মিনিট", "video"),
    ClassItem(3, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ৩ · ঘর্ষণ বল", "৪৫ মিনিট", "video"),
    ClassItem(4, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "ক্লাস ৪ · কেন্দ্রমুখী বল ও বাঁকা পথে গতি", "৫০ মিনিট", "video"),
    ClassItem(5, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "Lecture sheet · নিউটনীয় বলবিদ্যা", "PDF · ১২ পৃষ্ঠা", "pdf"),
    ClassItem(6, 1, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা", "অধ্যায়ভিত্তিক MCQ টেস্ট", "১০ প্রশ্ন · ১০ মিনিট", "exam"),
    ClassItem(7, 1, "অধ্যায় ৪ · কাজ, ক্ষমতা ও শক্তি", "ক্লাস ১ · কাজ ও শক্তির ধারণা", "৪৬ মিনিট", "video"),
    ClassItem(8, 2, "অধ্যায় ২ · গুণগত রসায়ন", "ক্লাস ১ · পরমাণুর মৌলিক কণিকা", "৫৫ মিনিট", "video", "নুসরাত ম্যাম"),
    ClassItem(9, 2, "অধ্যায় ২ · গুণগত রসায়ন", "Lecture sheet · গুণগত রসায়ন", "PDF · ১০ পৃষ্ঠা", "pdf", "নুসরাত ম্যাম")
)

val demoPayments = listOf(
    Payment(1, "রাকিব হাসান", "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", "bKash", "BKX8H2K9LM", 1499, "Pending"),
    Payment(2, "ফারিয়া আক্তার", "রসায়ন HSC ফাইনাল রিভিশন", "Nagad", "NG71KD03PX", 999, "Pending"),
    Payment(3, "সাকিব আল হাসান", "উচ্চতর গণিত MCQ প্র্যাকটিস", "bKash", "BKQ2M7Z81A", 799, "Pending"),
    Payment(4, "মেহজাবিন চৌধুরী", "পদার্থবিজ্ঞান ভর্তি ব্যাচ ২০২৭", "bKash", "BKP90XW34T", 1499, "Approved")
)

val demoStudents = listOf(
    Student("ST-1042", "হাসিবুল ইসলাম", "01XXXXXXXXX", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 68),
    Student("ST-1043", "তানভীর হাসান", "01XXXXXXXXX", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 82),
    Student("ST-1044", "সাদিয়া আফরিন", "01XXXXXXXXX", "রসায়ন HSC রিভিশন", 74),
    Student("ST-1045", "রাকিব হাসান", "01XXXXXXXXX", "পদার্থবিজ্ঞান ভর্তি ব্যাচ", 15),
    Student("ST-1046", "ফারিয়া আক্তার", "01XXXXXXXXX", "রসায়ন HSC রিভিশন", 41)
)

val demoMcqs = listOf(
    Mcq("কোনটি আইসোইলেকট্রনিক যুগল?", listOf("Na⁺ ও Mg²⁺", "O²⁻ ও F⁻", "Ca²⁺ ও Cl⁻", "K⁺ ও S²⁻"), 1, "O²⁻ ও F⁻ — দুটোরই ইলেকট্রন সংখ্যা ১০টি, তাই আইসোইলেকট্রনিক।"),
    Mcq("কেন্দ্রমুখী বলের সূত্র কোনটি?", listOf("F = mv/r", "F = mv²/r", "F = mvr", "F = mv²r"), 1, "কেন্দ্রমুখী বল F = mv²/r। বেগ দ্বিগুণ হলে বল চার গুণ হয়।"),
    Mcq("ভেক্টর A ও B-এর ডট গুণফল শূন্য হলে তাদের মধ্যবর্তী কোণ কত?", listOf("0°", "45°", "90°", "180°"), 2, "A·B = AB cosθ = 0 হলে cosθ = 0, অর্থাৎ θ = 90°।"),
    Mcq("pH = 3 হলে দ্রবণে H⁺-এর ঘনমাত্রা কত?", listOf("10⁻³ M", "3 M", "10³ M", "0.3 M"), 0, "pH = -log[H⁺], তাই [H⁺] = 10⁻³ M।"),
    Mcq("ম্যাট্রিক্সের নির্ণায়ক শূন্য হলে ম্যাট্রিক্সটি—", listOf("অভেদ ম্যাট্রিক্স", "ব্যতিক্রমী (singular)", "প্রতিসম", "শূন্য ম্যাট্রিক্স"), 1, "নির্ণায়ক শূন্য হলে ম্যাট্রিক্স ব্যতিক্রমী, এর বিপরীত ম্যাট্রিক্স থাকে না।"),
    Mcq("কাজের একক কোনটি?", listOf("ওয়াট", "নিউটন", "জুল", "প্যাসকেল"), 2, "কাজের SI একক জুল (J)। ওয়াট ক্ষমতার একক।"),
    Mcq("কোনটি তেজস্ক্রিয় আইসোটোপ?", listOf("C-12", "C-14", "O-16", "H-1"), 1, "C-14 তেজস্ক্রিয়, কার্বন ডেটিং-এ ব্যবহৃত হয়।"),
    Mcq("sin²θ + cos²θ = ?", listOf("0", "2", "1", "tanθ"), 2, "মৌলিক ত্রিকোণমিতিক অভেদ: sin²θ + cos²θ = 1।"),
    Mcq("মুক্তিবেগের মান পৃথিবীর ক্ষেত্রে প্রায়—", listOf("7.9 km/s", "11.2 km/s", "3×10⁸ m/s", "9.8 m/s"), 1, "পৃথিবীর মুক্তিবেগ প্রায় 11.2 km/s।"),
    Mcq("কোন যৌগে হাইড্রোজেন বন্ধন থাকে?", listOf("CH₄", "H₂O", "CO₂", "NaCl"), 1, "পানিতে (H₂O) অণুগুলোর মধ্যে হাইড্রোজেন বন্ধন থাকে।")
)

val demoNotices = listOf(
    Notice(1, "আজ রাত ৯টায় ভেক্টর লাইভ ক্লাস", "পদার্থবিজ্ঞান ভর্তি ব্যাচের ভেক্টর লাইভ ক্লাস আজ রাত ৯টায় শুরু হবে। ক্লাসের আগে অধ্যায়ের Lecture sheet দেখে নিও।", "২ ঘণ্টা আগে", "লাইভ ক্লাস"),
    Notice(2, "গুণগত রসায়ন মডেল টেস্ট ২ চলমান", "মডেল টেস্ট ২ এখন চলছে। ১০টি MCQ, সময় ১০ মিনিট, প্রতিটি ভুল উত্তরে -০.২৫ নম্বর কাটা যাবে।", "৫ ঘণ্টা আগে", "পরীক্ষা"),
    Notice(3, "নতুন কোর্স: উচ্চতর গণিত MCQ প্র্যাকটিস", "৫০টি MCQ সেট নিয়ে নতুন প্র্যাকটিস কোর্স এসেছে। ভর্তি পরীক্ষার্থীদের জন্য বিশেষ ছাড় চলছে।", "গতকাল", "কোর্স"),
    Notice(4, "ঈদের ছুটিতে ক্লাস বন্ধ থাকবে", "আগামী শুক্রবার থেকে তিন দিন লাইভ ক্লাস বন্ধ থাকবে। রেকর্ডেড ক্লাস ও পরীক্ষা যথারীতি চলবে।", "২ দিন আগে", "সাধারণ")
)

fun bnNum(n: Int): String = n.toString().map { c ->
    if (c.isDigit()) "০১২৩৪৫৬৭৮৯"[c - '0'] else c
}.joinToString("")

fun bnMoney(n: Int): String {
    val s = n.toString()
    val grouped = if (s.length > 3) s.dropLast(3) + "," + s.takeLast(3) else s
    return "৳" + grouped.map { c -> if (c.isDigit()) "০১২৩৪৫৬৭৮৯"[c - '0'] else c }.joinToString("")
}

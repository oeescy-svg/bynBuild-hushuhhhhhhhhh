package com.qahwacode.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class Lesson(var title: String, var summary: String, var body: String)
data class Course(var title: String, var subtitle: String, val lessons: MutableList<Lesson>)

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("owner_settings", Context.MODE_PRIVATE) }
    private var dark = true
    private var language = "ar"
    private lateinit var root: LinearLayout
    private val mint = Color.rgb(62, 220, 176)
    private var courses = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dark = prefs.getBoolean("dark", true)
        language = prefs.getString("language", "ar") ?: "ar"
        loadCourses()
        if (!prefs.contains("pass_hash")) showSetup() else showLogin()
    }

    private fun defaultCourses() = mutableListOf(
        Course("الأمن السيبراني", "أساسيات حماية الأجهزة والبيانات", mutableListOf(
            Lesson("مبادئ الأمن السيبراني", "السرية والسلامة والتوافر", "الأمن السيبراني هو حماية الأنظمة والشبكات والبيانات من الوصول أو التغيير أو التعطيل غير المصرح به.\n\nالمبادئ الأساسية:\n1. السرية: لا يطّلع على البيانات إلا المصرح لهم.\n2. السلامة: تبقى البيانات صحيحة ولا تتغير دون إذن.\n3. التوافر: تبقى الخدمات متاحة عند الحاجة.\n\nابدأ بحصر الأصول المهمة وتحديد المخاطر وتطبيق ضوابط مناسبة."),
            Lesson("كلمات المرور والمصادقة", "حماية الحسابات", "استخدم كلمة مرور طويلة وفريدة لكل خدمة، ولا تعِد استخدامها. فعّل المصادقة متعددة العوامل، ولا تشارك رموز التحقق مع أي شخص. راجع الجلسات ووسائل الاسترداد دورياً."),
            Lesson("التصيد والهندسة الاجتماعية", "تمييز الرسائل المشبوهة", "تحقق من عنوان المرسل والنطاق والروابط والمرفقات غير المتوقعة. لا تستجب للضغط والاستعجال. افتح الموقع الرسمي بكتابة عنوانه بنفسك، وأبلغ فريق الدعم عن الرسائل المشبوهة."),
            Lesson("النسخ الاحتياطي والاستجابة", "تقليل أثر فقدان البيانات", "احتفظ بنسخ احتياطية وفق قاعدة 3-2-1: ثلاث نسخ، على نوعي تخزين، ونسخة منفصلة. اختبر الاستعادة، ووثّق الحوادث واطلب مساعدة المختصين.")
        )),
        Course("شبكات الحاسوب", "مفاهيم الشبكات والبروتوكولات", mutableListOf(
            Lesson("ما هي شبكة الحاسوب؟", "الأجهزة التي تتبادل البيانات", "شبكة الحاسوب مجموعة أجهزة مترابطة تتبادل البيانات والموارد. الشبكة المحلية LAN تغطي مساحة محدودة، أما WAN فتربط مواقع متباعدة. من مكوناتها المحولات والموجهات ونقاط الوصول."),
            Lesson("عناوين IP وDNS", "العنونة وحل أسماء النطاقات", "عنوان IP يعرّف واجهة جهاز على الشبكة. يحدد قناع الشبكة الجزء الخاص بالشبكة والمضيف. DNS يحوّل أسماء النطاقات إلى عناوين IP. لا تشارك بيانات الشبكة الداخلية علناً."),
            Lesson("TCP وUDP", "بروتوكولات النقل", "TCP يهتم بترتيب البيانات وإعادة إرسال ما يفقد منها. UDP يرسل الحزم دون اتصال مماثل ويقلل بعض التأخير. يعتمد الاختيار على متطلبات التطبيق."),
            Lesson("استكشاف أعطال الشبكة", "تشخيص منظم", "تحقق من الطاقة والاتصال، ثم إعدادات IP والبوابة وDNS. اختبر الاتصال المحلي والخارجي، وسجّل رسائل الخطأ والتغييرات الأخيرة. اختبر فقط الشبكات التي تملكها أو لديك تصريح بإدارتها.")
        )),
        Course("الذكاء الاصطناعي", "مفاهيم عملية للاستخدام المسؤول", mutableListOf(
            Lesson("ما هو الذكاء الاصطناعي؟", "أنظمة تنفذ مهاماً ذكية", "الذكاء الاصطناعي مجال يطور أنظمة تنفذ مهاماً مثل فهم اللغة والتصنيف والتنبؤ. تعلم الآلة فرع يتعلم الأنماط من البيانات. النموذج ينتج مخرجات وفق ما تعلمه ولا يضمن صحة كل نتيجة."),
            Lesson("كتابة الأوامر بوضوح", "تحسين النتائج", "حدد المهمة والسياق والمطلوب والقيود وشكل الإخراج. مثال: اشرح DNS لطالب مبتدئ في خمس نقاط مع مثال آمن. راجع النتيجة ولا تعتبرها صحيحة لمجرد أنها واثقة."),
            Lesson("التحقق من مخرجات AI", "تقليل الأخطاء", "قد تنتج الأنظمة معلومات غير دقيقة أو مراجع غير موجودة. تحقق من الحقائق المهمة عبر مصادر موثوقة. لا تدخل كلمات مرور أو بيانات سرية في أدوات لا تعرف سياسة بياناتها."),
            Lesson("استخدامات عملية", "الدراسة والعمل", "يمكن استخدام AI لتنظيم الأفكار وشرح المفاهيم وتوليد أمثلة ومراجعة مسودات. اجعل الإنسان مسؤولاً عن القرارات المهمة واحترم الخصوصية وحقوق النشر.")
        )),
        Course("المعالجة والإدارة", "تنظيم العمل والملفات والعمليات", mutableListOf(
            Lesson("إدارة المهام والأولويات", "تحويل الأهداف إلى خطوات", "حوّل الهدف إلى مهام صغيرة، وحدد المسؤول والموعد والمخرج. رتّب العمل حسب الأهمية والاستعجال واترك وقتاً للمراجعة والطوارئ."),
            Lesson("إدارة الملفات", "هيكل واضح ونسخ منظمة", "استخدم أسماء واضحة ومجلدات بحسب المشروع. تجنب النسخ المتعددة غير المفهومة، واحتفظ بسجل للتغييرات ونسخ احتياطية وصلاحيات وصول مناسبة."),
            Lesson("إدارة المشاريع", "النطاق والوقت والمخاطر", "حدد نطاق المشروع وما هو خارجه، وقسّم العمل إلى مراحل ومخرجات قابلة للقياس. تابع الوقت والجودة والمخاطر وقيّم أثر تغييرات المتطلبات."),
            Lesson("تحسين سير العمل", "تقليل التكرار وقياس النتائج", "ارسم خطوات العملية، وحدد التأخير والتكرار. حسّن خطوة واحدة في كل مرة وقِس أثر التغيير، ثم وثّق الإجراء الجديد.")
        ))
    )

    private fun loadCourses() {
        val raw = prefs.getString("course_data", null)
        if (raw.isNullOrBlank()) { courses = defaultCourses(); saveCourses(); return }
        try {
            val arr = JSONArray(raw)
            val loaded = mutableListOf<Course>()
            for (i in 0 until arr.length()) {
                val c = arr.getJSONObject(i); val lessons = mutableListOf<Lesson>()
                val la = c.optJSONArray("lessons") ?: JSONArray()
                for (j in 0 until la.length()) {
                    val l = la.getJSONObject(j)
                    lessons.add(Lesson(l.optString("title"), l.optString("summary"), l.optString("body")))
                }
                loaded.add(Course(c.optString("title"), c.optString("subtitle"), lessons))
            }
            courses = if (loaded.isEmpty()) defaultCourses() else loaded
        } catch (_: Exception) { courses = defaultCourses(); saveCourses() }
    }

    private fun saveCourses() {
        val arr = JSONArray()
        courses.forEach { c ->
            val lessons = JSONArray()
            c.lessons.forEach { l ->
                lessons.put(JSONObject().put("title", l.title).put("summary", l.summary).put("body", l.body))
            }
            arr.put(JSONObject().put("title", c.title).put("subtitle", c.subtitle).put("lessons", lessons))
        }
        prefs.edit().putString("course_data", arr.toString()).apply()
    }

    private fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 150_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return bytes.joinToString("") { "%02x".format(it) }
    }
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
    private fun unhex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()


    private fun tr(s: String): String {
        if (language != "en") return s
        val words = mapOf(
            "قهوة وكود" to "Qahwa & Code",
            "لوحة إدارة المالك • الإصدار 5.0" to "Owner Dashboard • Version 5.0",
            "إنشاء حساب المالك" to "Create Owner Account",
            "أنشئ كلمة مرور قوية. لا توجد كلمة مرور افتراضية." to "Create a strong password. No default password is provided.",
            "كلمة المرور (8 أحرف على الأقل)" to "Password (at least 8 characters)",
            "تأكيد كلمة المرور" to "Confirm password",
            "بوابة المالك" to "Owner Login",
            "تم إيقاف الدخول بعد خمس محاولات. أعد ضبط بيانات التطبيق من إعدادات Android إذا كنت المالك." to "Login is locked after five attempts. If you are the owner, reset app data in Android settings.",
            "كلمة مرور المالك" to "Owner password",
            "تسجيل الدخول" to "Sign in",
            "كلمة المرور غير صحيحة" to "Incorrect password",
            "استخدم 8 أحرف على الأقل" to "Use at least 8 characters",
            "كلمتا المرور غير متطابقتين" to "Passwords do not match",
            "لوحة إدارة المالك" to "Owner Dashboard",
            "محرر الأقسام والدروس" to "Sections & Lessons Editor",
            "إحصائيات التعلّم" to "Learning Statistics",
            "الدروس المفضلة" to "Favorite Lessons",
            "بحث في المكتبة التعليمية" to "Search Learning Library",
            "مركز الأدوات التعليمية" to "Learning Tools Center",
            "مساعد تجهيز أوامر AI" to "AI Prompt Helper",
            "إعدادات التطبيق والتواصل" to "App & Contact Settings",
            "تغيير كلمة مرور المالك" to "Change Owner Password",
            "معاينة التطبيق كمتعلم" to "Preview as Learner",
            "تسجيل الخروج" to "Log out",
            "إعدادات التطبيق" to "App Settings",
            "اسم التطبيق" to "App Name",
            "رابط التواصل أو اسم مستخدم Telegram" to "Contact URL or Telegram username",
            "رابط أو اسم المستخدم للتواصل" to "Contact URL or username",
            "الوضع الداكن" to "Dark Mode",
            "حفظ الإعدادات" to "Save Settings",
            "تم حفظ الإعدادات" to "Settings saved",
            "فتح رابط التواصل" to "Open Contact Link",
            "أدخل رابط التواصل أولاً" to "Enter a contact link first",
            "تعذر فتح الرابط" to "Could not open link",
            "العودة" to "Back",
            "مكتبة قهوة وكود" to "Qahwa & Code Library",
            "اختر القسم لعرض الدروس" to "Choose a section to view its lessons",
            "بحث عن درس" to "Search for a lesson",
            "إحصائيات تقدمي" to "My Progress",
            "العودة إلى لوحة الإدارة" to "Back to Owner Dashboard",
            "العودة للأقسام" to "Back to Sections",
            "إزالة من المفضلة ★" to "Remove from Favorites ★",
            "إضافة إلى المفضلة ☆" to "Add to Favorites ☆",
            "تمت قراءة الدرس" to "Mark Lesson as Read",
            "تم حفظ تقدمك" to "Progress saved",
            "العودة إلى الدروس" to "Back to Lessons",
            "اختبار أساسيات الشبكات" to "Networking Basics Quiz",
            "قاموس مصطلحات التقنية" to "Technology Glossary",
            "البحث في المكتبة" to "Search Library",
            "اكتب عنوان درس أو كلمة من المحتوى" to "Enter a lesson title or keyword",
            "بحث" to "Search",
            "اكتب كلمة للبحث" to "Enter a search term",
            "لا توجد نتائج مطابقة." to "No matching results.",
            "رجوع" to "Back",
            "محرر المحتوى" to "Content Editor",
            "يمكنك إضافة الأقسام وتعديلها وحذفها، وإدارة الدروس داخل كل قسم." to "Add, edit, or delete sections and manage lessons in each section.",
            "+ إضافة قسم جديد" to "+ Add New Section",
            "قسم جديد" to "New Section",
            "اسم القسم" to "Section Name",
            "وصف القسم" to "Section Description",
            "اسم القسم مطلوب" to "Section name is required",
            "فتح وإدارة الدروس" to "Open & Manage Lessons",
            "تعديل اسم ووصف القسم" to "Edit Section Name & Description",
            "تعديل القسم" to "Edit Section",
            "حذف القسم" to "Delete Section",
            "حذف القسم وكل دروسه؟" to "Delete this section and all its lessons?",
            "حذف" to "Delete",
            "إلغاء" to "Cancel",
            "حفظ" to "Save",
            "اللغة" to "Language",
            "العربية" to "Arabic",
            "الإنكليزية" to "English",
            "تم تغيير اللغة" to "Language changed",
            "أقسام" to "sections",
            "درساً" to "lessons",
            "درساً مكتمل" to "lessons completed",
            "المفضلة:" to "Favorites:",
            "محاولات الاختبار:" to "Quiz attempts:",
            "أفضل نتيجة:" to "Best score:"
        )
        return words[s] ?: s
    }

    private fun page(): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 26)
            setBackgroundColor(if (dark) Color.rgb(9,15,27) else Color.rgb(244,247,251))
        }
        val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
        return root
    }
    private fun txt(s: String, size: Float = 16f, accent: Boolean = false): TextView =
        TextView(this).apply {
            text = tr(s); textSize = size; gravity = Gravity.CENTER
            setTextColor(if (accent) mint else if (dark) Color.WHITE else Color.rgb(25,35,50))
            setPadding(8, 9, 8, 9)
        }
    private fun edit(hint: String, multiline: Boolean = false, secret: Boolean = false) = EditText(this).apply {
        this.hint = tr(hint)
        inputType = when {
            secret -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            multiline -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            else -> InputType.TYPE_CLASS_TEXT
        }
        isSingleLine = !multiline
        if (multiline) minLines = 3
        setTextColor(if (dark) Color.WHITE else Color.BLACK); setHintTextColor(Color.GRAY)
        setPadding(14, 8, 14, 8); setBackgroundColor(if (dark) Color.rgb(24,35,54) else Color.WHITE)
    }
    private fun btn(s: String, action: () -> Unit) = Button(this).apply {
        text = tr(s); isAllCaps = false; setTextColor(Color.BLACK); setBackgroundColor(mint)
        setOnClickListener { action() }
    }
    private fun toast(s: String) = Toast.makeText(this, tr(s), Toast.LENGTH_SHORT).show()
    private fun askFields(title: String, fields: List<Pair<String,String>>, done: (List<String>) -> Unit) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 8, 18, 8) }
        val inputs = fields.map { (hint, value) ->
            val e = edit(tr(hint), multiline = hint.contains("المحتوى") || hint.contains("الوصف"))
            e.setText(value); box.addView(e, LinearLayout.LayoutParams(-1, if (e.minLines > 1) 150 else -2))
            e
        }
        val scroll = ScrollView(this); scroll.addView(box)
        AlertDialog.Builder(this).setTitle(tr(title)).setView(scroll)
            .setPositiveButton("حفظ") { _, _ -> done(inputs.map { it.text.toString().trim() }) }
            .setNegativeButton("إلغاء", null).show()
    }

    private fun showSetup() {
        page(); root.addView(txt("قهوة وكود", 30f, true)); root.addView(txt("إنشاء حساب المالك", 21f))
        root.addView(txt("أنشئ كلمة مرور قوية. لا توجد كلمة مرور افتراضية."))
        val a = edit("كلمة المرور (8 أحرف على الأقل)", secret = true)
        val b = edit("تأكيد كلمة المرور", secret = true); root.addView(a); root.addView(b)
        root.addView(btn("إنشاء حساب المالك") {
            if (a.text.length < 8) toast("استخدم 8 أحرف على الأقل")
            else if (a.text.toString() != b.text.toString()) toast("كلمتا المرور غير متطابقتين")
            else {
                val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
                prefs.edit().putString("salt", hex(salt)).putString("pass_hash", hash(a.text.toString(), salt)).apply()
                showDashboard()
            }
        })
    }
    private fun showLogin() {
        page(); root.addView(txt("قهوة وكود", 30f, true)); root.addView(txt("بوابة المالك", 21f))
        if (prefs.getInt("attempts", 0) >= 5) {
            root.addView(txt("تم إيقاف الدخول بعد خمس محاولات. أعد ضبط بيانات التطبيق من إعدادات Android إذا كنت المالك.")); return
        }
        val p = edit("كلمة مرور المالك", secret = true); root.addView(p)
        root.addView(btn("تسجيل الدخول") {
            val salt = unhex(prefs.getString("salt", "") ?: "")
            val good = MessageDigest.isEqual(hash(p.text.toString(), salt).toByteArray(), (prefs.getString("pass_hash", "") ?: "").toByteArray())
            if (good) { prefs.edit().putInt("attempts", 0).apply(); showDashboard() }
            else { prefs.edit().putInt("attempts", prefs.getInt("attempts", 0) + 1).apply(); toast("كلمة المرور غير صحيحة"); showLogin() }
        })
    }

    private fun showDashboard() {
        page()
        root.addView(txt(prefs.getString("app_title", "قهوة وكود") ?: "قهوة وكود", 30f, true))
        root.addView(txt("لوحة إدارة المالك • الإصدار 5.0", 18f))
        val totalLessons = courses.sumOf { it.lessons.size }
        val completed = prefs.getStringSet("completed_lessons", emptySet()) ?: emptySet()
        val favorites = prefs.getStringSet("favorite_lessons", emptySet()) ?: emptySet()
        root.addView(txt("${courses.size} أقسام  •  $totalLessons درساً  •  ${completed.size} درساً مكتمل"))
        root.addView(txt("المفضلة: ${favorites.size}  •  محاولات الاختبار: ${prefs.getInt("quiz_attempts", 0)}  •  أفضل نتيجة: ${prefs.getInt("quiz_best", 0)}/5"))
        root.addView(btn("محرر الأقسام والدروس") { showContentManager() })
        root.addView(btn("إحصائيات التعلّم") { showLearningStats() })
        root.addView(btn("الدروس المفضلة") { showFavorites() })
        root.addView(btn("بحث في المكتبة التعليمية") { showSearch() })
        root.addView(btn("مركز الأدوات التعليمية") { showTools() })
        root.addView(btn("مساعد تجهيز أوامر AI") { showAiPromptHelper() })
        root.addView(btn("إعدادات التطبيق والتواصل") { showSettings() })
        root.addView(btn("تغيير كلمة مرور المالك") { changePassword() })
        root.addView(btn("معاينة التطبيق كمتعلم") { showLearningHome() })
        root.addView(btn("تسجيل الخروج") { showLogin() })
    }

    private fun showLearningStats() {
        page()
        val total = courses.sumOf { it.lessons.size }
        val done = prefs.getStringSet("completed_lessons", emptySet()) ?: emptySet()
        val validDone = done.count { key -> courses.any { c -> c.lessons.any { lessonKey(c, it) == key } } }
        val percent = if (total == 0) 0 else (validDone * 100 / total)
        root.addView(txt("إحصائيات التعلّم", 26f, true))
        root.addView(txt("تقدم قراءة الدروس: $validDone من $total"))
        root.addView(txt("نسبة الإنجاز: $percent%"))
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progress = percent
        }
        root.addView(bar, LinearLayout.LayoutParams(-1, 18))
        root.addView(txt("محاولات الاختبار: ${prefs.getInt("quiz_attempts", 0)}"))
        root.addView(txt("آخر نتيجة: ${prefs.getInt("quiz_last", 0)} من 5"))
        root.addView(txt("أفضل نتيجة: ${prefs.getInt("quiz_best", 0)} من 5"))
        root.addView(btn("تصفير إحصائيات التعلّم") {
            AlertDialog.Builder(this).setMessage("سيتم حذف سجل الإنجاز ونتائج الاختبارات فقط.")
                .setPositiveButton("تصفير") { _, _ ->
                    prefs.edit().remove("completed_lessons").remove("read_count")
                        .putInt("quiz_attempts", 0).putInt("quiz_best", 0).putInt("quiz_last", 0).apply()
                    showLearningStats()
                }.setNegativeButton("إلغاء", null).show()
        })
        root.addView(btn("العودة") { showDashboard() })
    }

    private fun showFavorites() {
        page(); root.addView(txt("الدروس المفضلة", 25f, true))
        val favs = prefs.getStringSet("favorite_lessons", emptySet()) ?: emptySet()
        var count = 0
        courses.forEach { c -> c.lessons.forEach { l ->
            if (favs.contains(lessonKey(c, l))) {
                count++
                root.addView(btn("${c.title} — ${l.title}") { showLesson(c, l) })
            }
        } }
        if (count == 0) root.addView(txt("لا توجد دروس مفضلة بعد. افتح أي درس واضغط إضافة إلى المفضلة."))
        root.addView(btn("العودة") { showDashboard() })
    }

    private fun showAiPromptHelper() {
        page(); root.addView(txt("مساعد تجهيز أوامر AI", 25f, true))
        root.addView(txt("هذه أداة لصياغة طلب واضح يمكنك نسخه إلى خدمة ذكاء اصطناعي خارجية. لا يوجد اتصال AI مباشر أو إرسال تلقائي للبيانات."))
        val topic = edit("اكتب الموضوع الذي تريد فهمه")
        val level = edit("مستواك: مبتدئ / متوسط / متقدم")
        val goal = edit("ماذا تريد أن تحصل عليه؟")
        root.addView(topic); root.addView(level); root.addView(goal)
        root.addView(btn("إنشاء أمر ونسخه") {
            if (topic.text.isBlank()) toast("اكتب الموضوع أولاً")
            else {
                val prompt = "اشرح الموضوع التالي باللغة العربية: ${topic.text}\nمستواي: ${level.text.ifBlank { "مبتدئ" }}\nهدفي: ${goal.text.ifBlank { "فهم الأساسيات" }}\nنظّم الإجابة إلى: شرح مبسط، أمثلة آمنة، أخطاء شائعة، ثم أسئلة قصيرة لاختبار الفهم. لا تفترض معلومات غير مؤكدة."
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("AI study prompt", prompt))
                toast("تم نسخ الأمر. الصقه في خدمة AI التي تستخدمها.")
            }
        })
        root.addView(btn("العودة إلى لوحة الإدارة") { showDashboard() })
    }

    private fun showContentManager() {
        page(); root.addView(txt("محرر المحتوى", 26f, true))
        root.addView(txt("يمكنك إضافة الأقسام وتعديلها وحذفها، وإدارة الدروس داخل كل قسم."))
        root.addView(btn("+ إضافة قسم جديد") {
            askFields("قسم جديد", listOf("اسم القسم" to "", "وصف القسم" to "")) { v ->
                if (v[0].isBlank()) toast("اسم القسم مطلوب")
                else { courses.add(Course(v[0], v[1], mutableListOf())); saveCourses(); showContentManager() }
            }
        })
        courses.toList().forEach { course ->
            val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(8,8,8,8); setBackgroundColor(if (dark) Color.rgb(24,35,54) else Color.WHITE) }
            card.addView(txt(course.title, 19f, true))
            card.addView(txt("${course.subtitle}\n${course.lessons.size} درس", 13f))
            card.addView(btn("فتح وإدارة الدروس") { showLessonManager(course) })
            card.addView(btn("تعديل اسم ووصف القسم") {
                askFields("تعديل القسم", listOf("اسم القسم" to course.title, "وصف القسم" to course.subtitle)) { v ->
                    if (v[0].isNotBlank()) { course.title = v[0]; course.subtitle = v[1]; saveCourses(); showContentManager() }
                }
            })
            card.addView(btn("حذف القسم") {
                AlertDialog.Builder(this).setMessage("حذف القسم وكل دروسه؟")
                    .setPositiveButton("حذف") { _, _ -> courses.remove(course); saveCourses(); showContentManager() }
                    .setNegativeButton("إلغاء", null).show()
            })
            root.addView(card, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = 12 })
        }
        root.addView(btn("العودة إلى لوحة الإدارة") { showDashboard() })
    }

    private fun showLessonManager(course: Course) {
        page(); root.addView(txt(course.title, 25f, true))
        root.addView(btn("+ إضافة درس") {
            askFields("درس جديد", listOf("عنوان الدرس" to "", "ملخص قصير" to "", "المحتوى التعليمي" to "")) { v ->
                if (v[0].isBlank() || v[2].isBlank()) toast("العنوان والمحتوى مطلوبان")
                else { course.lessons.add(Lesson(v[0], v[1], v[2])); saveCourses(); showLessonManager(course) }
            }
        })
        course.lessons.toList().forEachIndexed { index, lesson ->
            val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(8,6,8,6); setBackgroundColor(if (dark) Color.rgb(24,35,54) else Color.WHITE) }
            card.addView(txt("${index+1}. ${lesson.title}", 18f, true))
            card.addView(txt(lesson.summary, 13f))
            card.addView(btn("تعديل الدرس") {
                askFields("تعديل الدرس", listOf("عنوان الدرس" to lesson.title, "ملخص قصير" to lesson.summary, "المحتوى التعليمي" to lesson.body)) { v ->
                    if (v[0].isNotBlank() && v[2].isNotBlank()) {
                        lesson.title = v[0]; lesson.summary = v[1]; lesson.body = v[2]; saveCourses(); showLessonManager(course)
                    } else toast("العنوان والمحتوى مطلوبان")
                }
            })
            card.addView(btn("حذف الدرس") {
                AlertDialog.Builder(this).setMessage("هل تريد حذف هذا الدرس؟")
                    .setPositiveButton("حذف") { _, _ -> course.lessons.remove(lesson); saveCourses(); showLessonManager(course) }
                    .setNegativeButton("إلغاء", null).show()
            })
            root.addView(card, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = 10 })
        }
        root.addView(btn("العودة إلى الأقسام") { showContentManager() })
    }

    private fun displayCourseTitle(value: String): String = if (language != "en") value else when (value) {
        "الأمن السيبراني" -> "Cybersecurity"
        "شبكات الحاسوب" -> "Computer Networks"
        "الذكاء الاصطناعي" -> "Artificial Intelligence"
        "المعالجة والإدارة" -> "Processing & Management"
        else -> value
    }

    private fun displayLessonTitle(value: String): String = if (language != "en") value else when (value) {
        "مبادئ الأمن السيبراني" -> "Cybersecurity Fundamentals"
        "كلمات المرور والمصادقة" -> "Passwords & Authentication"
        "التصيد والهندسة الاجتماعية" -> "Phishing & Social Engineering"
        "النسخ الاحتياطي والاستجابة" -> "Backup & Incident Response"
        "ما هي شبكة الحاسوب؟" -> "What Is a Computer Network?"
        "عناوين IP وDNS" -> "IP Addresses & DNS"
        "استكشاف أعطال الشبكة" -> "Network Troubleshooting"
        "ما هو الذكاء الاصطناعي؟" -> "What Is Artificial Intelligence?"
        "كتابة الأوامر بوضوح" -> "Writing Clear Prompts"
        "التحقق من مخرجات AI" -> "Verifying AI Outputs"
        "استخدامات عملية" -> "Practical Uses"
        "إدارة المهام والأولويات" -> "Task & Priority Management"
        "إدارة الملفات" -> "File Management"
        "إدارة المشاريع" -> "Project Management"
        "تحسين سير العمل" -> "Workflow Improvement"
        else -> value
    }

    private fun showLearningHome() {
        page(); root.addView(txt("مكتبة قهوة وكود", 27f, true)); root.addView(txt("اختر القسم لعرض الدروس"))
        courses.forEach { c -> root.addView(btn("${displayCourseTitle(c.title)} • ${c.lessons.size} lessons") { showCourse(c) }) }
        root.addView(btn("بحث عن درس") { showSearch() })
        root.addView(btn("الدروس المفضلة") { showFavorites() })
        root.addView(btn("إحصائيات تقدمي") { showLearningStats() })
        root.addView(btn("مركز الأدوات التعليمية") { showTools() })
        root.addView(btn("العودة إلى لوحة الإدارة") { showDashboard() })
    }
    private fun showCourse(course: Course) {
        page(); root.addView(txt(displayCourseTitle(course.title), 25f, true)); root.addView(txt(course.subtitle))
        course.lessons.forEachIndexed { i, lesson ->
            root.addView(btn("${i+1}. ${displayLessonTitle(lesson.title)}\n${lesson.summary}") { showLesson(course, lesson) })
        }
        root.addView(btn("العودة للأقسام") { showLearningHome() })
    }
    private fun lessonKey(course: Course, lesson: Lesson) = "${course.title}::${lesson.title}"

    private fun showLesson(course: Course, lesson: Lesson) {
        page(); root.addView(txt(displayLessonTitle(lesson.title), 24f, true)); root.addView(txt(displayCourseTitle(course.title), 14f))
        val body = txt(lesson.body, 16f); body.gravity = Gravity.START; root.addView(body)
        val key = lessonKey(course, lesson)
        val favs = prefs.getStringSet("favorite_lessons", emptySet())?.toMutableSet() ?: mutableSetOf()
        root.addView(btn(if (favs.contains(key)) "إزالة من المفضلة ★" else "إضافة إلى المفضلة ☆") {
            val updated = prefs.getStringSet("favorite_lessons", emptySet())?.toMutableSet() ?: mutableSetOf()
            if (updated.contains(key)) updated.remove(key) else updated.add(key)
            prefs.edit().putStringSet("favorite_lessons", updated).apply()
            showLesson(course, lesson)
        })
        root.addView(btn("تمت قراءة الدرس") {
            val done = prefs.getStringSet("completed_lessons", emptySet())?.toMutableSet() ?: mutableSetOf()
            done.add(key)
            prefs.edit().putStringSet("completed_lessons", done).putInt("read_count", prefs.getInt("read_count", 0) + 1).apply()
            toast("تم حفظ تقدمك"); showCourse(course)
        })
        root.addView(btn("العودة إلى الدروس") { showCourse(course) })
    }

    private fun showSearch() {
        page(); root.addView(txt("البحث في المكتبة", 25f, true))
        val query = edit("اكتب عنوان درس أو كلمة من المحتوى"); root.addView(query)
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(btn("بحث") {
            results.removeAllViews()
            val q = query.text.toString().trim()
            if (q.isBlank()) toast("اكتب كلمة للبحث")
            else {
                var count = 0
                courses.forEach { c -> c.lessons.forEach { l ->
                    if (("${c.title} ${l.title} ${l.summary} ${l.body}").contains(q, ignoreCase = true)) {
                        count++; results.addView(btn("${c.title} — ${l.title}") { showLesson(c,l) })
                    }
                } }
                if (count == 0) results.addView(txt("لا توجد نتائج مطابقة."))
            }
        })
        root.addView(results)
        root.addView(btn("رجوع") { showLearningHome() })
    }

    private fun showTools() {
        page(); root.addView(txt("مركز الأدوات التعليمية", 25f, true))
        root.addView(btn("اختبار أساسيات الشبكات") { startQuiz() })
        root.addView(btn("قاموس مصطلحات التقنية") { showGlossary() })
        root.addView(btn("مساعد تجهيز أوامر AI") { showAiPromptHelper() })
        root.addView(btn("العودة") { showLearningHome() })
    }
    private fun startQuiz() {
        val questions = listOf(
            Triple("ما وظيفة DNS؟", listOf("تحويل أسماء النطاقات إلى عناوين IP", "تشفير القرص", "زيادة سرعة المعالج"), 0),
            Triple("أي بروتوكول يهتم بترتيب البيانات وإعادة إرسال المفقود؟", listOf("UDP", "TCP", "HTML"), 1),
            Triple("ماذا تعني السرية في الأمن؟", listOf("إتاحة الخدمة دائماً", "منع الوصول غير المصرح به", "تغيير البيانات"), 1),
            Triple("ما فائدة النسخ الاحتياطي؟", listOf("استعادة البيانات عند فقدانها", "إيقاف الإنترنت", "إخفاء الملفات"), 0),
            Triple("ما أفضل تصرف مع رابط مشبوه؟", listOf("فتحه بسرعة", "إرسال كلمة المرور", "التحقق من المصدر عبر قناة مستقلة"), 2)
        )
        var index = 0; var score = 0
        fun askNext() {
            if (index >= questions.size) {
                val attempts = prefs.getInt("quiz_attempts", 0) + 1
                val best = maxOf(prefs.getInt("quiz_best", 0), score)
                prefs.edit().putInt("quiz_attempts", attempts).putInt("quiz_best", best)
                    .putInt("quiz_last", score).apply()
                AlertDialog.Builder(this).setTitle("نتيجة الاختبار").setMessage("نتيجتك: $score من ${questions.size}\nأفضل نتيجة: $best من ${questions.size}")
                    .setPositiveButton("إعادة الاختبار") { _, _ -> startQuiz() }
                    .setNegativeButton("إغلاق") { _, _ -> showTools() }.show()
                return
            }
            val q = questions[index]
            AlertDialog.Builder(this).setTitle("السؤال ${index+1}/${questions.size}\n${q.first}")
                .setSingleChoiceItems(q.second.toTypedArray(), -1) { dialog, choice ->
                    if (choice == q.third) score++
                    index++; dialog.dismiss(); askNext()
                }.setNegativeButton("إنهاء") { _, _ -> showTools() }.show()
        }
        askNext()
    }
    private fun showGlossary() {
        val terms = listOf(
            "AI — الذكاء الاصطناعي: أنظمة تنفذ مهاماً مثل التصنيف وفهم اللغة.",
            "DNS — نظام أسماء النطاقات: يحوّل أسماء النطاقات إلى عناوين IP.",
            "IP — عنوان بروتوكول الإنترنت: عنوان يعرّف واجهة جهاز على الشبكة.",
            "LAN — شبكة محلية: تربط أجهزة ضمن مساحة محدودة.",
            "MFA — المصادقة متعددة العوامل: استخدام أكثر من عامل للتحقق من الهوية.",
            "TCP — بروتوكول نقل موثوق يهتم بترتيب البيانات وإعادة الإرسال.",
            "UDP — بروتوكول نقل خفيف لا ينشئ اتصالاً مماثلاً لـ TCP.",
            "VPN — شبكة خاصة افتراضية تنشئ قناة اتصال محمية وفق إعدادها."
        )
        page(); root.addView(txt("قاموس المصطلحات", 25f, true))
        val search = edit("ابحث عن مصطلح"); root.addView(search)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun render(q: String) {
            list.removeAllViews()
            terms.filter { it.contains(q, true) }.forEach { list.addView(txt(it, 15f)) }
        }
        render("")
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString() ?: "") }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        root.addView(list); root.addView(btn("رجوع") { showTools() })
    }

    private fun showSettings() {
        page(); root.addView(txt("إعدادات التطبيق", 26f, true))
        val name = edit("اسم التطبيق"); name.setText(prefs.getString("app_title", "قهوة وكود"))
        val contact = edit("رابط التواصل أو اسم مستخدم Telegram"); contact.setText(prefs.getString("contact", "") ?: "")
        root.addView(txt("اسم التطبيق")); root.addView(name)
        root.addView(txt("رابط أو اسم المستخدم للتواصل")); root.addView(contact)
        root.addView(txt("اللغة", 17f, true))
        val languagePicker = Spinner(this)
        val languageOptions = listOf("العربية", "English")
        languagePicker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, languageOptions)
        languagePicker.setSelection(if (language == "en") 1 else 0)
        root.addView(languagePicker)
        val theme = Switch(this).apply { text = "الوضع الداكن"; setTextColor(if (dark) Color.WHITE else Color.BLACK); isChecked = dark }
        theme.setOnCheckedChangeListener { _, checked -> dark = checked }; root.addView(theme)
        root.addView(btn("حفظ الإعدادات") {
            prefs.edit().putString("app_title", name.text.toString().ifBlank { "قهوة وكود" })
                .putString("contact", contact.text.toString().trim()).putBoolean("dark", dark)
                .putString("language", if (languagePicker.selectedItemPosition == 1) "en" else "ar").apply()
            language = if (languagePicker.selectedItemPosition == 1) "en" else "ar"
            toast("تم حفظ الإعدادات"); showDashboard()
        })
        root.addView(btn("فتح رابط التواصل") {
            val raw = contact.text.toString().trim()
            if (raw.isBlank()) toast("أدخل رابط التواصل أولاً")
            else {
                val url = if (raw.startsWith("https://") || raw.startsWith("http://")) raw else "https://t.me/${raw.removePrefix("@")}"
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { toast("تعذر فتح الرابط") }
            }
        })
        root.addView(btn("العودة") { showDashboard() })
    }
    private fun changePassword() {
        val old = edit("كلمة المرور الحالية", secret = true)
        val fresh = edit("كلمة المرور الجديدة (8 أحرف على الأقل)", secret = true)
        val confirm = edit("تأكيد كلمة المرور", secret = true)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16,8,16,8) }
        box.addView(old); box.addView(fresh); box.addView(confirm)
        AlertDialog.Builder(this).setTitle("تغيير كلمة المرور").setView(box)
            .setPositiveButton("حفظ") { _, _ ->
                val saltOld = unhex(prefs.getString("salt", "") ?: "")
                if (hash(old.text.toString(), saltOld) != prefs.getString("pass_hash", "")) toast("كلمة المرور الحالية غير صحيحة")
                else if (fresh.text.length < 8 || fresh.text.toString() != confirm.text.toString()) toast("تحقق من كلمة المرور الجديدة")
                else {
                    val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
                    prefs.edit().putString("salt", hex(salt)).putString("pass_hash", hash(fresh.text.toString(), salt)).apply()
                    toast("تم تحديث كلمة المرور")
                }
            }.setNegativeButton("إلغاء", null).show()
    }
}

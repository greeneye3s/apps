package com.example.greeneye

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import greeneye.shared.generated.resources.Res
import greeneye.shared.generated.resources.greeneye
import greeneye.shared.generated.resources.moodpulse
import greeneye.shared.generated.resources.irregularverbs
import greeneye.shared.generated.resources.drivinglicense
import org.jetbrains.compose.resources.painterResource

// Dữ liệu mẫu ứng dụng
data class AppProject(
    val id: String,
    val title: String,
    val category: String,
    val rating: Float,
    val downloads: String,
    val description: String,
    val iconEmoji: String,
    val iconResource: org.jetbrains.compose.resources.DrawableResource? = null,
    val localizedTitle: String? = null
)

enum class SiteLanguage(val tag: String, val label: String) {
    Vietnamese("vi", "Tiếng Việt"), English("en", "English"), Spanish("es", "Español"),
    Portuguese("pt-BR", "Português (Brasil)"), Japanese("ja", "日本語"), Korean("ko", "한국어"),
    Chinese("zh-CN", "简体中文"), Indonesian("id", "Bahasa Indonesia"), French("fr", "Français"), German("de", "Deutsch")
}

private fun detectSiteLanguage(): SiteLanguage {
    val tag = kotlinx.browser.window.navigator.language.lowercase()
    return when {
        tag.startsWith("en") -> SiteLanguage.English
        tag.startsWith("es") -> SiteLanguage.Spanish
        tag.startsWith("pt") -> SiteLanguage.Portuguese
        tag.startsWith("ja") -> SiteLanguage.Japanese
        tag.startsWith("ko") -> SiteLanguage.Korean
        tag.startsWith("zh") -> SiteLanguage.Chinese
        tag.startsWith("id") -> SiteLanguage.Indonesian
        tag.startsWith("fr") -> SiteLanguage.French
        tag.startsWith("de") -> SiteLanguage.German
        else -> SiteLanguage.Vietnamese
    }
}

private data class SiteStrings(
    val verified: String, val welcome: String, val intro: String, val all: String,
    val categories: List<String>, val appCategories: List<String>, val newLabel: String,
    val privacy: String, val appDescription: String, val play: String
)

private fun strings(language: SiteLanguage): SiteStrings = when (language) {
    SiteLanguage.Vietnamese -> SiteStrings("Nhà phát triển đã xác minh trên Google Play", "Chào mừng đến với không gian ứng dụng của tôi", "Khám phá các sản phẩm ứng dụng di động và trò chơi chất lượng cao được phát hành chính thức trên Google Play.", "Tất cả", listOf("Trò chơi", "Năng suất", "Thể thao", "Sức khỏe & thể chất", "Giáo dục"), listOf("Trò chơi", "Năng suất", "Thể thao", "Sức khỏe & thể chất", "Giáo dục"), "Mới", "Chính sách quyền riêng tư", "Mô tả ứng dụng", "Xem trên Google Play")
    SiteLanguage.English -> SiteStrings("Google Play Verified Developer", "Welcome to my app portfolio", "Explore quality mobile apps and games officially published on Google Play.", "All", listOf("Games", "Productivity", "Sports", "Health & Fitness", "Education"), listOf("Games", "Productivity", "Sports", "Health & Fitness", "Education"), "New", "Privacy Policy", "About this app", "View on Google Play")
    SiteLanguage.Spanish -> SiteStrings("Desarrollador verificado de Google Play", "Bienvenido a mi catálogo de aplicaciones", "Descubre aplicaciones y juegos móviles de calidad publicados oficialmente en Google Play.", "Todas", listOf("Juegos", "Productividad", "Deportes", "Salud y bienestar", "Educación"), listOf("Juegos", "Productividad", "Deportes", "Salud y bienestar", "Educación"), "Nueva", "Política de privacidad", "Acerca de la aplicación", "Ver en Google Play")
    SiteLanguage.Portuguese -> SiteStrings("Desenvolvedor verificado do Google Play", "Bem-vindo ao meu portfólio de aplicativos", "Conheça aplicativos e jogos móveis de qualidade publicados oficialmente no Google Play.", "Todos", listOf("Jogos", "Produtividade", "Esportes", "Saúde e fitness", "Educação"), listOf("Jogos", "Produtividade", "Esportes", "Saúde e fitness", "Educação"), "Novo", "Política de Privacidade", "Sobre o aplicativo", "Ver no Google Play")
    SiteLanguage.Japanese -> SiteStrings("Google Play 認定デベロッパー", "アプリポートフォリオへようこそ", "Google Playで公開されている高品質なアプリやゲームをご覧ください。", "すべて", listOf("ゲーム", "仕事効率化", "スポーツ", "健康＆フィットネス", "教育"), listOf("ゲーム", "仕事効率化", "スポーツ", "健康＆フィットネス", "教育"), "新着", "プライバシーポリシー", "アプリの説明", "Google Playで見る")
    SiteLanguage.Korean -> SiteStrings("Google Play 인증 개발자", "앱 포트폴리오에 오신 것을 환영합니다", "Google Play에 정식 출시된 고품질 모바일 앱과 게임을 살펴보세요.", "전체", listOf("게임", "생산성", "스포츠", "건강/피트니스", "교육"), listOf("게임", "생산성", "스포츠", "건강/피트니스", "교육"), "신규", "개인정보 처리방침", "앱 설명", "Google Play에서 보기")
    SiteLanguage.Chinese -> SiteStrings("Google Play 认证开发者", "欢迎浏览我的应用作品集", "探索已在 Google Play 正式发布的优质移动应用和游戏。", "全部", listOf("游戏", "效率", "体育", "健康与健身", "教育"), listOf("游戏", "效率", "体育", "健康与健身", "教育"), "新品", "隐私政策", "应用介绍", "在 Google Play 中查看")
    SiteLanguage.Indonesian -> SiteStrings("Developer Terverifikasi Google Play", "Selamat datang di portofolio aplikasi saya", "Jelajahi aplikasi dan game berkualitas yang resmi dirilis di Google Play.", "Semua", listOf("Game", "Produktivitas", "Olahraga", "Kesehatan & Kebugaran", "Pendidikan"), listOf("Game", "Produktivitas", "Olahraga", "Kesehatan & Kebugaran", "Pendidikan"), "Baru", "Kebijakan Privasi", "Tentang aplikasi", "Lihat di Google Play")
    SiteLanguage.French -> SiteStrings("Développeur vérifié Google Play", "Bienvenue dans mon portfolio d’applications", "Découvrez des applications et jeux mobiles de qualité publiés officiellement sur Google Play.", "Tout", listOf("Jeux", "Productivité", "Sports", "Santé et forme", "Éducation"), listOf("Jeux", "Productivité", "Sports", "Santé et forme", "Éducation"), "Nouveau", "Politique de confidentialité", "À propos de l’application", "Voir sur Google Play")
    SiteLanguage.German -> SiteStrings("Von Google Play bestätigter Entwickler", "Willkommen in meinem App-Portfolio", "Entdecken Sie hochwertige Apps und Spiele, die offiziell bei Google Play veröffentlicht wurden.", "Alle", listOf("Spiele", "Produktivität", "Sport", "Gesundheit & Fitness", "Bildung"), listOf("Spiele", "Produktivität", "Sport", "Gesundheit & Fitness", "Bildung"), "Neu", "Datenschutzerklärung", "App-Beschreibung", "Bei Google Play ansehen")
}

private fun moodPulseDescription(language: SiteLanguage): String = when (language) {
    SiteLanguage.Vietnamese -> "MoodPulse giúp bạn ghi nhận cảm xúc mỗi ngày, thêm ghi chú cá nhân và theo dõi hành trình cảm xúc theo thời gian. Nhật ký được lưu trên thiết bị; bạn có thể bật lời nhắc và bảo vệ ứng dụng bằng mã PIN."
    SiteLanguage.English -> "MoodPulse helps you record daily moods, add personal notes, and follow your emotional journey over time. Your journal is stored on your device; you can enable reminders and protect the app with a PIN."
    SiteLanguage.Spanish -> "MoodPulse te ayuda a registrar tu estado de ánimo diario, añadir notas personales y seguir tu evolución emocional. El diario se guarda en tu dispositivo; puedes activar recordatorios y proteger la aplicación con un PIN."
    SiteLanguage.Portuguese -> "O MoodPulse ajuda você a registrar seu humor diariamente, adicionar anotações pessoais e acompanhar sua jornada emocional. O diário fica no dispositivo; você pode ativar lembretes e proteger o app com um PIN."
    SiteLanguage.Japanese -> "MoodPulseでは、毎日の気分や個人的なメモを記録し、気分の変化を振り返ることができます。記録は端末に保存されます。リマインダーやPINによるアプリ保護も利用できます。"
    SiteLanguage.Korean -> "MoodPulse에서 매일의 감정과 개인 메모를 기록하고 시간에 따른 감정 변화를 살펴보세요. 기록은 기기에 저장되며 알림을 켜고 PIN으로 앱을 보호할 수 있습니다."
    SiteLanguage.Chinese -> "MoodPulse 可帮助您记录每日情绪、添加个人笔记并回顾情绪变化。日记保存在您的设备上；您可以启用提醒并使用 PIN 保护应用。"
    SiteLanguage.Indonesian -> "MoodPulse membantu Anda mencatat suasana hati harian, menambahkan catatan pribadi, dan melihat perjalanan emosi dari waktu ke waktu. Jurnal disimpan di perangkat; Anda dapat mengaktifkan pengingat dan melindungi aplikasi dengan PIN."
    SiteLanguage.French -> "MoodPulse vous aide à noter votre humeur chaque jour, à ajouter des notes personnelles et à suivre votre évolution émotionnelle. Votre journal reste sur l’appareil ; vous pouvez activer des rappels et protéger l’application avec un code PIN."
    SiteLanguage.German -> "Mit MoodPulse können Sie Ihre tägliche Stimmung und persönliche Notizen festhalten und Ihre emotionale Entwicklung verfolgen. Ihr Tagebuch wird auf dem Gerät gespeichert; Erinnerungen und App-Schutz per PIN sind verfügbar."
}

private fun localizedAppDescription(app: AppProject, language: SiteLanguage): String {
    if (app.id == "4") return moodPulseDescription(language)
    if (app.id == "5") return when (language) {
        SiteLanguage.Vietnamese -> "Irregular Verbs giúp bạn tra cứu và luyện tập động từ bất quy tắc. Ứng dụng hiển thị dạng nguyên thể, quá khứ đơn, quá khứ phân từ, nghĩa tiếng Việt, phiên âm IPA Anh-Mỹ và câu ví dụ kèm bản dịch. Bạn có thể nghe phát âm và luyện tập nhận biết dạng từ cùng nghĩa. Cơ sở dữ liệu từ vựng và tệp âm thanh được đóng gói sẵn trong ứng dụng."
        SiteLanguage.English -> "Look up and practice English irregular verbs. View the base form, simple past, past participle, Vietnamese meaning, American English IPA, and translated examples. Listen to pronunciation and practice recognizing verb forms and meanings. The vocabulary database and audio files are bundled with the app."
        SiteLanguage.Spanish -> "Consulta y practica verbos irregulares en inglés. Incluye forma base, pasado simple, participio, significado en vietnamita, transcripción IPA estadounidense y ejemplos traducidos. Escucha la pronunciación y practica las formas y significados. La base de vocabulario y los audios vienen incluidos en la aplicación."
        SiteLanguage.Portuguese -> "Consulte e pratique verbos irregulares em inglês. Veja a forma base, passado simples, particípio, significado em vietnamita, IPA do inglês americano e exemplos traduzidos. Ouça a pronúncia e pratique formas e significados. O banco de vocabulário e os áudios acompanham o aplicativo."
        SiteLanguage.Japanese -> "英語の不規則動詞を検索して練習できます。原形、過去形、過去分詞、ベトナム語の意味、アメリカ英語のIPA、訳付き例文を表示します。発音を聞き、活用形や意味を練習できます。語彙データベースと音声はアプリに同梱されています。"
        SiteLanguage.Korean -> "영어 불규칙 동사를 검색하고 연습할 수 있습니다. 기본형, 과거형, 과거분사, 베트남어 뜻, 미국식 영어 IPA와 번역 예문을 제공합니다. 발음을 듣고 동사 형태와 뜻을 연습하세요. 어휘 데이터베이스와 음성 파일은 앱에 포함되어 있습니다."
        SiteLanguage.Chinese -> "查询并练习英语不规则动词。查看原形、一般过去式、过去分词、越南语释义、美式英语 IPA 音标及带翻译的例句。您还可以收听发音并练习辨认动词形式和含义。词汇数据库和音频文件均随应用内置。"
        SiteLanguage.Indonesian -> "Cari dan latih kata kerja tak beraturan bahasa Inggris. Lihat bentuk dasar, simple past, past participle, arti bahasa Vietnam, IPA Inggris Amerika, dan contoh beserta terjemahan. Dengarkan pelafalan dan berlatih mengenali bentuk serta arti kata. Basis data kosakata dan audio disertakan dalam aplikasi."
        SiteLanguage.French -> "Recherchez et révisez les verbes irréguliers anglais. Consultez la base verbale, le prétérit, le participe passé, le sens en vietnamien, l’IPA américain et des exemples traduits. Écoutez la prononciation et entraînez-vous aux formes et aux sens. La base de vocabulaire et les fichiers audio sont intégrés à l’application."
        SiteLanguage.German -> "Schlagen Sie englische unregelmäßige Verben nach und üben Sie sie. Sehen Sie Grundform, Simple Past, Partizip, vietnamesische Bedeutung, amerikanische IPA-Lautschrift und übersetzte Beispiele. Hören Sie die Aussprache und üben Sie Formen und Bedeutungen. Wortschatzdatenbank und Audiodateien sind in der App enthalten."
    }
    if (app.id == "6") return when (language) {
        SiteLanguage.Vietnamese -> "Ứng dụng ôn thi bằng lái xe máy với câu hỏi lý thuyết, tài liệu, mẹo học và mô phỏng thực hành. Tiến độ và câu trả lời được xử lý trên thiết bị. Ứng dụng tích hợp Firebase Analytics và Crashlytics để thống kê hoạt động và chẩn đoán lỗi."
        SiteLanguage.English -> "Prepare for the motorcycle driving license exam with theory questions, study materials, learning tips, and practice simulations. Progress and answers are handled on your device. Firebase Analytics and Crashlytics support usage insights and diagnostics."
        SiteLanguage.Spanish -> "Prepárate para el examen de conducir motocicletas con preguntas teóricas, materiales, consejos y simulaciones prácticas. El progreso y las respuestas se procesan en tu dispositivo. Firebase Analytics y Crashlytics ayudan con estadísticas y diagnósticos."
        SiteLanguage.Portuguese -> "Prepare-se para a prova de habilitação de motocicleta com questões teóricas, materiais, dicas e simulados. O progresso e as respostas são processados no dispositivo. Firebase Analytics e Crashlytics auxiliam nas métricas e no diagnóstico."
        SiteLanguage.Japanese -> "二輪免許試験に向けて、学科問題、教材、学習のコツ、模擬練習で学べます。進捗と回答は端末で処理されます。Firebase AnalyticsとCrashlyticsを利用して利用状況の分析と不具合診断を行います。"
        SiteLanguage.Korean -> "이륜차 운전면허 시험을 이론 문제, 학습 자료, 학습 팁, 모의 연습으로 준비하세요. 학습 진행과 답변은 기기에서 처리됩니다. Firebase Analytics와 Crashlytics로 사용 통계와 오류 진단을 지원합니다."
        SiteLanguage.Chinese -> "通过理论题、学习资料、学习技巧和模拟练习准备摩托车驾照考试。学习进度和答案在设备上处理。应用集成 Firebase Analytics 和 Crashlytics，用于使用情况统计和故障诊断。"
        SiteLanguage.Indonesian -> "Persiapkan ujian SIM sepeda motor dengan soal teori, materi belajar, tips, dan simulasi latihan. Kemajuan dan jawaban diproses di perangkat. Firebase Analytics dan Crashlytics membantu statistik penggunaan dan diagnosis masalah."
        SiteLanguage.French -> "Préparez l’examen du permis moto avec des questions théoriques, des ressources, des conseils et des simulations. La progression et les réponses sont traitées sur l’appareil. Firebase Analytics et Crashlytics contribuent aux statistiques et au diagnostic."
        SiteLanguage.German -> "Bereiten Sie sich mit Theoriefragen, Lernmaterialien, Tipps und Prüfungssimulationen auf die Motorradführerscheinprüfung vor. Fortschritt und Antworten werden auf dem Gerät verarbeitet. Firebase Analytics und Crashlytics unterstützen Nutzungsstatistiken und Fehlerdiagnosen."
    }
    return when (language) {
        SiteLanguage.Vietnamese -> app.description
        SiteLanguage.English -> when (app.id) {
            "1" -> "A top-down electric car driving simulator optimized for portrait screens, with a smart booking system and online tournaments."
            "2" -> "Track business financial metrics such as EPS, ROE, and ROIC, with smart asset management tools."
            else -> "A professional martial arts training system with workouts, review questions, and competition-standard technique guides."
        }
        SiteLanguage.Spanish -> when (app.id) {
            "1" -> "Simulador de conducción de coches eléctricos en vista cenital, optimizado para pantalla vertical, con reservas inteligentes y torneos en línea."
            "2" -> "Sigue métricas financieras empresariales como EPS, ROE y ROIC con herramientas inteligentes de gestión de activos."
            else -> "Sistema profesional de entrenamiento de artes marciales con ejercicios, preguntas de repaso y técnicas para competición."
        }
        SiteLanguage.Portuguese -> when (app.id) {
            "1" -> "Simulador de direção de carro elétrico em visão superior, otimizado para telas verticais, com reservas inteligentes e torneios online."
            "2" -> "Acompanhe métricas financeiras empresariais como EPS, ROE e ROIC com ferramentas inteligentes de gestão de ativos."
            else -> "Sistema profissional de treinamento de artes marciais com exercícios, perguntas de revisão e técnicas para competição."
        }
        SiteLanguage.Japanese -> when (app.id) {
            "1" -> "縦画面に最適化された見下ろし型の電気自動車運転シミュレーター。スマートな予約システムとオンライン大会を搭載。"
            "2" -> "EPS、ROE、ROICなど企業の財務指標を追跡し、資産管理に役立てるアプリです。"
            else -> "練習メニュー、復習問題、試合向けの技術ガイドを備えた武道トレーニングアプリです。"
        }
        SiteLanguage.Korean -> when (app.id) {
            "1" -> "세로 화면에 최적화된 탑다운 전기차 운전 시뮬레이터로 스마트 예약 시스템과 온라인 대회를 제공합니다."
            "2" -> "EPS, ROE, ROIC 등 기업 재무 지표를 추적하고 자산 관리를 돕습니다."
            else -> "운동, 복습 문제, 경기 수준의 기술 안내를 제공하는 전문 무술 트레이닝 앱입니다."
        }
        SiteLanguage.Chinese -> when (app.id) {
            "1" -> "俯视角电动车驾驶模拟游戏，针对竖屏优化，包含智能预约系统和在线赛事。"
            "2" -> "跟踪 EPS、ROE、ROIC 等企业财务指标，并辅助进行资产管理。"
            else -> "专业武术训练系统，提供练习、复习题和比赛标准的技术指导。"
        }
        SiteLanguage.Indonesian -> when (app.id) {
            "1" -> "Simulator mengemudi mobil listrik tampak atas yang dioptimalkan untuk layar potret, dengan pemesanan cerdas dan turnamen online."
            "2" -> "Lacak metrik keuangan bisnis seperti EPS, ROE, dan ROIC dengan alat pengelolaan aset yang cerdas."
            else -> "Sistem latihan bela diri profesional dengan latihan, soal ulasan, dan panduan teknik standar kompetisi."
        }
        SiteLanguage.French -> when (app.id) {
            "1" -> "Simulateur de conduite de voiture électrique en vue de dessus, optimisé pour le mode portrait, avec réservation intelligente et tournois en ligne."
            "2" -> "Suivez les indicateurs financiers d’entreprise comme EPS, ROE et ROIC avec des outils intelligents de gestion d’actifs."
            else -> "Système professionnel d’entraînement aux arts martiaux avec exercices, révisions et techniques de compétition."
        }
        SiteLanguage.German -> when (app.id) {
            "1" -> "E-Auto-Fahrsimulation aus der Vogelperspektive, optimiert für Hochformat, mit intelligenter Buchung und Online-Turnieren."
            "2" -> "Verfolgen Sie Unternehmenskennzahlen wie EPS, ROE und ROIC mit intelligenten Werkzeugen zur Vermögensverwaltung."
            else -> "Professionelles Kampfkunsttraining mit Übungen, Wiederholungsfragen und wettkampfgerechten Technikhinweisen."
        }
    }
}

private fun localizedAppTitle(app: AppProject, language: SiteLanguage): String = when (app.id) {
    "5" -> "Irregular Verbs"
    "6" -> when (language) {
        SiteLanguage.Vietnamese -> "Luyện thi bằng lái xe máy"
        SiteLanguage.English -> "Motorcycle License Exam Prep"
        SiteLanguage.Spanish -> "Preparación para el permiso de moto"
        SiteLanguage.Portuguese -> "Preparação para habilitação de moto"
        SiteLanguage.Japanese -> "二輪免許 試験対策"
        SiteLanguage.Korean -> "이륜차 운전면허 시험 준비"
        SiteLanguage.Chinese -> "摩托车驾照考试练习"
        SiteLanguage.Indonesian -> "Persiapan Ujian SIM Motor"
        SiteLanguage.French -> "Préparation au permis moto"
        SiteLanguage.German -> "Motorradführerschein Prüfungstrainer"
    }
    else -> app.title
}

val sampleApps = listOf(
    AppProject(
        id = "1",
        title = "Electric Car Simulator 2D",
        category = "Trò chơi",
        rating = 4.8f,
        downloads = "10K+",
        description = "Trò chơi mô phỏng lái xe điện góc nhìn từ trên xuống, tối ưu cho màn hình dọc với hệ thống đặt vé thông minh và giải đấu trực tuyến.",
        iconEmoji = "🚗"
    ),
    AppProject(
        id = "2",
        title = "Finance Tracker & Metrics",
        category = "Năng suất",
        rating = 4.6f,
        downloads = "50K+",
        description = "Ứng dụng theo dõi chỉ số tài chính doanh nghiệp, EPS, ROE, ROIC và ghi nhớ thuật toán quản lý tài sản thông minh.",
        iconEmoji = "📊"
    ),
    AppProject(
        id = "3",
        title = "Karate Master Trainer",
        category = "Thể thao",
        rating = 4.9f,
        downloads = "5K+",
        description = "Hệ thống bài tập, câu hỏi ôn tập và hướng dẫn kỹ thuật luyện tập võ thuật chuyên nghiệp chuẩn thi đấu.",
        iconEmoji = "🥋"
    ),
    AppProject(
        id = "4",
        title = "MoodPulse",
        category = "Sức khỏe & thể chất",
        rating = 0f,
        downloads = "Mới",
        description = "MoodPulse giúp bạn ghi nhận cảm xúc mỗi ngày, thêm ghi chú cá nhân và theo dõi hành trình cảm xúc theo thời gian. Nhật ký được lưu trên thiết bị; bạn có thể bật lời nhắc và bảo vệ ứng dụng bằng mã PIN.",
        iconEmoji = "",
        iconResource = Res.drawable.moodpulse
    ),
    AppProject(
        id = "5",
        title = "Irregular Verbs",
        category = "Giáo dục",
        rating = 0f,
        downloads = "Mới",
        description = "",
        iconEmoji = "",
        iconResource = Res.drawable.irregularverbs
    ),
    AppProject(
        id = "6",
        title = "Luyện thi bằng lái xe máy",
        category = "Giáo dục",
        rating = 0f,
        downloads = "Mới",
        description = "",
        iconEmoji = "",
        iconResource = Res.drawable.drivinglicense
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GooglePlayPortfolioApp() {
    var isDarkTheme by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(detectSiteLanguage()) }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedApp by remember { mutableStateOf<AppProject?>(null) }

    val copy = strings(language)
    val categories = listOf(copy.all) + copy.categories
    val filteredApps = if (selectedCategory.isEmpty() || selectedCategory == copy.all) {
        sampleApps
    } else {
        sampleApps.filterIndexed { index, _ -> copy.appCategories.getOrNull(index) == selectedCategory }
    }

    MaterialTheme(
        colorScheme = if (isDarkTheme) darkColorScheme(
            primary = Color(0xFF01875F),
            surface = Color(0xFF121212),
            background = Color(0xFF000000)
        ) else lightColorScheme(
            primary = Color(0xFF01875F),
            surface = Color(0xFFF8F9FA),
            background = Color(0xFFFFFFFF)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.greeneye),
                                    contentDescription = "GreenEye",
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("GreenEye", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(copy.verified, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    actions = {
                        var languageMenuExpanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { languageMenuExpanded = true }) {
                                Text(language.label, fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = languageMenuExpanded,
                                onDismissRequest = { languageMenuExpanded = false }
                            ) {
                                SiteLanguage.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            language = option
                                            selectedCategory = ""
                                            languageMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { isDarkTheme = !isDarkTheme }) {
//                            Icon(
//                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
//                                contentDescription = "Toggle Theme"
//                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Banner
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(copy.welcome, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(copy.intro, fontSize = 14.sp)
                        }
                    }
                }

                // Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category) }
                            )
                        }
                    }
                }

                // App Grid / List
                items(filteredApps) { app ->
                    AppItemCard(app = app, language = language, onClick = { selectedApp = app })
                }
            }

            // Detail Dialog
            selectedApp?.let { app ->
                AppDetailDialog(app = app, language = language, onDismiss = { selectedApp = null })
            }
        }
    }
}

@Composable
fun AppItemCard(app: AppProject, language: SiteLanguage, onClick: () -> Unit) {
    val copy = strings(language)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (app.iconResource != null) {
                    Image(
                        painter = painterResource(app.iconResource),
                        contentDescription = "Biểu tượng ${app.title}",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Text(app.iconEmoji, fontSize = 28.sp)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(localizedAppTitle(app, language), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(copy.appCategories.getOrNull(app.id.toIntOrNull()?.minus(1) ?: -1) ?: app.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("${app.rating}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("📥 ${if (app.id == "4") copy.newLabel else app.downloads}", fontSize = 12.sp, color = Color.Gray)
                }
            }
//            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun AppDetailDialog(app: AppProject, language: SiteLanguage, onDismiss: () -> Unit) {
    val copy = strings(language)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (app.iconResource != null) {
                            Image(
                                painter = painterResource(app.iconResource),
                                contentDescription = "Biểu tượng ${app.title}",
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Text(app.iconEmoji, fontSize = 24.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(localizedAppTitle(app, language), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(copy.appCategories.getOrNull(app.id.toIntOrNull()?.minus(1) ?: -1) ?: app.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        if (app.id == "4" || app.id == "6") {
                            Text(
                                text = copy.privacy,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable {
                                    val policyUrl = if (app.id == "4") {
                                        "moodpulse/privacy-policy.html?lang=${language.tag}"
                                    } else {
                                        "driving-license/privacy-policy.html"
                                    }
                                    kotlinx.browser.window.open(policyUrl, "_blank")
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(copy.appDescription, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(localizedAppDescription(app, language), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { /* Mở link Google Play ở đây */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
//                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(copy.play)
                }
            }
        }
    }
}

package com.example.data.curriculum

data class LocalizedUiStrings(
    val appTitle: String,
    val chatPlaceholder: String,
    val plusMenuTitle: String,
    val takePhoto: String,
    val takePhotoDesc: String,
    val choosePhoto: String,
    val choosePhotoDesc: String,
    val uploadFile: String,
    val uploadFileDesc: String,
    val autoSolveLabel: String,
    val curriculumBannerTitle: String,
    val viewFullCurriculum: String,
    val topPrioritiesLabel: String,
    val quickSamplesTitle: String,
    val countryAndLanguageTitle: String,
    val searchCountryHint: String,
    val searchLanguageHint: String,
    val selectGradeLevel: String,
    val historyTitle: String,
    val newChat: String,
    val noHistoryYet: String,
    val thailandRestrictedTitle: String,
    val thailandRestrictedBody: String,
    val copySolution: String,
    val copiedToast: String,
    val solvingNow: String,
    val solveImmediatelyPrompt: String,
    val explainSimpler: String,
    val similarPractice: String,
    val checkCurriculumFocus: String,
    val exploreAiCurriculum: String,
    val loadingCurriculumData: String,
    val cameraPermissionNeeded: String,
    val missingApiKeyNotice: String,
    val clearAttachment: String,
    val close: String,
    val delete: String,
    val settingsTitle: String,
    val apiKeyLabel: String,
    val apiKeyHint: String,
    val getKeyShort: String,
    val saveKey: String,
    val pasteKey: String,
    val verifyKey: String,
    val clearKey: String,
    val subjectNames: Map<SubjectCategory, String>,
    val gradeNames: Map<GradeLevel, String>,
    val samplePrompts: List<Pair<SubjectCategory, String>>
)

object AppStrings {

    fun forLanguage(langCode: String): LocalizedUiStrings {
        return when (langCode.lowercase()) {
            "km" -> khmerStrings
            "fr" -> frenchStrings
            "vi" -> vietnameseStrings
            "ja" -> japaneseStrings
            "ko" -> koreanStrings
            "zh" -> chineseStrings
            "es" -> spanishStrings
            else -> englishStrings
        }
    }

    private val khmerStrings = LocalizedUiStrings(
        appTitle = "ដោះស្រាយលំហាត់",
        chatPlaceholder = "វាយលំហាត់ ឬសំណួររបស់អ្នកនៅទីនេះ...",
        plusMenuTitle = "បញ្ចូលលំហាត់ភ្លាមៗ",
        takePhoto = "ថតរូបលំហាត់",
        takePhotoDesc = "បើកកាមេរ៉ាថតសៀវភៅ ឬក្រដាសលំហាត់",
        choosePhoto = "ជ្រើសរូបភាពពីវិចិត្រសាល",
        choosePhotoDesc = "រូបភាពលំហាត់ JPG, PNG",
        uploadFile = "ផ្ទុកឯកសារឡើង (PDF / File)",
        uploadFileDesc = "ឯកសារ PDF, អត្ថបទ ឬរូបភាព",
        autoSolveLabel = "ដោះស្រាយភ្លាមៗពេលភ្ជាប់រូប/ឯកសារ",
        curriculumBannerTitle = "អាទិភាពកម្មវិធីសិក្សាតាមប្រទេស",
        viewFullCurriculum = "ពិនិត្យទិន្នន័យកម្មវិធីសិក្សា",
        topPrioritiesLabel = "មុខវិជ្ជាអាទិភាពខ្ពស់",
        quickSamplesTitle = "សាកល្បងដោះស្រាយភ្លាមៗ",
        countryAndLanguageTitle = "ប្រទេស កម្មវិធីសិក្សា និងភាសា",
        searchCountryHint = "ស្វែងរកប្រទេស (លើកលែងប្រទេសថៃ)...",
        searchLanguageHint = "ស្វែងរកភាសាសកល...",
        selectGradeLevel = "កម្រិតថ្នាក់សិក្សា",
        historyTitle = "ប្រវត្តិលំហាត់បានដោះស្រាយ",
        newChat = "លំហាត់ថ្មី",
        noHistoryYet = "មិនទាន់មានប្រវត្តិដោះស្រាយលំហាត់នៅឡើយទេ",
        thailandRestrictedTitle = "មិនអនុញ្ញាតសម្រាប់ប្រទេសថៃ",
        thailandRestrictedBody = "កម្មវិធីនេះគាំទ្រភាសា និងកម្មវិធីសិក្សាសកលទូទាំងពិភពលោក ប៉ុន្តែមិនអនុញ្ញាត និងមិនគាំទ្រប្រទេសថៃ ឬភាសាថៃឡើយ។",
        copySolution = "ចម្លងចម្លើយ",
        copiedToast = "បានចម្លងចម្លើយ",
        solvingNow = "កំពុងវិភាគ និងដោះស្រាយតាមកម្មវិធីសិក្សា...",
        solveImmediatelyPrompt = "សូមអាន និងដោះស្រាយលំហាត់ក្នុងរូបភាព ឬឯកសារនេះជាជំហានៗភ្លាមៗ ដោយផ្តល់អាទិភាពតាមកម្មវិធីសិក្សាក្នុងប្រទេសដែលបានជ្រើសរើស។",
        explainSimpler = "ពន្យល់ឱ្យកាន់តែងាយយល់",
        similarPractice = "បង្កើតលំហាត់ស្រដៀងគ្នា",
        checkCurriculumFocus = "មើលចំណុចអាទិភាពកម្មវិធីសិក្សា",
        exploreAiCurriculum = "ពិនិត្យទិន្នន័យកម្មវិធីសិក្សាបន្ថែមតាម AI",
        loadingCurriculumData = "កំពុងទាញយកទិន្នន័យកម្មវិធីសិក្សា...",
        cameraPermissionNeeded = "ត្រូវការសិទ្ធិប្រើកាមេរ៉ា ដើម្បីថតរូបលំហាត់។",
        missingApiKeyNotice = "សូមបញ្ចូល GEMINI_API_KEY ក្នុងការកំណត់ ឬកំណត់ក្នុង AI Studio Secrets panel ដើម្បីប្រើ AI ដោះស្រាយលំហាត់។",
        clearAttachment = "ដកឯកសារចេញ",
        close = "បិទ",
        delete = "លុប",
        settingsTitle = "ការកំណត់ និង Gemini API Key",
        apiKeyLabel = "បញ្ចូល Gemini API Key",
        apiKeyHint = "បិទភ្ជាប់ API Key នៅទីនេះ (AIza...)",
        getKeyShort = "Get Key",
        saveKey = "រក្សាទុក",
        pasteKey = "បិទភ្ជាប់",
        verifyKey = "ពិនិត្យ Key",
        clearKey = "សម្អាត",
        subjectNames = mapOf(
            SubjectCategory.ALL to "គ្រប់មុខវិជ្ជា",
            SubjectCategory.MATHEMATICS to "គណិតវិទ្យា",
            SubjectCategory.PHYSICS to "រូបវិទ្យា",
            SubjectCategory.CHEMISTRY to "គីមីវិទ្យា",
            SubjectCategory.BIOLOGY to "ជីវវិទ្យា",
            SubjectCategory.LITERATURE to "អក្សរសាស្ត្រ",
            SubjectCategory.HISTORY_CIVICS to "ប្រវត្តិ-ភូមិ-សីលធម៌",
            SubjectCategory.COMPUTER_SCIENCE to "ព័ត៌មានវិទ្យា",
            SubjectCategory.ECONOMICS to "សេដ្ឋកិច្ច",
            SubjectCategory.FOREIGN_LANGUAGES to "ភាសាបរទេស"
        ),
        gradeNames = mapOf(
            GradeLevel.PRIMARY to "បឋមសិក្សា",
            GradeLevel.LOWER_SECONDARY to "អនុវិទ្យាល័យ",
            GradeLevel.UPPER_SECONDARY to "វិទ្យាល័យ",
            GradeLevel.UNIVERSITY to "សាកលវិទ្យាល័យ"
        ),
        samplePrompts = listOf(
            SubjectCategory.MATHEMATICS to "ដោះស្រាយសមីការដឺក្រេទី២៖ 2x² - 5x - 3 = 0 ជាជំហានៗ",
            SubjectCategory.PHYSICS to "រថយន្តមួយបង្កើនល្បឿនពី 0 ដល់ 20 m/s ក្នុងរយៈពេល 5 វិនាទី។ គណនាសំទុះ និងចម្ងាយចរ។",
            SubjectCategory.CHEMISTRY to "ថ្លឹងសមីការគីមី៖ Fe + O₂ → Fe₂O₃ និងគណនាម៉ាស Fe₂O₃ បើប្រើ Fe 11.2g",
            SubjectCategory.LITERATURE to "ជួយរៀបគម្រោងតែងសេចក្តីអត្ថាធិប្បាយអក្សរសាស្ត្រតាមស្តង់ដារបាក់ឌុប"
        )
    )

    private val englishStrings = LocalizedUiStrings(
        appTitle = "ដោះស្រាយលំហាត់",
        chatPlaceholder = "Ask any subject question or attach a problem...",
        plusMenuTitle = "Add Problem to Solve Immediately",
        takePhoto = "Take a Photo",
        takePhotoDesc = "Capture homework or whiteboard with camera",
        choosePhoto = "Choose Photo",
        choosePhotoDesc = "Pick an image from your device gallery",
        uploadFile = "Upload File",
        uploadFileDesc = "Attach PDF, worksheet, text, or image file",
        autoSolveLabel = "Solve immediately when photo/file is added",
        curriculumBannerTitle = "Local Country Curriculum Priority",
        viewFullCurriculum = "Check Country Subject Data",
        topPrioritiesLabel = "Prioritized Subjects",
        quickSamplesTitle = "Try Solving Instantly",
        countryAndLanguageTitle = "Country, Curriculum & Global Language",
        searchCountryHint = "Search country (Thailand excluded)...",
        searchLanguageHint = "Search global languages...",
        selectGradeLevel = "Education Level",
        historyTitle = "Solved Homework History",
        newChat = "New Problem",
        noHistoryYet = "No solved problems saved yet",
        thailandRestrictedTitle = "Thailand Is Not Allowed",
        thailandRestrictedBody = "This app supports global languages and curricula worldwide, but Thailand and Thai language are strictly not allowed or supported.",
        copySolution = "Copy Solution",
        copiedToast = "Solution copied",
        solvingNow = "Checking local curriculum & solving...",
        solveImmediatelyPrompt = "Analyze and solve the problem shown in this attached photo or file step by step right away, prioritizing the selected country's local curriculum.",
        explainSimpler = "Explain simpler",
        similarPractice = "Similar practice",
        checkCurriculumFocus = "Curriculum notes",
        exploreAiCurriculum = "Analyze Local Curriculum Details with AI",
        loadingCurriculumData = "Checking country subject priorities...",
        cameraPermissionNeeded = "Camera permission is required to take a photo of your problem.",
        missingApiKeyNotice = "Add your Gemini API key in Settings or configure GEMINI_API_KEY in the AI Studio Secrets panel.",
        clearAttachment = "Remove attachment",
        close = "Close",
        delete = "Delete",
        settingsTitle = "Settings & Gemini API Key",
        apiKeyLabel = "Gemini API Key",
        apiKeyHint = "Paste your Gemini API key here (AIza...)",
        getKeyShort = "Get Key",
        saveKey = "Save",
        pasteKey = "Paste",
        verifyKey = "Verify Key",
        clearKey = "Clear",
        subjectNames = mapOf(
            SubjectCategory.ALL to "All Subjects",
            SubjectCategory.MATHEMATICS to "Mathematics",
            SubjectCategory.PHYSICS to "Physics",
            SubjectCategory.CHEMISTRY to "Chemistry",
            SubjectCategory.BIOLOGY to "Biology",
            SubjectCategory.LITERATURE to "Literature",
            SubjectCategory.HISTORY_CIVICS to "History & Civics",
            SubjectCategory.COMPUTER_SCIENCE to "Computer Science",
            SubjectCategory.ECONOMICS to "Economics",
            SubjectCategory.FOREIGN_LANGUAGES to "Languages"
        ),
        gradeNames = mapOf(
            GradeLevel.PRIMARY to "Primary",
            GradeLevel.LOWER_SECONDARY to "Middle School",
            GradeLevel.UPPER_SECONDARY to "High School",
            GradeLevel.UNIVERSITY to "University"
        ),
        samplePrompts = listOf(
            SubjectCategory.MATHEMATICS to "Solve step-by-step: ∫(3x² + 2x - 5) dx from x = 0 to x = 2",
            SubjectCategory.PHYSICS to "A 4 kg block accelerates at 3 m/s² on a frictionless surface. Find the net force and velocity after 6 s.",
            SubjectCategory.CHEMISTRY to "Balance and find limiting reactant: 2H₂ + O₂ → 2H₂O with 6g H₂ and 32g O₂",
            SubjectCategory.COMPUTER_SCIENCE to "Explain Big-O time complexity of Binary Search vs Merge Sort with examples"
        )
    )

    private val frenchStrings = englishStrings.copy(
        chatPlaceholder = "Posez une question ou joignez un exercice...",
        plusMenuTitle = "Ajouter un exercice à résoudre",
        takePhoto = "Prendre une photo",
        takePhotoDesc = "Photographier un cahier ou un tableau",
        choosePhoto = "Choisir une image",
        choosePhotoDesc = "Sélectionner depuis la galerie",
        uploadFile = "Importer un fichier",
        uploadFileDesc = "Joindre PDF, document texte ou image",
        autoSolveLabel = "Résoudre immédiatement après l'ajout",
        curriculumBannerTitle = "Priorités du programme local",
        viewFullCurriculum = "Données du programme",
        topPrioritiesLabel = "Matières prioritaires",
        quickSamplesTitle = "Essayer maintenant",
        countryAndLanguageTitle = "Pays, programme et langue",
        searchCountryHint = "Rechercher un pays (hors Thaïlande)...",
        searchLanguageHint = "Rechercher une langue...",
        selectGradeLevel = "Niveau scolaire",
        historyTitle = "Historique des exercices",
        newChat = "Nouvel exercice",
        thailandRestrictedTitle = "Thaïlande non autorisée",
        thailandRestrictedBody = "Cette application prend en charge les langues mondiales, à l'exception de la Thaïlande et du thaï qui ne sont pas autorisés.",
        solvingNow = "Analyse du programme et résolution...",
        solveImmediatelyPrompt = "Résolvez immédiatement cet exercice étape par étape selon les priorités du programme du pays sélectionné.",
        explainSimpler = "Expliquer plus simplement",
        similarPractice = "Exercice similaire"
    )

    private val vietnameseStrings = englishStrings.copy(
        chatPlaceholder = "Nhập bài tập hoặc đính kèm ảnh/tệp...",
        plusMenuTitle = "Thêm bài tập để giải ngay",
        takePhoto = "Chụp ảnh bài tập",
        choosePhoto = "Chọn ảnh từ thư viện",
        uploadFile = "Tải tệp lên (PDF / Tài liệu)",
        autoSolveLabel = "Tự động giải ngay khi đính kèm",
        curriculumBannerTitle = "Ưu tiên chương trình học quốc gia",
        viewFullCurriculum = "Xem dữ liệu môn học",
        topPrioritiesLabel = "Môn học ưu tiên",
        countryAndLanguageTitle = "Quốc gia, Chương trình & Ngôn ngữ",
        historyTitle = "Lịch sử giải bài tập",
        newChat = "Bài mới",
        thailandRestrictedTitle = "Không hỗ trợ Thái Lan",
        thailandRestrictedBody = "Ứng dụng hỗ trợ ngôn ngữ toàn cầu nhưng không cho phép và không hỗ trợ Thái Lan hoặc tiếng Thái.",
        solvingNow = "Đang kiểm tra chương trình và giải..."
    )

    private val japaneseStrings = englishStrings.copy(
        chatPlaceholder = "問題を入力するか、写真・ファイルを添付...",
        plusMenuTitle = "問題を追加してすぐ解答",
        takePhoto = "写真を撮る",
        choosePhoto = "画像を選択",
        uploadFile = "ファイルをアップロード (PDF等)",
        autoSolveLabel = "添付後すぐに自動解答",
        curriculumBannerTitle = "各国の教育課程の優先科目",
        viewFullCurriculum = "カリキュラムデータを見る",
        countryAndLanguageTitle = "国・カリキュラム・言語設定",
        historyTitle = "解答履歴",
        newChat = "新しい質問",
        thailandRestrictedTitle = "タイは利用対象外です",
        thailandRestrictedBody = "このアプリは世界中の言語に対応していますが、タイおよびタイ語は利用対象外です。",
        solvingNow = "現地カリキュラムを確認して解答中..."
    )

    private val koreanStrings = englishStrings.copy(
        chatPlaceholder = "문제를 입력하거나 사진/파일을 첨부하세요...",
        plusMenuTitle = "문제를 추가해 즉시 풀이",
        takePhoto = "사진 찍기",
        choosePhoto = "사진 선택",
        uploadFile = "파일 업로드 (PDF / 문서)",
        autoSolveLabel = "첨부 시 즉시 풀이",
        curriculumBannerTitle = "국가별 교육과정 우선순위",
        viewFullCurriculum = "교육과정 데이터 확인",
        countryAndLanguageTitle = "국가, 교육과정 및 언어",
        historyTitle = "풀이 기록",
        newChat = "새 문제",
        thailandRestrictedTitle = "태국은 지원되지 않습니다",
        thailandRestrictedBody = "이 앱은 전 세계 언어를 지원하지만 태국과 태국어는 허용되지 않습니다.",
        solvingNow = "현지 교육과정 확인 및 풀이 중..."
    )

    private val chineseStrings = englishStrings.copy(
        chatPlaceholder = "输入题目或点击加号上传照片/文件...",
        plusMenuTitle = "添加题目立即解答",
        takePhoto = "拍照搜题",
        choosePhoto = "从相册选择",
        uploadFile = "上传文件 (PDF / 文档)",
        autoSolveLabel = "上传后立即自动解答",
        curriculumBannerTitle = "当地课程学科优先级",
        viewFullCurriculum = "查看国家课程数据",
        countryAndLanguageTitle = "国家、课程与全球语言",
        historyTitle = "解题历史",
        newChat = "新题目",
        thailandRestrictedTitle = "不支持泰国地区",
        thailandRestrictedBody = "本应用支持全球多语言与课程，但不允许也不支持泰国及泰语。",
        solvingNow = "正在结合当地课程标准解答..."
    )

    private val spanishStrings = englishStrings.copy(
        chatPlaceholder = "Escribe tu ejercicio o adjunta una foto...",
        plusMenuTitle = "Añadir problema para resolver al instante",
        takePhoto = "Tomar una foto",
        choosePhoto = "Elegir imagen",
        uploadFile = "Subir archivo (PDF / Documento)",
        autoSolveLabel = "Resolver inmediatamente al adjuntar",
        curriculumBannerTitle = "Prioridades del currículo local",
        viewFullCurriculum = "Ver datos curriculares",
        countryAndLanguageTitle = "País, Currículo e Idioma",
        historyTitle = "Historial de ejercicios",
        newChat = "Nuevo ejercicio",
        thailandRestrictedTitle = "Tailandia no está permitida",
        thailandRestrictedBody = "Esta aplicación admite idiomas globales en todo el mundo, pero Tailandia y el idioma tailandés no están permitidos.",
        solvingNow = "Verificando currículo local y resolviendo..."
    )
}

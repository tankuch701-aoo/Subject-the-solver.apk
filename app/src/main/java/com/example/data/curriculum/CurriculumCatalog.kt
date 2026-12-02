package com.example.data.curriculum

object CurriculumCatalog {

    // Global supported languages (Thailand/Thai explicitly excluded per RegionPolicy)
    val globalLanguages: List<GlobalLanguage> = listOf(
        GlobalLanguage("km", "ភាសាខ្មែរ", "Khmer"),
        GlobalLanguage("en", "English", "English"),
        GlobalLanguage("fr", "Français", "French"),
        GlobalLanguage("vi", "Tiếng Việt", "Vietnamese"),
        GlobalLanguage("ja", "日本語", "Japanese"),
        GlobalLanguage("ko", "한국어", "Korean"),
        GlobalLanguage("zh", "中文", "Chinese"),
        GlobalLanguage("es", "Español", "Spanish"),
        GlobalLanguage("de", "Deutsch", "German"),
        GlobalLanguage("ms", "Bahasa Melayu", "Malay"),
        GlobalLanguage("id", "Bahasa Indonesia", "Indonesian"),
        GlobalLanguage("lo", "ພາສາລາວ", "Lao"),
        GlobalLanguage("hi", "हिन्दी", "Hindi"),
        GlobalLanguage("pt", "Português", "Portuguese"),
        GlobalLanguage("ar", "العربية", "Arabic"),
        GlobalLanguage("fil", "Filipino", "Filipino")
    )

    val countries: List<CountryCurriculum> = listOf(
        CountryCurriculum(
            countryCode = "KH",
            flagEmoji = "🇰🇭",
            nameEn = "Cambodia",
            nameNative = "កម្ពុជា",
            authorityName = "ក្រសួងអប់រំ យុវជន និងកីឡា (MoEYS)",
            examSystem = "បាក់ឌុប (ថ្នាក់ទី១២) និងឌីប្លូម (ថ្នាក់ទី៩)",
            defaultLanguageCode = "km",
            pedagogicalStyle = "ប្រើប្រាស់រូបមន្ត និមិត្តសញ្ញា និងវិធីសាស្ត្រដោះស្រាយតាមសៀវភៅសិក្សាគោលរបស់ក្រសួងអប់រំ យុវជន និងកីឡា (MoEYS) ជាភាសាខ្មែរ ប្រព័ន្ធខ្នាតអន្តរជាតិ (SI) និងលំដាប់ជំហានដាក់ពិន្ទុបាក់ឌុប។",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "គណិតវិទ្យា (ពិជគណិត)", 1, "១២៥ ពិន្ទុ • គ្មានរូបភាព • សមីការ និងវិភាគ", listOf("ចំនួនកុំផ្លិច", "លីមីត និងដេរីវេ", "អាំងតេក្រាល", "សមីការឌីផេរ៉ង់ស្យែល", "ប្រូបាប៊ីលីតេ")),
                SubjectPriority(SubjectCategory.MATHEMATICS_GEOMETRY, "គណិតវិទ្យា (ធរណីមាត្រ)", 2, "១២៥ ពិន្ទុ • គូររូបភាព និងផ្គុំប្លង់", listOf("ត្រីកោណ និងរង្វង់", "កោណិច", "វ៉ិចទ័រក្នុងលំហ", "ប្លង់ធរណីមាត្រ")),
                SubjectPriority(SubjectCategory.LITERATURE, "ភាសាខ្មែរ", 3, "១២៥ ពិន្ទុ សង្គម / ៧៥ ពិន្ទុ វិទ្យាសាស្ត្រ • មុខវិជ្ជាខ្ពស់", listOf("តែងសេចក្តី (១០០+ បន្ទាត់ / ១-៥ ទំព័រ)", "វិភាគអក្សរសិល្ប៍ខ្មែរ", "វេយ្យាករណ៍ និងកំណាព្យ")),
                SubjectPriority(SubjectCategory.PHYSICS, "រូបវិទ្យា", 4, "៧៥ ពិន្ទុ • អាទិភាពខ្ពស់ផ្នែកវិទ្យាសាស្ត្រ", listOf("ទែម៉ូឌីណាមិក", "អេឡិចត្រូម៉ាញេទិច", "ចរន្តឆ្លាស់", "រលក និងអុបទិក")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "គីមីវិទ្យា", 5, "៧៥ ពិន្ទុ • អាទិភាពខ្ពស់ផ្នែកវិទ្យាសាស្ត្រ", listOf("ស៊ីនេទិចគីមី", "អាស៊ីត-បាស និង pH", "គីមីសរីរាង្គ", "ស្តូស្យូមេទ្រី")),
                SubjectPriority(SubjectCategory.BIOLOGY, "ជីវវិទ្យា", 6, "៧៥ ពិន្ទុ • ថ្នាក់វិទ្យាសាស្ត្រ", listOf("សេនេទិច និង ADN", "សរីរវិទ្យារុក្ខជាតិ និងមនុស្ស", "អេកូឡូស៊ី")),
                SubjectPriority(SubjectCategory.HISTORY_CIVICS, "ប្រវត្តិវិទ្យា និងសីលធម៌-ពលរដ្ឋ", 7, "៧៥ ពិន្ទុ • ថ្នាក់វិទ្យាសាស្ត្រសង្គម", listOf("ប្រវត្តិសាស្ត្រខ្មែរ", "ប្រវត្តិសាស្ត្រពិភពលោក", "សីលធម៌-ពលរដ្ឋ និងភូមិវិទ្យា")),
                SubjectPriority(SubjectCategory.FOREIGN_LANGUAGES, "ភាសាបរទេស", 8, "៥០ ពិន្ទុ • អង់គ្លេស / បារាំង", listOf("ការអានយល់ន័យ", "វេយ្យាករណ៍ និងសំណេរ")),
                SubjectPriority(SubjectCategory.COMPUTER_SCIENCE, "ព័ត៌មានវិទ្យា", 9, "បច្ចេកវិទ្យា និងអាល់ហ្គោរីត", listOf("អាល់ហ្គោរីត", "មូលដ្ឋានសរសេរកម្មវិធី", "ទិន្នន័យ")),
                SubjectPriority(SubjectCategory.ECONOMICS, "សេដ្ឋកិច្ច និងផែនដីវិទ្យា", 10, "វិទ្យាសាស្ត្រសង្គម និងផែនដី", listOf("មីក្រូសេដ្ឋកិច្ច", "គណនេយ្យមូលដ្ឋាន", "ផែនដី និងបរិស្ថាន")),
                SubjectPriority(SubjectCategory.HOME_ECONOMICS, "គេហវិទ្យា", 11, "ជំនាញជីវិត • រចនា កាត់ដេរ និងអាហារូបត្ថម្ភ", listOf("គូរ និងផ្គុំប្លង់រូបភាព", "រចនា-កាត់ដេរសម្លៀកបំពាក់", "ការរៀបចំអាហារ និងគេហដ្ឋាន")),
                SubjectPriority(SubjectCategory.ENGLISH, "ភាសាអង់គ្លេស (English)", 12, "ជំនាញសកល • អាន សរសេរ វេយ្យាករណ៍ និងគូររូបពន្យល់", listOf("English Grammar & Tenses", "Reading Comprehension", "Essay & Visual Scene Drawing")),
                SubjectPriority(SubjectCategory.ART, "សិល្បៈ (គំនូរ និងច្នៃប្រឌិត)", 13, "គូររូបភាព • ក្បាច់ខ្មែរ សមាមាត្រ និងពណ៌", listOf("គូររូបភាព និងទស្សនវិស័យ", "ក្បាច់រចនាខ្មែរ", "ការលាយពណ៌ និងផ្គុំប្លង់រូប"))
            )
        ),
        CountryCurriculum(
            countryCode = "US",
            flagEmoji = "🇺🇸",
            nameEn = "United States",
            nameNative = "United States",
            authorityName = "Common Core / AP / NGSS",
            examSystem = "SAT, ACT & AP Exams",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Use US Common Core reasoning, explicit formula justification, AP rubric explanations, and US/SI unit clarity.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Mathematics (Algebra – AP Calc)", 1, "Core SAT / Common Core", listOf("Linear & Quadratic Functions", "Calculus AB/BC", "AP Statistics")),
                SubjectPriority(SubjectCategory.LITERATURE, "ELA & Rhetoric", 2, "Core SAT Reading/Writing", listOf("Rhetorical Analysis", "Argumentative Essay", "Literary Evidence")),
                SubjectPriority(SubjectCategory.PHYSICS, "AP Physics 1/2/C", 3, "NGSS Physical Science", listOf("Kinematics & Dynamics", "Energy & Momentum", "Electricity & Magnetism")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "AP Chemistry", 4, "NGSS Chemical Science", listOf("Atomic Structure", "Equilibrium", "Thermodynamics")),
                SubjectPriority(SubjectCategory.BIOLOGY, "AP Biology", 5, "NGSS Life Science", listOf("Cellular Energetics", "Genetics", "Evolution")),
                SubjectPriority(SubjectCategory.COMPUTER_SCIENCE, "AP Computer Science", 6, "High STEM Demand", listOf("Java / Python", "Algorithms", "Data Structures")),
                SubjectPriority(SubjectCategory.HISTORY_CIVICS, "US & World History / Gov", 7, "AP Humanities", listOf("DBQ Essay", "Constitutional Law", "Modern History")),
                SubjectPriority(SubjectCategory.ECONOMICS, "AP Micro / Macro", 8, "Social Sciences", listOf("Supply & Demand", "Monetary Policy", "GDP"))
            )
        ),
        CountryCurriculum(
            countryCode = "SG",
            flagEmoji = "🇸🇬",
            nameEn = "Singapore",
            nameNative = "Singapore",
            authorityName = "MOE Singapore",
            examSystem = "PSLE, GCE O-Level & A-Level (H1/H2)",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Prioritize Singapore MOE Concrete-Pictorial-Abstract (Bar Model) methods for primary math and rigorous H2/O-Level derivation steps.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Singapore Math (E/A-Math, H2)", 1, "Flagship MOE Priority", listOf("Bar Models & Heuristics", "Additional Math Calculus", "Vectors & Complex Numbers")),
                SubjectPriority(SubjectCategory.PHYSICS, "O/A-Level Physics", 2, "Core STEM", listOf("Measurements", "Kinematics", "Quantum & Nuclear Physics")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "O/A-Level Chemistry", 3, "Core STEM", listOf("Mole Concept", "Chemical Bonding", "Organic Synthesis")),
                SubjectPriority(SubjectCategory.BIOLOGY, "O/A-Level Biology", 4, "Life Sciences", listOf("Cell Structure", "Molecular Genetics", "Homeostasis")),
                SubjectPriority(SubjectCategory.LITERATURE, "English & General Paper", 5, "Compulsory Core", listOf("Critical Reading", "Argumentative GP Essay")),
                SubjectPriority(SubjectCategory.COMPUTER_SCIENCE, "Computing (O/H2)", 6, "Smart Nation STEM", listOf("Python", "Algorithm Design", "Databases"))
            )
        ),
        CountryCurriculum(
            countryCode = "FR",
            flagEmoji = "🇫🇷",
            nameEn = "France",
            nameNative = "France",
            authorityName = "Ministère de l'Éducation nationale",
            examSystem = "Brevet & Baccalauréat (Spécialités)",
            defaultLanguageCode = "fr",
            pedagogicalStyle = "Use strict French mathematical rigor (démonstration, théorème citations), structured dissertation plans (Introduction, Thèse, Antithèse, Synthèse), and SI units.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Mathématiques (Spécialité)", 1, "Coeff. 16 Bac", listOf("Suites & Fonctions", "Dérivation & Intégrales", "Probabilités", "Géométrie dans l'espace")),
                SubjectPriority(SubjectCategory.PHYSICS, "Physique-Chimie", 2, "Coeff. 16 Bac", listOf("Mécanique de Newton", "Ondes", "Thermodynamique")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Chimie (Cinétique & Acides)", 3, "Integrated Spécialité", listOf("Titrages acido-basiques", "Synthèse organique", "Équilibres")),
                SubjectPriority(SubjectCategory.LITERATURE, "Français & Philosophie", 4, "Compulsory Bac", listOf("Dissertation", "Commentaire de texte", "Philosophie")),
                SubjectPriority(SubjectCategory.BIOLOGY, "SVT (Sciences de la Vie)", 5, "Coeff. 16 Bac", listOf("Génétique", "Géologie", "Immunologie")),
                SubjectPriority(SubjectCategory.HISTORY_CIVICS, "Histoire-Géographie (HGGSP)", 6, "Core Humanities", listOf("Géopolitique", "Histoire contemporaine")),
                SubjectPriority(SubjectCategory.ECONOMICS, "SES (Sciences Économiques)", 7, "Coeff. 16 Track", listOf("Croissance", "Marchés", "Sociologie")),
                SubjectPriority(SubjectCategory.COMPUTER_SCIENCE, "NSI (Numérique)", 8, "Tech Spécialité", listOf("Python", "Structures de données", "SQL"))
            )
        ),
        CountryCurriculum(
            countryCode = "JP",
            flagEmoji = "🇯🇵",
            nameEn = "Japan",
            nameNative = "日本",
            authorityName = "MEXT (文部科学省)",
            examSystem = "Common Test (大学入学共通テスト) & High School Entrance",
            defaultLanguageCode = "ja",
            pedagogicalStyle = "Follow MEXT 学習指導要領 conventions (Math I/A, II/B, III/C), clear Japanese step notation, and exact analytical derivation.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "数学 (I・A / II・B / III・C)", 1, "Top Entrance Weight", listOf("二次関数", "微分積分", "数列・ベクトル", "確率")),
                SubjectPriority(SubjectCategory.LITERATURE, "国語 (現代文・古文・漢文)", 2, "Core Common Test", listOf("現代文読解", "古文文法", "漢文句法")),
                SubjectPriority(SubjectCategory.PHYSICS, "物理", 3, "Rika STEM Core", listOf("力学", "電磁気", "波動", "原子")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "化学", 4, "Rika STEM Core", listOf("理論化学", "無機化学", "有機化学")),
                SubjectPriority(SubjectCategory.BIOLOGY, "生物", 5, "Rika Life Science", listOf("細胞と分子", "遺伝情報", "生態系")),
                SubjectPriority(SubjectCategory.FOREIGN_LANGUAGES, "英語", 6, "Core Common Test", listOf("Reading", "Listening & Grammar")),
                SubjectPriority(SubjectCategory.HISTORY_CIVICS, "地理歴史・公民", 7, "Social Studies", listOf("日本史", "世界史", "公共")),
                SubjectPriority(SubjectCategory.COMPUTER_SCIENCE, "情報 I", 8, "Mandatory Common Test", listOf("プログラミング", "情報デザイン", "データ活用"))
            )
        ),
        CountryCurriculum(
            countryCode = "KR",
            flagEmoji = "🇰🇷",
            nameEn = "South Korea",
            nameNative = "대한민국",
            authorityName = "Ministry of Education (교육부)",
            examSystem = "CSAT / Suneung (대학수학능력시험)",
            defaultLanguageCode = "ko",
            pedagogicalStyle = "Align with Korean National Curriculum and Suneung (수능) problem-solving techniques with concise key theorems and step-by-step verification.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "수학 (수1·수2·미적분)", 1, "Highest Suneung Impact", listOf("지수와 로그", "미분과 적분", "확률과 통계", "기하")),
                SubjectPriority(SubjectCategory.LITERATURE, "국어 (문학·독서)", 2, "Core Suneung", listOf("비문학 독해", "현대문학", "고전문학")),
                SubjectPriority(SubjectCategory.FOREIGN_LANGUAGES, "영어", 3, "Core Suneung", listOf("빈칸 추론", "어법 및 구문")),
                SubjectPriority(SubjectCategory.PHYSICS, "물리학 I/II", 4, "Gwatam STEM", listOf("역학과 에너지", "전자기학", "파동")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "화학 I/II", 5, "Gwatam STEM", listOf("화학 반응식과 몰", "산염기 중화", "열역학")),
                SubjectPriority(SubjectCategory.BIOLOGY, "생명과학 I/II", 6, "Gwatam STEM", listOf("유전학", "항상성", "생태계"))
            )
        ),
        CountryCurriculum(
            countryCode = "VN",
            flagEmoji = "🇻🇳",
            nameEn = "Vietnam",
            nameNative = "Việt Nam",
            authorityName = "MOET (Bộ Giáo dục và Đào tạo)",
            examSystem = "THPT Quốc gia (National High School Exam)",
            defaultLanguageCode = "vi",
            pedagogicalStyle = "Follow Vietnam MOET 2018 General Education Curriculum standards, fast and accurate THPT Quốc gia calculation methods alongside rigorous proofs.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Toán học", 1, "Mandatory THPT Exam", listOf("Hàm số & Đạo hàm", "Nguyên hàm & Tích phân", "Hình học Oxyz", "Xác suất")),
                SubjectPriority(SubjectCategory.LITERATURE, "Ngữ văn", 2, "Mandatory THPT Exam", listOf("Nghị luận xã hội", "Nghị luận văn học", "Đọc hiểu")),
                SubjectPriority(SubjectCategory.PHYSICS, "Vật lý", 3, "KHTN Block A/A1", listOf("Dao động cơ", "Sóng cơ", "Điện xoay chiều", "Vật lý hạt nhân")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Hóa học", 4, "KHTN Block A/B", listOf("Este - Lipit", "Kim loại", "Cân bằng hóa học")),
                SubjectPriority(SubjectCategory.BIOLOGY, "Sinh học", 5, "KHTN Block B", listOf("Di truyền học", "Tiến hóa", "Sinh thái")),
                SubjectPriority(SubjectCategory.FOREIGN_LANGUAGES, "Ngoại ngữ (Tiếng Anh)", 6, "Core THPT", listOf("Ngữ pháp", "Đọc hiểu"))
            )
        ),
        CountryCurriculum(
            countryCode = "CN",
            flagEmoji = "🇨🇳",
            nameEn = "China",
            nameNative = "中国",
            authorityName = "Ministry of Education (教育部)",
            examSystem = "Gaokao (高考) & Zhongkao (中考)",
            defaultLanguageCode = "zh",
            pedagogicalStyle = "Follow Chinese National Curriculum standards with rigorous Gaokao-style problem decomposition, theorem citations, and solution verification.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "数学", 1, "150 pts Gaokao Core", listOf("函数与导数", "圆锥曲线", "数列", "立体几何", "概率统计")),
                SubjectPriority(SubjectCategory.LITERATURE, "语文", 2, "150 pts Gaokao Core", listOf("现代文阅读", "古诗文", "议论文写作")),
                SubjectPriority(SubjectCategory.FOREIGN_LANGUAGES, "外语 (英语)", 3, "150 pts Gaokao Core", listOf("阅读理解", "完形填空", "写作")),
                SubjectPriority(SubjectCategory.PHYSICS, "物理", 4, "Top STEM Priority", listOf("牛顿力学", "电磁感应", "动量守恒")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "化学", 5, "STEM Science", listOf("化学平衡", "电化学", "有机合成")),
                SubjectPriority(SubjectCategory.BIOLOGY, "生物", 6, "Life Science", listOf("细胞代谢", "遗传规律", "稳态与调节"))
            )
        ),
        CountryCurriculum(
            countryCode = "GB",
            flagEmoji = "🇬🇧",
            nameEn = "United Kingdom",
            nameNative = "United Kingdom",
            authorityName = "Department for Education / Ofqual",
            examSystem = "GCSE & GCE A-Levels",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Follow UK GCSE / A-Level mark scheme clarity: state formula, show substitution, include exact working and appropriate significant figures.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "GCSE / A-Level Maths", 1, "Core Mandatory", listOf("Pure Maths", "Mechanics", "Statistics")),
                SubjectPriority(SubjectCategory.LITERATURE, "English Literature & Language", 2, "Core GCSE", listOf("PEEL Paragraphs", "Textual Analysis")),
                SubjectPriority(SubjectCategory.PHYSICS, "Physics", 3, "Triple Science / A-Level", listOf("Mechanics", "Waves", "Fields & Nuclear")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Chemistry", 4, "Triple Science / A-Level", listOf("Energetics", "Kinetics", "Organic Mechanisms")),
                SubjectPriority(SubjectCategory.BIOLOGY, "Biology", 5, "Triple Science / A-Level", listOf("Cell Biology", "Genetics", "Ecology"))
            )
        ),
        CountryCurriculum(
            countryCode = "MY",
            flagEmoji = "🇲🇾",
            nameEn = "Malaysia",
            nameNative = "Malaysia",
            authorityName = "KPM (Kementerian Pendidikan Malaysia)",
            examSystem = "SPM (KSSM) & STPM",
            defaultLanguageCode = "ms",
            pedagogicalStyle = "Align with Malaysia KSSM / SPM marking schemes (KBAT higher-order thinking steps and clear formula workings).",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Matematik & Matematik Tambahan", 1, "Core SPM + STEM", listOf("Fungsi Kuadratik", "Kalkulus", "Vektor", "Statistik")),
                SubjectPriority(SubjectCategory.LITERATURE, "Bahasa Melayu", 2, "Mandatory SPM Pass", listOf("Karangan", "Rumusan", "Tatabahasa")),
                SubjectPriority(SubjectCategory.PHYSICS, "Fizik", 3, "Pure Science", listOf("Daya dan Gerakan", "Elektromagnet", "Elektronik")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Kimia", 4, "Pure Science", listOf("Stoikiometri", "Termokimia", "Sebatian Karbon"))
            )
        ),
        CountryCurriculum(
            countryCode = "ID",
            flagEmoji = "🇮🇩",
            nameEn = "Indonesia",
            nameNative = "Indonesia",
            authorityName = "Kemendikbudristek (Kurikulum Merdeka)",
            examSystem = "SNBT / UTBK & Asesmen Nasional",
            defaultLanguageCode = "id",
            pedagogicalStyle = "Follow Kurikulum Merdeka conceptual reasoning and SNBT penalaran (analytical reasoning) style.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Matematika & Penalaran", 1, "Core UTBK", listOf("Aljabar & Fungsi", "Kalkulus Dasar", "Peluang")),
                SubjectPriority(SubjectCategory.PHYSICS, "Fisika", 2, "IPA Peminatan", listOf("Mekanika", "Listrik Magnet", "Termodinamika")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Kimia", 3, "IPA Peminatan", listOf("Stoikiometri", "Larutan Asam-Basa", "Kimia Organik")),
                SubjectPriority(SubjectCategory.LITERATURE, "Bahasa Indonesia", 4, "Literasi SNBT", listOf("Pemahaman Bacaan", "Penulisan Efektif"))
            )
        ),
        CountryCurriculum(
            countryCode = "PH",
            flagEmoji = "🇵🇭",
            nameEn = "Philippines",
            nameNative = "Pilipinas",
            authorityName = "DepEd (K-12 MELCs)",
            examSystem = "K-12 Senior High STEM/ABM/HUMSS",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Follow Philippine DepEd K-12 Most Essential Learning Competencies (MELCs) with clear step-by-step derivations.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "General Math & Pre/Basic Calculus", 1, "Core K-12 STEM", listOf("Functions", "Conic Sections", "Limits & Derivatives")),
                SubjectPriority(SubjectCategory.PHYSICS, "General Physics 1 & 2", 2, "STEM Specialized", listOf("Kinematics", "Rotational Motion", "Electromagnetism")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "General Chemistry 1 & 2", 3, "STEM Specialized", listOf("Stoichiometry", "Thermochemistry", "Equilibrium")),
                SubjectPriority(SubjectCategory.LITERATURE, "English & Filipino", 4, "Core Academic", listOf("Academic Writing", "Reading & Analysis"))
            )
        ),
        CountryCurriculum(
            countryCode = "LA",
            flagEmoji = "🇱🇦",
            nameEn = "Laos",
            nameNative = "ລາວ",
            authorityName = "MoES (ກະຊວງສຶກສາທິການ ແລະ ກິລາ)",
            examSystem = "National Grade 9 & Grade 12 Exams",
            defaultLanguageCode = "lo",
            pedagogicalStyle = "Align with Lao MoES National Curriculum textbooks, SI units, and clear step-by-step national exam explanations.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "ຄະນິດສາດ", 1, "Core National Exam", listOf("ພຶດຊະຄະນິດ", "ເລຂາຄະນິດ", "ຄິດໄລ່ສັງຄະນິດ")),
                SubjectPriority(SubjectCategory.PHYSICS, "ຟີຊິກສາດ", 2, "Core Science", listOf("ກົນລະສາດ", "ໄຟຟ້າ", "ແສງສະຫວ່າງ")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "ເຄມີສາດ", 3, "Core Science", listOf("ເຄມີອະນົງຄະທາດ", "ເຄມີອົງຄະທາດ")),
                SubjectPriority(SubjectCategory.LITERATURE, "ພາສາລາວ ແລະ ວັນນະຄະດີ", 4, "Core Compulsory", listOf("ໄວຍາກອນ", "ບົດແຕ່ງ"))
            )
        ),
        CountryCurriculum(
            countryCode = "IN",
            flagEmoji = "🇮🇳",
            nameEn = "India",
            nameNative = "भारत (India)",
            authorityName = "NCERT / CBSE / ICSE",
            examSystem = "CBSE Boards, JEE & NEET",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Use NCERT textbook definitions, CBSE Board stepwise marking layout, and conceptual clarity for JEE/NEET.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "NCERT Mathematics", 1, "Board & JEE Core", listOf("Calculus", "Vectors & 3D", "Matrices", "Probability")),
                SubjectPriority(SubjectCategory.PHYSICS, "NCERT Physics", 2, "JEE & NEET Core", listOf("Electrostatics", "Optics", "Mechanics", "Modern Physics")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "NCERT Chemistry", 3, "JEE & NEET Core", listOf("Physical", "Organic Mechanisms", "Coordination Compounds")),
                SubjectPriority(SubjectCategory.BIOLOGY, "NCERT Biology", 4, "NEET Flagship", listOf("Genetics", "Human Physiology", "Biotechnology"))
            )
        ),
        CountryCurriculum(
            countryCode = "DE",
            flagEmoji = "🇩🇪",
            nameEn = "Germany",
            nameNative = "Deutschland",
            authorityName = "Kultusministerkonferenz (KMK)",
            examSystem = "Abitur & Mittlerer Schulabschluss",
            defaultLanguageCode = "de",
            pedagogicalStyle = "Follow German Abitur precision (Rechenweg, Antwortsatz, Analysis/Stochastik/Lineare Algebra structure).",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Mathematik", 1, "Core Abitur", listOf("Analysis", "Analytische Geometrie", "Stochastik")),
                SubjectPriority(SubjectCategory.PHYSICS, "Physik", 2, "MINT Core", listOf("Mechanik", "Elektrodynamik", "Quantenphysik")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Chemie", 3, "MINT Core", listOf("Säure-Base", "Elektrochemie", "Organik")),
                SubjectPriority(SubjectCategory.LITERATURE, "Deutsch", 4, "Core Abitur", listOf("Textanalyse", "Erörterung"))
            )
        ),
        CountryCurriculum(
            countryCode = "ES",
            flagEmoji = "🇪🇸",
            nameEn = "Spain",
            nameNative = "España",
            authorityName = "Ministerio de Educación (LOMLOE)",
            examSystem = "Selectividad / EBAU (PAU)",
            defaultLanguageCode = "es",
            pedagogicalStyle = "Follow Spanish Bachillerato and EBAU/PAU grading criteria with clear formulas and justification.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Matemáticas II", 1, "Core EBAU", listOf("Álgebra Lineal", "Análisis y Derivadas", "Integrales")),
                SubjectPriority(SubjectCategory.PHYSICS, "Física", 2, "Ciencias", listOf("Gravitación", "Electromagnetismo", "Óptica")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Química", 3, "Ciencias", listOf("Equilibrio Químico", "Ácido-Base", "Redox")),
                SubjectPriority(SubjectCategory.LITERATURE, "Lengua Castellana y Literatura", 4, "Core EBAU", listOf("Comentario de Texto", "Sintaxis"))
            )
        ),
        CountryCurriculum(
            countryCode = "BR",
            flagEmoji = "🇧🇷",
            nameEn = "Brazil",
            nameNative = "Brasil",
            authorityName = "MEC / BNCC",
            examSystem = "ENEM & Vestibulares",
            defaultLanguageCode = "pt",
            pedagogicalStyle = "Follow BNCC and ENEM interdisciplinary contextualization with clear mathematical and scientific steps.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Matemática e suas Tecnologias", 1, "Core ENEM", listOf("Funções", "Geometria", "Probabilidade e Estatística")),
                SubjectPriority(SubjectCategory.LITERATURE, "Linguagens e Redação", 2, "1000-pt Redação", listOf("Redação Dissertativa-Argumentativa", "Interpretação")),
                SubjectPriority(SubjectCategory.PHYSICS, "Física", 3, "Ciências da Natureza", listOf("Mecânica", "Eletrodinâmica", "Termologia")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Química", 4, "Ciências da Natureza", listOf("Estequiometria", "Físico-Química", "Orgânica"))
            )
        ),
        CountryCurriculum(
            countryCode = "AU",
            flagEmoji = "🇦🇺",
            nameEn = "Australia",
            nameNative = "Australia",
            authorityName = "ACARA (Australian Curriculum)",
            examSystem = "HSC / VCE / QCE (ATAR)",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Align with Australian Curriculum (ACARA) and ATAR Year 11-12 Mathematical Methods / Specialist / Science standards.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Maths Methods & Specialist", 1, "High ATAR Scaling", listOf("Calculus", "Probability Distributions", "Vectors")),
                SubjectPriority(SubjectCategory.LITERATURE, "English", 2, "Compulsory ATAR", listOf("Textual Analysis", "Persuasive Essay")),
                SubjectPriority(SubjectCategory.PHYSICS, "Physics", 3, "STEM ATAR", listOf("Motion", "Electromagnetism", "Special Relativity")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Chemistry", 4, "STEM ATAR", listOf("Equilibrium", "Acids & Bases", "Organic Analysis"))
            )
        ),
        CountryCurriculum(
            countryCode = "CA",
            flagEmoji = "🇨🇦",
            nameEn = "Canada",
            nameNative = "Canada",
            authorityName = "Provincial Ministries (OSSD / BC / Quebec)",
            examSystem = "Provincial Diplomas & Secondary Graduation",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Follow Canadian provincial secondary standards (Advance Functions, Calculus & Vectors, Science) with clear SI units.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "Advanced Functions & Calculus", 1, "University Prep Core", listOf("Polynomial & Trig Functions", "Derivatives", "Vectors")),
                SubjectPriority(SubjectCategory.PHYSICS, "Physics (SPH4U)", 2, "STEM Core", listOf("Dynamics", "Energy & Momentum", "Fields")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "Chemistry (SCH4U)", 3, "STEM Core", listOf("Structure & Properties", "Equilibrium", "Electrochemistry")),
                SubjectPriority(SubjectCategory.LITERATURE, "English / Français", 4, "Compulsory Core", listOf("Literary Essays", "Critical Analysis"))
            )
        ),
        CountryCurriculum(
            countryCode = "IB",
            flagEmoji = "🌍",
            nameEn = "International (IB)",
            nameNative = "Global IB Standard",
            authorityName = "International Baccalaureate (IB)",
            examSystem = "IB PYP / MYP / Diploma Programme (HL & SL)",
            defaultLanguageCode = "en",
            pedagogicalStyle = "Follow IB Diploma Programme (AA/AI Math, HL/SL Sciences, TOK) markscheme precision and international SI standards.",
            prioritizedSubjects = listOf(
                SubjectPriority(SubjectCategory.MATHEMATICS_ALGEBRA, "IB Math AA / AI", 1, "Group 5 Core", listOf("Calculus", "Proof by Induction", "Statistics & Probability")),
                SubjectPriority(SubjectCategory.PHYSICS, "IB Physics HL/SL", 2, "Group 4 Sciences", listOf("Mechanics", "Waves", "Fields", "Quantum")),
                SubjectPriority(SubjectCategory.CHEMISTRY, "IB Chemistry HL/SL", 3, "Group 4 Sciences", listOf("Stoichiometry", "Energetics", "Organic Chemistry")),
                SubjectPriority(SubjectCategory.ECONOMICS, "IB Economics HL/SL", 4, "Group 3 Humanities", listOf("Microeconomics", "Macroeconomics", "Global Economy"))
            )
        )
    )

    fun findCountryByCode(code: String): CountryCurriculum? =
        countries.firstOrNull { it.countryCode.equals(code, ignoreCase = true) }

    fun findLanguageByCode(code: String): GlobalLanguage? =
        globalLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) }

    fun filterCountries(query: String): List<CountryCurriculum> {
        if (query.isBlank()) return countries
        if (RegionPolicy.isDisallowedQueryOrCode(query)) return emptyList()
        val q = query.trim().lowercase()
        return countries.filter {
            it.nameEn.lowercase().contains(q) ||
                it.nameNative.lowercase().contains(q) ||
                it.countryCode.lowercase().contains(q) ||
                it.authorityName.lowercase().contains(q)
        }
    }

    fun filterLanguages(query: String): List<GlobalLanguage> {
        if (query.isBlank()) return globalLanguages
        if (RegionPolicy.isDisallowedQueryOrCode(query)) return emptyList()
        val q = query.trim().lowercase()
        return globalLanguages.filter {
            it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    fun sortedSubjectsForCountry(country: CountryCurriculum): List<SubjectCategory> {
        val ranked = country.prioritizedSubjects.sortedBy { it.priorityRank }.map { it.subject }.toMutableList()
        if (SubjectCategory.MATHEMATICS_GEOMETRY !in ranked) {
            val algIdx = ranked.indexOf(SubjectCategory.MATHEMATICS_ALGEBRA)
            if (algIdx >= 0) {
                ranked.add(algIdx + 1, SubjectCategory.MATHEMATICS_GEOMETRY)
            } else {
                ranked.add(0, SubjectCategory.MATHEMATICS_GEOMETRY)
            }
        }
        val remaining = SubjectCategory.entries.filter { it != SubjectCategory.ALL && it !in ranked }
        return listOf(SubjectCategory.ALL) + ranked + remaining
    }
}

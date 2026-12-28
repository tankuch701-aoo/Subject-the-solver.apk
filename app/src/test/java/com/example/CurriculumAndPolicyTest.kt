package com.example

import com.example.data.ai.AiThoughtParser
import com.example.data.ai.ArtDifficulty
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiModelCatalog
import com.example.data.ai.GoogleArtImageSearcher
import com.example.data.ai.JarvisVoiceSpeaker
import com.example.data.ai.WebSearchImageData
import com.example.data.ai.WebSearchImageParser
import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.EssayRequestAnalyzer
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.KhmerEssayLength
import com.example.data.curriculum.KhmerOutputSanitizer
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SlashCommandHelper
import com.example.data.curriculum.SubjectCategory
import com.example.data.curriculum.VisualBlueprintParser
import com.example.data.document.IllustrationStyle
import com.example.data.document.KhmerTextbookPrompts
import com.example.data.document.TextbookFontFamily
import com.example.data.local.ApiKeyProfileMode
import com.example.data.local.GoogleAuthHelper
import com.example.data.local.McpConnectorEntity
import com.example.data.local.McpConnectorManager
import com.example.data.local.OAuthTokenManager
import com.example.data.local.PasswordHasher
import com.example.data.update.AppUpdateManager
import com.example.ui.theme.AppUiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CurriculumAndPolicyTest {

    @Test
    fun thailandAndThaiAreStrictlyDisallowed() {
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("Thailand"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("thai"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("th"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("ប្រទេសថៃ"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("ประเทศไทย"))

        assertFalse(RegionPolicy.isDisallowedQueryOrCode("Cambodia"))
        assertFalse(RegionPolicy.isDisallowedQueryOrCode("km"))
        assertFalse(RegionPolicy.isDisallowedQueryOrCode("Japan"))
    }

    @Test
    fun catalogExcludesThailandAndSupportsGlobalCountries() {
        assertNull(CurriculumCatalog.findCountryByCode("TH"))
        assertNull(CurriculumCatalog.findLanguageByCode("th"))
        assertTrue(CurriculumCatalog.filterCountries("Thailand").isEmpty())
        assertTrue(CurriculumCatalog.filterLanguages("Thai").isEmpty())
        assertTrue(CurriculumCatalog.countries.size >= 15)
        assertTrue(CurriculumCatalog.globalLanguages.size >= 15)
    }

    @Test
    fun restrictedDeviceLocaleFallsBackSafely() {
        val thLocale = Locale.Builder().setLanguage("th").setRegion("TH").build()
        assertTrue(RegionPolicy.isDeviceLocaleRestricted(thLocale))
        assertEquals("KH", RegionPolicy.resolveSafeDefaultCountryCode(thLocale))
        assertEquals("km", RegionPolicy.resolveSafeDefaultLanguageCode(thLocale))

        val enUsLocale = Locale.Builder().setLanguage("en").setRegion("US").build()
        assertFalse(RegionPolicy.isDeviceLocaleRestricted(enUsLocale))
        assertEquals("KH", RegionPolicy.resolveSafeDefaultCountryCode(enUsLocale))
        assertEquals("km", RegionPolicy.resolveSafeDefaultLanguageCode(enUsLocale))
    }

    @Test
    fun cambodiaCurriculumIncludesKhmerRenameAndHomeEconomics() {
        val kh = CurriculumCatalog.findCountryByCode("KH")!!
        val sorted = CurriculumCatalog.sortedSubjectsForCountry(kh)
        assertEquals(SubjectCategory.ALL, sorted[0])
        assertEquals(SubjectCategory.MATHEMATICS_ALGEBRA, sorted[1])
        assertEquals(SubjectCategory.MATHEMATICS_GEOMETRY, sorted[2])
        assertEquals(SubjectCategory.LITERATURE, sorted[3])
        assertEquals(SubjectCategory.PHYSICS, sorted[4])
        assertTrue(sorted.contains(SubjectCategory.HOME_ECONOMICS))
        assertTrue(sorted.contains(SubjectCategory.ENGLISH))
        assertTrue(sorted.contains(SubjectCategory.ART))
        assertEquals(SubjectCategory.MATHEMATICS_ALGEBRA, SubjectCategory.fromId("math"))

        val khLit = kh.prioritizedSubjects.first { it.subject == SubjectCategory.LITERATURE }
        assertEquals("ភាសាខ្មែរ", khLit.localSubjectTitle)

        val khHomeEcon = kh.prioritizedSubjects.first { it.subject == SubjectCategory.HOME_ECONOMICS }
        assertEquals("គេហវិទ្យា", khHomeEcon.localSubjectTitle)

        val khArt = kh.prioritizedSubjects.first { it.subject == SubjectCategory.ART }
        assertTrue(khArt.localSubjectTitle.contains("សិល្បៈ"))
    }

    @Test
    fun appStringsProvideLocalizedTitlesAndNewSubjects() {
        val kmStrings = AppStrings.forLanguage("km")
        val enStrings = AppStrings.forLanguage("en")
        assertEquals("KhmerGPT", kmStrings.appTitle)
        assertEquals("KhmerGPT", enStrings.appTitle)
        assertEquals("ភាសាខ្មែរ", kmStrings.subjectNames[SubjectCategory.LITERATURE])
        assertEquals("គេហវិទ្យា", kmStrings.subjectNames[SubjectCategory.HOME_ECONOMICS])
        assertEquals("Home Economics", enStrings.subjectNames[SubjectCategory.HOME_ECONOMICS])
        assertEquals("សិល្បៈ (គូររូប)", kmStrings.subjectNames[SubjectCategory.ART])
        assertEquals("Art & Drawing (សិល្បៈ)", enStrings.subjectNames[SubjectCategory.ART])
        assertEquals("ភាសាអង់គ្លេស (English)", kmStrings.subjectNames[SubjectCategory.ENGLISH])
        assertEquals("English", enStrings.subjectNames[SubjectCategory.ENGLISH])
        assertTrue(kmStrings.drawingModeOnLabel.isNotBlank())
        assertTrue(enStrings.uiThemeSectionTitle.isNotBlank())
        assertTrue(AppStrings.forLanguage("fr").takePhoto.contains("photo", ignoreCase = true))
    }

    @Test
    fun uiThemesProvideFivePalettesWithOceanBlueAsMainDefault() {
        assertEquals(5, AppUiTheme.entries.size)
        assertEquals(5, AppUiTheme.entries.map { it.id }.toSet().size)
        assertEquals(AppUiTheme.OCEAN_BLUE, AppUiTheme.default)
        assertEquals(AppUiTheme.OCEAN_BLUE, AppUiTheme.fromId(null))
        assertEquals(AppUiTheme.OCEAN_BLUE, AppUiTheme.fromId("unknown"))
        assertEquals(AppUiTheme.EMERALD_JADE, AppUiTheme.fromId("emerald_jade"))
    }

    @Test
    fun modelCatalogProvidesFiveWorkingModelsAndMapsLegacyIds() {
        assertEquals(5, GeminiModelCatalog.models.size)
        assertEquals(5, GeminiModelCatalog.models.map { it.id }.toSet().size)
        assertEquals(
            setOf(
                "gemini-3.8-flash",
                "gemini-3.6-flash",
                "gemini-3.5-flash-lite",
                "gemini-4-hydrogen",
                "gemini-4-carbon"
            ),
            GeminiModelCatalog.models.map { it.id }.toSet()
        )
        assertEquals(5, GeminiModelCatalog.models.map { it.apiModelId }.toSet().size)
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.defaultModel.id)
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.defaultModel.apiModelId)
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.findById("gemini-3.8-flash").apiModelId)
        assertEquals("gemini-3.6-flash", GeminiModelCatalog.findById("gemini-3.6-flash").apiModelId)
        assertEquals("gemini-4-hydrogen", GeminiModelCatalog.findById("gemini-4-hydrogen").apiModelId)
        assertEquals("gemini-4-carbon", GeminiModelCatalog.findById("gemini-4-carbon").apiModelId)
        // Legacy migrations
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.findById("gemini-2.0-flash").apiModelId)
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.findById("quality_kbach_royal_38").apiModelId)
        assertEquals("gemini-3.6-flash", GeminiModelCatalog.findById("gemini-3.5-flash").apiModelId)
        // Live discovered models must stay selected and not reset to default
        assertEquals("gemini-flash-latest", GeminiModelCatalog.findById("gemini-flash-latest").apiModelId)
        assertEquals("gemini-4-neon", GeminiModelCatalog.findById("gemini-4-neon").apiModelId)
        assertEquals("gemini-2.5-pro", GeminiModelCatalog.findById("gemini-2.5-pro").apiModelId)
        assertTrue(GeminiModelCatalog.isRetiredModelId("gemini-2.0-flash"))
        assertFalse(GeminiModelCatalog.isRetiredModelId("gemini-3.8-flash"))
    }

    @Test
    fun passwordHasherProducesSaltedPbkdf2HashesAndRejectsWrongPassword() {
        val hash1 = PasswordHasher.hashPassword("KhmerStudy#2026")
        val hash2 = PasswordHasher.hashPassword("KhmerStudy#2026")
        assertTrue(hash1.startsWith("pbkdf2_sha256$120000$"))
        assertFalse(hash1 == hash2) // Unique per-user salt
        assertTrue(PasswordHasher.verifyPassword("KhmerStudy#2026", hash1))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", hash1))
    }

    @Test
    fun essayLengthsSupportAutoAndHundredLinesToFivePages() {
        assertEquals(KhmerEssayLength.AUTO, KhmerEssayLength.fromId(null))
        assertEquals(KhmerEssayLength.AUTO, KhmerEssayLength.fromId("auto"))
        assertEquals(KhmerEssayLength.LINES_100, KhmerEssayLength.fromId("lines_100"))
        assertEquals(KhmerEssayLength.PAGES_5, KhmerEssayLength.fromId("pages_5"))
        assertTrue(KhmerEssayLength.LINES_100.labelKm.contains("១០០"))
        assertTrue(KhmerEssayLength.PAGES_5.labelKm.contains("៥ ទំព័រ"))

        val profileKh = EssayRequestAnalyzer.analyze(
            "សូមសរសេរតែងសេចក្ដី ១០០ បន្ទាត់ អំពីតួនាទីយុវជន",
            SubjectCategory.LITERATURE
        )
        assertTrue(profileKh.isEssayRequest)
        assertTrue(profileKh.isPureEssayOnly)
        assertEquals(100, profileKh.requestedLines)
        assertNull(profileKh.requestedPages)

        val profilePages = EssayRequestAnalyzer.analyze(
            "Write an essay 3 pages about Cambodian heritage",
            SubjectCategory.ALL
        )
        assertTrue(profilePages.isEssayRequest)
        assertTrue(profilePages.isPureEssayOnly)
        assertNull(profilePages.requestedLines)
        assertEquals(3, profilePages.requestedPages)
    }

    @Test
    fun sanitizeApiKeyExtractsCleanGoogleKeyFromQuotesAndEnvAssignments() {
        val sampleKey = "AIzaSyD9876543210abcdefghijklmnopQRSTU"
        assertEquals(sampleKey, GeminiApiClient.sanitizeApiKey(sampleKey))
        assertEquals(sampleKey, GeminiApiClient.sanitizeApiKey("  \"$sampleKey\" \n"))
        assertEquals(sampleKey, GeminiApiClient.sanitizeApiKey("GEMINI_API_KEY=$sampleKey"))
        assertEquals(sampleKey, GeminiApiClient.sanitizeApiKey("GEMINI_API_KEY='$sampleKey'\u200B"))
        assertEquals("", GeminiApiClient.sanitizeApiKey("MY_GEMINI_API_KEY"))
        assertEquals("", GeminiApiClient.sanitizeApiKey("   "))
    }

    @Test
    fun visualBlueprintParsesGeometryAndFusionWithoutDisallowedSigns() {
        val raw = """
            [VISUAL_BLUEPRINT]
            TITLE: ត្រីកោណកែង ABC
            MODE: geometry
            LINE: A(20,80) -> B(20,25) | AB=6cm | maroon
            LINE: B(20,25) -> C(80,80) | BC=10cm | gold
            CIRCLE: (50,55) r=18 | O | teal
            POINT: A(20,80) | A
            FUSION: ផ្គុំជ្រុង AB និង AC ត្រង់កែង A រួចភ្ជាប់អ៊ីប៉ូតេនុស BC
            [/VISUAL_BLUEPRINT]
            ១. ដំណោះស្រាយ៖ BC = 10cm
        """.trimIndent()

        val sanitized = KhmerOutputSanitizer.sanitizeIfKhmer(raw, "KH", "km")
        assertFalse(KhmerOutputSanitizer.containsDisallowedSigns(sanitized))

        val parsed = VisualBlueprintParser.parse(sanitized)
        assertNotNull(parsed.blueprint)
        val bp = parsed.blueprint!!
        assertEquals("ត្រីកោណកែង ABC", bp.title)
        assertEquals(2, bp.lines.size)
        assertEquals(1, bp.circles.size)
        assertEquals(1, bp.points.size)
        assertEquals(1, bp.fusionSteps.size)
        assertEquals("១. ដំណោះស្រាយ៖ BC = 10cm", parsed.textWithoutBlueprint)
    }

    @Test
    fun mcpConnectorManagerValidatesCustomUrlsIconsBrowserPresetsAndPromptFormatting() {
        assertTrue(McpConnectorManager.validateMcpUrl("https://mcp.example.com/sse").isSuccess)
        assertTrue(McpConnectorManager.validateMcpUrl("mcp.example.com/rpc").isSuccess)
        assertTrue(McpConnectorManager.validateMcpUrl("http://insecure.example.com").isFailure)
        assertTrue(McpConnectorManager.validateMcpUrl("https://127.0.0.1/secret").isFailure)
        assertTrue(McpConnectorManager.validateMcpUrl("https://192.168.1.10/mcp").isFailure)
        assertTrue(McpConnectorManager.validateMcpUrl("https://localhost/mcp").isFailure)
        assertTrue(McpConnectorManager.validateMcpUrl("https://thailand-mcp.org/api").isFailure)

        assertTrue(McpConnectorManager.validateConnectorName("School MCP").isSuccess)
        assertTrue(McpConnectorManager.validateConnectorName("   ").isFailure)
        assertTrue(McpConnectorManager.validateConnectorName("Thailand MCP").isFailure)

        assertTrue(McpConnectorManager.browserPlatformPresets.any { it.id == "claude" && it.url == "https://claude.ai" })
        assertTrue(McpConnectorManager.browserPlatformPresets.any { it.id == "chatgpt" && it.url == "https://chatgpt.com" })
        assertTrue(McpConnectorManager.customIconOptions.size >= 8)

        val formatted = McpConnectorManager.formatEnabledConnectorsForPrompt(
            listOf(
                McpConnectorEntity(1, "Claude", "browser", "https://claude.ai", "claude", "", isEnabled = true),
                McpConnectorEntity(2, "Disabled MCP", "custom", "https://mcp.example.com", "hub", "", isEnabled = false)
            )
        )
        assertTrue(formatted.contains("Claude"))
        assertFalse(formatted.contains("Disabled MCP"))
    }

    @Test
    fun khmerSanitizerRemovesDisallowedSigns() {
        val raw = """
            ### **រូបមន្តគណិតវិទ្យា**
            * ចម្លើយ៖ \frac{a}{b} និង 2 * 3 = 6 {តម្លៃ}
        """.trimIndent()
        val cleaned = KhmerOutputSanitizer.sanitizeIfKhmer(raw, "KH", "km")
        assertFalse(KhmerOutputSanitizer.containsDisallowedSigns(cleaned))
        assertFalse(cleaned.contains('*'))
        assertFalse(cleaned.contains('#'))
        assertFalse(cleaned.contains('{'))
        assertFalse(cleaned.contains('}'))
        assertTrue(cleaned.contains("2 × 3"))
        assertTrue(cleaned.contains("(a)/(b)"))
    }

    @Test
    fun slashCommandsSupportKhmerLevelsGlobalLevelsAndCustomSubject() {
        val kh = CurriculumCatalog.findCountryByCode("KH")!!
        val khCommands = SlashCommandHelper.buildCommandsForContext(kh, "km")
        assertEquals("/ថ្នាក់ទី១២", khCommands.first().label)
        assertTrue(khCommands.any { it.label == "/ថ្នាក់ទី៩" })
        assertTrue(khCommands.any { it.insertText == "/custom:(" })

        val filteredKh = SlashCommandHelper.filterCommands(khCommands, "/12")
        assertTrue(filteredKh.any { it.id == "kh_g12" })

        val jp = CurriculumCatalog.findCountryByCode("JP")!!
        val globalCommands = SlashCommandHelper.buildCommandsForContext(jp, "en")
        assertTrue(globalCommands.any { it.label == "/level 1" })
        assertTrue(globalCommands.any { it.label == "/level 12" })
        assertTrue(globalCommands.any { it.label == "/custom:(subject)" })

        val parsedKh = SlashCommandHelper.parseSlashCommands("/ថ្នាក់ទី១២ /custom:(រូបវិទ្យា) គណនាកម្លាំង F")
        assertEquals("រូបវិទ្យា", parsedKh.customSubject)
        assertEquals(GradeLevel.UPPER_SECONDARY, parsedKh.inferredGradeLevel)
        assertTrue(parsedKh.levelLabel!!.contains("ថ្នាក់ទី១២"))
        assertEquals("គណនាកម្លាំង F", parsedKh.cleanPrompt)

        val parsedGlobal = SlashCommandHelper.parseSlashCommands("/level 1 /custom:(Arithmetic) 5 + 7 = ?")
        assertEquals("Arithmetic", parsedGlobal.customSubject)
        assertEquals(GradeLevel.PRIMARY, parsedGlobal.inferredGradeLevel)
        assertEquals("Level 1 (Grade 1)", parsedGlobal.levelLabel)
        assertEquals("5 + 7 = ?", parsedGlobal.cleanPrompt)
    }

    @Test
    fun webSearchPluginIsRestrictedToArtSubjectAndParsesKhmerAndEnglishDifficulty() {
        val kh = CurriculumCatalog.findCountryByCode("KH")!!
        val artCommandsKh = SlashCommandHelper.buildCommandsForContext(kh, "km", SubjectCategory.ART)
        assertTrue(artCommandsKh.any { it.isWebSearchPlugin && it.label.contains("/websearch") })
        assertTrue(artCommandsKh.any { it.insertText.contains("យកស្រួលគូរ") })
        assertTrue(artCommandsKh.any { it.insertText.contains("យកពិបាកគូរ") })

        val mathCommandsKh = SlashCommandHelper.buildCommandsForContext(kh, "km", SubjectCategory.MATHEMATICS_ALGEBRA)
        assertFalse(mathCommandsKh.any { it.isWebSearchPlugin })

        val litCommandsEn = SlashCommandHelper.buildCommandsForContext(kh, "en", SubjectCategory.LITERATURE)
        assertFalse(litCommandsEn.any { it.isWebSearchPlugin })

        val parsedEasyKh = SlashCommandHelper.parseSlashCommands("/websearch យកស្រួលគូរ ផ្កាឈូក")
        assertTrue(parsedEasyKh.isWebSearchCommand)
        assertEquals(ArtDifficulty.EASY, parsedEasyKh.webSearchDifficulty)
        assertTrue(parsedEasyKh.webSearchQuery.contains("ផ្កាឈូក"))

        val parsedHardKh = SlashCommandHelper.parseSlashCommands("/websearch យកពិបាកគូរ ប្រាសាទអង្គរវត្ត")
        assertTrue(parsedHardKh.isWebSearchCommand)
        assertEquals(ArtDifficulty.HARD, parsedHardKh.webSearchDifficulty)
        assertTrue(parsedHardKh.webSearchQuery.contains("ប្រាសាទអង្គរវត្ត"))

        val parsedHardEn = SlashCommandHelper.parseSlashCommands("/websearch hard draw dragon")
        assertTrue(parsedHardEn.isWebSearchCommand)
        assertEquals(ArtDifficulty.HARD, parsedHardEn.webSearchDifficulty)
        assertEquals("dragon", parsedHardEn.webSearchQuery)

        val parsedEasyEn = SlashCommandHelper.parseSlashCommands("/websearch easy draw cute cat")
        assertTrue(parsedEasyEn.isWebSearchCommand)
        assertEquals(ArtDifficulty.EASY, parsedEasyEn.webSearchDifficulty)
        assertEquals("cute cat", parsedEasyEn.webSearchQuery)
    }

    @Test
    fun googleArtSearcherExtractsSafeUrlsAndJarvisSanitizerCleansBlocks() {
        val sampleHtml = """
            <img src="https://example.org/drawings/easy-lotus.jpg" />
            <a href="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcAbCdEf123">thumb</a>
            <img src="https://thailand-art.example/bad.png" />
        """.trimIndent()
        val urls = GoogleArtImageSearcher.extractCandidateImageUrlsFromHtml(sampleHtml)
        assertTrue(urls.contains("https://example.org/drawings/easy-lotus.jpg"))
        assertTrue(urls.any { it.contains("gstatic.com/images") })
        assertFalse(urls.any { it.contains("thailand", ignoreCase = true) })

        val block = WebSearchImageParser.formatBlock(
            WebSearchImageData(
                imageUrl = "https://example.org/lotus.png",
                localPath = "/tmp/lotus.png",
                query = "lotus",
                difficultyId = "easy",
                difficultyLabel = "Easy Draw",
                sourceLabel = "www.google.com"
            )
        )
        val rawAssistant = "$block\n\n១. ចាប់ផ្តើមគូររង្វង់កណ្ដាលជាមុនសិន"
        val parsed = WebSearchImageParser.parse(rawAssistant)
        assertNotNull(parsed.imageCard)
        assertEquals("easy", parsed.imageCard?.difficultyId)
        assertEquals("www.google.com", parsed.imageCard?.sourceLabel)
        assertEquals("១. ចាប់ផ្តើមគូររង្វង់កណ្ដាលជាមុនសិន", parsed.textWithoutCard)

        val speechClean = JarvisVoiceSpeaker.sanitizeForSpeech(rawAssistant)
        assertFalse(speechClean.contains("WEBSEARCH_IMAGE"))
        assertTrue(speechClean.contains("ចាប់ផ្តើមគូរ"))
    }

    @Test
    fun settingsSidebarChristmasAndSpeakingModeStringsExistInKhmerAndEnglish() {
        val kmStrings = AppStrings.forLanguage("km")
        val enStrings = AppStrings.forLanguage("en")

        assertEquals("API", kmStrings.settingsTabApi)
        assertEquals("UI", kmStrings.settingsTabUi)
        assertEquals("MCP", kmStrings.settingsTabMcp)
        assertEquals("Token", kmStrings.settingsTabToken)
        assertEquals("API", enStrings.settingsTabApi)
        assertEquals("UI", enStrings.settingsTabUi)
        assertEquals("MCP", enStrings.settingsTabMcp)
        assertEquals("Token", enStrings.settingsTabToken)

        assertTrue(kmStrings.christmasBgTitle.contains("Christmas"))
        assertTrue(enStrings.christmasBgTitle.contains("Christmas"))
        assertTrue(kmStrings.mcpDialogTitle.isNotBlank())
        assertTrue(enStrings.mcpBrowserTab.contains("Browser"))
        assertTrue(enStrings.mcpCustomTab.contains("Custom"))
        assertTrue(kmStrings.jarvisSpeechModeDesc.isNotBlank())
        assertTrue(enStrings.jarvisSpeechModeDesc.isNotBlank())
        assertTrue(enStrings.oauthSuccessBadge.isNotBlank())
        assertTrue(enStrings.apiKeyModeCustomKey.isNotBlank())
        assertTrue(enStrings.mcpServerUrlLabel.isNotBlank())
        assertTrue(enStrings.normalServerUrlLabel.isNotBlank())
    }

    @Test
    fun oauthTokenManagerGeneratesUniqueTokensAndVerifiesExactMatches() {
        val token1 = OAuthTokenManager.generateAccessToken()
        val token2 = OAuthTokenManager.generateAccessToken()
        assertTrue(token1.startsWith("KGPT-"))
        assertTrue(token2.startsWith("KGPT-"))
        assertFalse(token1 == token2)
        assertTrue(OAuthTokenManager.verifyTokenMatch(token1, "  $token1\n"))
        assertFalse(OAuthTokenManager.verifyTokenMatch(token1, "${token1}X"))
        assertFalse(OAuthTokenManager.verifyTokenMatch("", token1))
        assertEquals("KGPT-abc123", OAuthTokenManager.sanitizeToken(" KGPT-abc123 \u200B"))
        assertEquals(ApiKeyProfileMode.NORMAL_GEMINI, ApiKeyProfileMode.fromId(null))
        assertEquals(ApiKeyProfileMode.CUSTOM_API_KEY, ApiKeyProfileMode.fromId("custom_api_key"))
    }

    @Test
    fun modelCatalogIdentifiesFreeTierModelsAndParsesMcpJsonRpcAndSse() {
        assertTrue(GeminiModelCatalog.isFreeTierModel("gemini-3.8-flash"))
        assertTrue(GeminiModelCatalog.isFreeTierModel("gemini-3.5-flash-lite"))
        assertFalse(GeminiModelCatalog.isFreeTierModel("gemini-4-carbon"))
        assertFalse(GeminiModelCatalog.isFreeTierModel("gemini-2.5-pro"))
        assertTrue(GeminiModelCatalog.resolveTierBadge("gemini-3.5-flash-lite").contains("Free"))

        val directJson = McpConnectorManager.extractJsonCandidateFromSseOrBody(
            """{"jsonrpc":"2.0","id":1,"result":{"serverInfo":{"name":"StudyMCP"}}}"""
        )
        assertNotNull(directJson)
        assertTrue(directJson!!.contains("StudyMCP"))

        val sseJson = McpConnectorManager.extractJsonCandidateFromSseOrBody(
            """
            event: message
            data: {"jsonrpc":"2.0","id":2,"result":{"tools":[{"name":"search_notes"}]}}

            """.trimIndent()
        )
        assertNotNull(sseJson)
        assertTrue(sseJson!!.contains("search_notes"))

        val dualConnector = McpConnectorEntity(
            name = "Dual MCP",
            connectorType = "custom",
            url = "https://mcp.example.com/rpc",
            iconKey = "hub",
            mcpServerUrl = "https://mcp.example.com/rpc",
            serverUrl = "https://api.example.com/status",
            useOAuth = true,
            oauthVerified = true
        )
        assertEquals("https://mcp.example.com/rpc", dualConnector.effectiveMcpEndpoint)
        assertEquals("https://api.example.com/status", dualConnector.effectiveServerEndpoint)
        assertEquals("https://mcp.example.com/rpc", dualConnector.primaryDisplayUrl)
    }

    @Test
    fun textbookCreatorSupportsKhmerNumeralsSeparateObjectsStylesAndFonts() {
        assertEquals("១២", KhmerTextbookPrompts.toKhmerNumerals(12))
        assertEquals("១០៥", KhmerTextbookPrompts.toKhmerNumerals(105))
        assertEquals(3, IllustrationStyle.entries.size)
        assertEquals(4, TextbookFontFamily.entries.size)
        assertEquals(IllustrationStyle.HISTORICAL_ARCHIVAL_MONO, IllustrationStyle.fromId(null))
        assertEquals(TextbookFontFamily.NOTO_SERIF_KHMER, TextbookFontFamily.fromId(null))

        val sampleAiOutput = """
            [PAGE]
            HEADER_LABEL: មេរៀនទី ១
            TITLE: **មោទនភាពជាតិ**
            IMAGE_PROMPT: Angkor Wat central causeway archival monochrome photograph
            IMAGE_CAPTION: រូបភាពបង្កើតដោយ AI សម្រាប់គោលបំណងអប់រំ
            PARAGRAPH: ប្រទេសកម្ពុជា មានប្រវត្តិសាស្ត្រដ៏រុងរឿង {បុរាណ} ។
            PARAGRAPH: #កូនខ្មែរគ្រប់រូបគួរសិក្សា និងថែរក្សាបេតិកភណ្ឌជាតិ ។
            [/PAGE]
        """.trimIndent()

        val pages = KhmerTextbookPrompts.parseStructuredTextbookResponse(
            rawText = sampleAiOutput,
            fallbackTopic = "Fallback",
            defaultStyle = IllustrationStyle.HISTORICAL_ARCHIVAL_MONO,
            defaultFont = TextbookFontFamily.NOTO_SERIF_KHMER,
            isKhmer = true
        )
        assertEquals(1, pages.size)
        val p = pages.first()
        assertEquals(1, p.pageNumber)
        assertEquals("មេរៀនទី ១", p.headerLabel)
        assertEquals("មោទនភាពជាតិ", p.title)
        assertTrue(p.imagePrompt.contains("Angkor Wat"))
        assertTrue(p.imageCaption.contains("AI"))
        assertEquals(2, p.paragraphs.size)
        assertTrue(p.paragraphs.none { it.contains('*') || it.contains('#') || it.contains('{') || it.contains('}') })
        assertTrue(p.title.none { it == '*' || it == '#' })
    }

    @Test
    fun appUpdateManagerComparesVersionsAndRejectsUnsafeUrls() {
        assertTrue(AppUpdateManager.compareSemver("1.8", "1.7.8") > 0)
        assertTrue(AppUpdateManager.compareSemver("2.0.0", "1.9.9") > 0)
        assertEquals(0, AppUpdateManager.compareSemver("v1.8", "1.8.0"))
        assertTrue(AppUpdateManager.compareSemver("1.7.8", "1.8") < 0)

        assertTrue(AppUpdateManager.isRemoteNewer(17, "1.8", 18, "1.8.1"))
        assertTrue(AppUpdateManager.isRemoteNewer(17, "1.8", 18, "1.8"))
        assertTrue(AppUpdateManager.isRemoteNewer(17, "1.8", 17, "1.8.1"))
        assertFalse(AppUpdateManager.isRemoteNewer(17, "1.8", 17, "1.8"))
        assertFalse(AppUpdateManager.isRemoteNewer(17, "1.8", 16, "1.9"))

        assertFalse(AppUpdateManager.isSafeHttpsUrl("http://tankuch701-aoo.github.io/KhmerGPT/app-release.apk"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("https://localhost/app-release.apk"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("https://127.0.0.1/app-release.apk"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("https://192.168.1.1/app-release.apk"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("https://10.0.0.5/app-release.apk"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("https://169.254.169.254/latest/meta-data"))
        assertFalse(AppUpdateManager.isSafeHttpsUrl("not-a-url"))
    }

    @Test
    fun googleAuthHelperValidatesWebClientIdFormat() {
        val valid = "1234567890-abcdef123456.apps.googleusercontent.com"
        assertEquals(valid, GoogleAuthHelper.resolveWebClientId("  $valid  "))
        assertEquals("", GoogleAuthHelper.resolveWebClientId("invalid-client-id"))
        assertEquals("", GoogleAuthHelper.resolveWebClientId("   "))
    }

    @Test
    fun aiThoughtParserHandlesClosedStreamingAndSpeechSanitization() {
        val combined = AiThoughtParser.formatBlock(
            thought = "គិតពីរូបមន្ត a + b",
            answer = "ចម្លើយគឺ 5"
        )
        val parsed = AiThoughtParser.parse(combined)
        assertEquals("គិតពីរូបមន្ត a + b", parsed.thoughtText)
        assertEquals("ចម្លើយគឺ 5", parsed.answerText)
        assertEquals("ចម្លើយគឺ 5", AiThoughtParser.stripThought(combined))

        val speechClean = JarvisVoiceSpeaker.sanitizeForSpeech(combined)
        assertFalse(speechClean.contains("AI_THOUGHT"))
        assertFalse(speechClean.contains("រូបមន្ត"))
        assertTrue(speechClean.contains("ចម្លើយគឺ 5"))

        val streamingUnclosed = "[AI_THOUGHT]\nកំពុងវិភាគលំហាត់"
        val streamingParsed = AiThoughtParser.parse(streamingUnclosed)
        assertTrue(streamingParsed.thoughtText.contains("កំពុងវិភាគលំហាត់"))
        assertEquals("", streamingParsed.answerText)

        val plain = "Plain answer without thoughts"
        val plainParsed = AiThoughtParser.parse(plain)
        assertEquals("", plainParsed.thoughtText)
        assertEquals(plain, plainParsed.answerText)
    }

    @Test
    fun retiredGemini25FlashMigratesToLatestFreeDefault() {
        assertTrue(GeminiModelCatalog.isRetiredModelId("gemini-2.5-flash"))
        assertFalse(GeminiModelCatalog.isRetiredModelId("gemini-3.8-flash"))
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.sanitizeOrMigrateModelId("gemini-2.5-flash"))
        assertEquals("gemini-3.8-flash", GeminiModelCatalog.defaultModel.apiModelId)
        assertTrue(GeminiModelCatalog.isFreeTierModel("gemini-3.8-flash"))
    }
}

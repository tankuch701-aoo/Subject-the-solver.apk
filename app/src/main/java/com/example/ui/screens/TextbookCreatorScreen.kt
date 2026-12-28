package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.document.IllustrationStyle
import com.example.data.document.KhmerTextbookPrompts
import com.example.data.document.TextbookDocument
import com.example.data.document.TextbookFontFamily
import com.example.data.document.TextbookPageObject
import com.example.ui.theme.AppTheme
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextbookCreatorScreen(
    document: TextbookDocument,
    languageCode: String,
    isGeneratingDoc: Boolean,
    isGeneratingImage: Boolean,
    isExportingPdf: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    lastExportedPdfPath: String?,
    onBack: () -> Unit,
    onUpdateDocumentMeta: (topic: String, sourceNotes: String, gradeLabel: String) -> Unit,
    onGenerateDocumentAi: (topic: String, sourceNotes: String, gradeLabel: String, pageCount: Int, style: IllustrationStyle, font: TextbookFontFamily) -> Unit,
    onUpdatePage: (Int, TextbookPageObject) -> Unit,
    onGenerateIllustrationForPage: (Int, String, IllustrationStyle) -> Unit,
    onApplyStyleToPageImage: (Int, IllustrationStyle) -> Unit,
    onPickImageForPage: (Int) -> Unit,
    onPickEmblemForPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onDuplicatePage: (Int) -> Unit,
    onMovePage: (Int, Int) -> Unit,
    onDeletePage: (Int) -> Unit,
    onExportPdf: () -> Unit,
    onSharePdf: (String) -> Unit,
    onOpenPdf: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val isKhmer = languageCode.equals("km", ignoreCase = true)
    var selectedPageIndex by remember(document.pages.size) {
        mutableIntStateOf(0.coerceAtMost((document.pages.size - 1).coerceAtLeast(0)))
    }
    val safeIndex = selectedPageIndex.coerceIn(0, (document.pages.size - 1).coerceAtLeast(0))
    val activePage = document.pages.getOrNull(safeIndex)

    var topicInput by remember(document.id) { mutableStateOf(document.topic) }
    var sourceInput by remember(document.id) { mutableStateOf(document.sourceNotes) }
    var gradeInput by remember(document.id) { mutableStateOf(document.gradeLabel) }
    var requestedPageCount by remember { mutableIntStateOf(1) }
    var showEditPanel by remember { mutableStateOf(true) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppTheme.colors.headerContainer,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("textbook_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (isKhmer) "បង្កើតសៀវភៅពុម្ព & រូបភាព" else "Khmer Textbook Creator",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isKhmer) "ទម្រង់ A4 បោះពុម្ព • កែសម្រួលវត្ថុនីមួយៗ" else "A4 Print Layout • Editable Objects",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppTheme.colors.headerAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onExportPdf,
                        enabled = !isExportingPdf && document.pages.isNotEmpty(),
                        modifier = Modifier.testTag("textbook_export_pdf_action")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AppTheme.colors.headerAccent
                            )
                        } else {
                            Icon(
                                Icons.Rounded.PictureAsPdf,
                                contentDescription = if (isKhmer) "នាំចេញ PDF" else "Export PDF",
                                tint = AppTheme.colors.headerAccent
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!statusMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!lastExportedPdfPath.isNullOrBlank() && File(lastExportedPdfPath).exists()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = File(lastExportedPdfPath).name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { onOpenPdf(lastExportedPdfPath) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(if (isKhmer) "បើក" else "Open")
                        }
                        IconButton(onClick = { onSharePdf(lastExportedPdfPath) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share PDF")
                        }
                    }
                }
            }

            // AI Document Generator Controls
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isKhmer) "បង្កើតមេរៀនសៀវភៅពុម្ពដោយ AI" else "Generate Textbook Pages with AI",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = {
                            topicInput = it
                            onUpdateDocumentMeta(it, sourceInput, gradeInput)
                        },
                        label = { Text(if (isKhmer) "ប្រធានបទមេរៀន (ឧ. មោទនភាពជាតិ / អង្គរវត្ត)" else "Lesson Topic (e.g. Angkor Wat)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("textbook_topic_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = gradeInput,
                            onValueChange = {
                                gradeInput = it
                                onUpdateDocumentMeta(topicInput, sourceInput, it)
                            },
                            label = { Text(if (isKhmer) "កម្រិតថ្នាក់" else "Grade") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isKhmer) "ទំព័រ៖" else "Pages:",
                                style = MaterialTheme.typography.labelSmall
                            )
                            (1..3).forEach { count ->
                                FilterChip(
                                    selected = requestedPageCount == count,
                                    onClick = { requestedPageCount = count },
                                    label = { Text(if (isKhmer) KhmerTextbookPrompts.toKhmerNumerals(count) else "$count") }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = sourceInput,
                        onValueChange = {
                            sourceInput = it
                            onUpdateDocumentMeta(topicInput, it, gradeInput)
                        },
                        label = { Text(if (isKhmer) "ឯកសារយោង / ចំណាំផ្ទាល់ខ្លួន (ជម្រើស)" else "Source notes / textbook excerpt (optional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onGenerateDocumentAi(
                                topicInput.trim().ifBlank { if (isKhmer) "មោទនភាពជាតិ" else "Cambodian Heritage" },
                                sourceInput.trim(),
                                gradeInput.trim(),
                                requestedPageCount,
                                activePage?.illustrationStyle ?: IllustrationStyle.HISTORICAL_ARCHIVAL_MONO,
                                activePage?.fontFamily ?: TextbookFontFamily.NOTO_SERIF_KHMER
                            )
                        },
                        enabled = !isGeneratingDoc,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.headerContainer,
                            contentColor = AppTheme.colors.headerAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("textbook_generate_ai_button")
                    ) {
                        if (isGeneratingDoc) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AppTheme.colors.headerAccent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isKhmer) "សរសេរមេរៀនសៀវភៅពុម្ព (AI)" else "Write Textbook Content (AI)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Page Manager Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                document.pages.forEachIndexed { idx, p ->
                    FilterChip(
                        selected = idx == safeIndex,
                        onClick = { selectedPageIndex = idx },
                        label = {
                            Text(
                                if (isKhmer) "ទំព័រ ${KhmerTextbookPrompts.toKhmerNumerals(idx + 1)}" else "Page ${idx + 1}",
                                maxLines = 1
                            )
                        }
                    )
                }
                OutlinedButton(
                    onClick = {
                        onAddPage()
                        selectedPageIndex = document.pages.size
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(if (isKhmer) "បន្ថែមទំព័រ" else "Add")
                }
                if (activePage != null) {
                    IconButton(onClick = { onDuplicatePage(safeIndex) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate page")
                    }
                    if (safeIndex > 0) {
                        IconButton(onClick = {
                            onMovePage(safeIndex, safeIndex - 1)
                            selectedPageIndex = safeIndex - 1
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move left")
                        }
                    }
                    if (safeIndex < document.pages.lastIndex) {
                        IconButton(onClick = {
                            onMovePage(safeIndex, safeIndex + 1)
                            selectedPageIndex = safeIndex + 1
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move right")
                        }
                    }
                    if (document.pages.size > 1) {
                        IconButton(onClick = {
                            onDeletePage(safeIndex)
                            selectedPageIndex = (safeIndex - 1).coerceAtLeast(0)
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete page", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Faithful Printed A4 Portrait Cambodian Textbook Page Preview (NO viewer chrome!)
            if (activePage != null) {
                A4TextbookPagePreview(
                    page = activePage,
                    displayPageNumber = safeIndex + 1,
                    isKhmer = isKhmer,
                    isGeneratingImage = isGeneratingImage,
                    onPickImage = { onPickImageForPage(safeIndex) },
                    onDrawImage = { onGenerateIllustrationForPage(safeIndex, activePage.imagePrompt, activePage.illustrationStyle) },
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
                )

                // Toggle Object Editor
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKhmer) "កែសម្រួលវត្ថុលើទំព័រ ${KhmerTextbookPrompts.toKhmerNumerals(safeIndex + 1)}" else "Edit Page ${safeIndex + 1} Objects",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(onClick = { showEditPanel = !showEditPanel }) {
                        Text(if (showEditPanel) (if (isKhmer) "លាក់" else "Hide") else (if (isKhmer) "បង្ហាញ" else "Show"))
                    }
                }

                if (showEditPanel) {
                    TextbookPageEditorPanel(
                        page = activePage,
                        isKhmer = isKhmer,
                        isGeneratingImage = isGeneratingImage,
                        onUpdate = { updated -> onUpdatePage(safeIndex, updated) },
                        onPickImage = { onPickImageForPage(safeIndex) },
                        onPickEmblem = { onPickEmblemForPage(safeIndex) },
                        onDrawIllustration = { prompt, style ->
                            onGenerateIllustrationForPage(safeIndex, prompt, style)
                        },
                        onSelectStyle = { style ->
                            onApplyStyleToPageImage(safeIndex, style)
                        },
                        modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)
                    )
                }
            }

            Button(
                onClick = onExportPdf,
                enabled = !isExportingPdf && document.pages.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).height(48.dp).testTag("textbook_export_pdf_button")
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isExportingPdf) {
                        if (isKhmer) "កំពុងបង្កើត PDF..." else "Exporting PDF..."
                    } else {
                        if (isKhmer) "នាំចេញជាឯកសារ PDF (A4 បោះពុម្ព)" else "Export Printable A4 PDF"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun A4TextbookPagePreview(
    page: TextbookPageObject,
    displayPageNumber: Int,
    isKhmer: Boolean,
    isGeneratingImage: Boolean,
    onPickImage: () -> Unit,
    onDrawImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = remember(page.fontFamily) { page.fontFamily.toComposeFontFamily() }
    val paperInk = Color(0xFF141414)
    val subInk = Color(0xFF4A4A4A)
    val imgFile = page.imagePath?.let { File(it) }?.takeIf { it.exists() }
    val emblemFile = page.emblemImagePath?.let { File(it) }?.takeIf { it.exists() }

    Surface(
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color(0xFFD5D5D5)),
        shape = RoundedCornerShape(2.dp), // Crisp printed paper edge
        modifier = modifier.aspectRatio(210f / 297f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            // Formal Header: Optional user-supplied emblem & label at upper-left + Centered Bold Heading
            Box(modifier = Modifier.fillMaxWidth()) {
                if (page.headerLabel.isNotBlank() || emblemFile != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        if (page.headerLabel.isNotBlank()) {
                            Text(
                                text = page.headerLabel,
                                fontFamily = fontFamily,
                                fontSize = 9.sp,
                                color = paperInk,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (emblemFile != null) {
                            AsyncImage(
                                model = emblemFile,
                                contentDescription = "User emblem",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp).padding(top = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = page.title.ifBlank { if (isKhmer) "ចំណងជើងមេរៀន" else "Lesson Title" },
                    fontFamily = fontFamily,
                    fontSize = (page.headingSizePt * 0.85f).sp,
                    fontWeight = FontWeight.Bold,
                    color = paperInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (page.headerLabel.isNotBlank() || emblemFile != null) 46.dp else 0.dp,
                            top = if (page.headerLabel.isNotBlank() || emblemFile != null) 12.dp else 2.dp
                        )
                        .align(Alignment.Center)
                )
            }

            // Thin double horizontal separator below heading
            if (page.showDoubleRule) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF222222))
                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF222222))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rectangular landscape centered illustration — NO rounded corners or decorative frame!
            val imgHeightFraction = page.imageHeightRatio.coerceIn(0.22f, 0.48f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .align(Alignment.CenterHorizontally)
                    .weight(imgHeightFraction)
                    .background(Color(0xFFF3F3F3))
                    .clickable(onClick = onPickImage),
                contentAlignment = Alignment.Center
            ) {
                if (isGeneratingImage) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Color(0xFF222222))
                        Text(
                            text = if (isKhmer) "កំពុងគូររូបភាព..." else "Drawing illustration...",
                            fontFamily = fontFamily,
                            fontSize = 9.sp,
                            color = subInk
                        )
                    }
                } else if (imgFile != null) {
                    AsyncImage(
                        model = imgFile,
                        contentDescription = page.imageCaption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = Color(0xFF777777), modifier = Modifier.size(28.dp))
                        Text(
                            text = if (isKhmer) "ចុចដើម្បីជ្រើសរូបភាព ឬប្រើប៊ូតុង គូររូប (AI)" else "Tap to choose photo or Draw with AI",
                            fontFamily = fontFamily,
                            fontSize = 9.sp,
                            color = subInk,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = onDrawImage, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                            Text(if (isKhmer) "គូររូបដោយ AI" else "Draw with AI", fontSize = 9.sp, color = Color(0xFF1D4ED8))
                        }
                    }
                }
            }

            if (page.imageCaption.isNotBlank()) {
                Text(
                    text = page.imageCaption,
                    fontFamily = fontFamily,
                    fontSize = 7.5.sp,
                    color = subInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(top = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Formal Khmer paragraphs below main image
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - imgHeightFraction),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                page.paragraphs.forEach { para ->
                    Text(
                        text = para,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = (page.bodySizePt * 0.72f).sp,
                            lineHeight = (page.bodySizePt * 1.18f).sp,
                            color = paperInk,
                            textIndent = if (page.firstLineIndentEnabled) TextIndent(firstLine = 18.sp) else TextIndent.None
                        ),
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Small page number at bottom-right
            Text(
                text = if (isKhmer) KhmerTextbookPrompts.toKhmerNumerals(displayPageNumber) else displayPageNumber.toString(),
                fontFamily = fontFamily,
                fontSize = 9.sp,
                color = paperInk,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TextbookPageEditorPanel(
    page: TextbookPageObject,
    isKhmer: Boolean,
    isGeneratingImage: Boolean,
    onUpdate: (TextbookPageObject) -> Unit,
    onPickImage: () -> Unit,
    onPickEmblem: () -> Unit,
    onDrawIllustration: (String, IllustrationStyle) -> Unit,
    onSelectStyle: (IllustrationStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header & Emblem (separate editable objects)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = page.headerLabel,
                    onValueChange = { onUpdate(page.copy(headerLabel = it)) },
                    label = { Text(if (isKhmer) "ស្លាកលើឆ្វេង (មេរៀនទី ១)" else "Header Label") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onPickEmblem,
                    modifier = Modifier.height(54.dp)
                ) {
                    Text(if (isKhmer) "និមិត្តសញ្ញា" else "Emblem", maxLines = 1)
                }
            }
            if (!page.emblemImagePath.isNullOrBlank()) {
                TextButton(onClick = { onUpdate(page.copy(emblemImagePath = null)) }) {
                    Text(if (isKhmer) "ដកនិមិត្តសញ្ញាចេញ" else "Remove Emblem")
                }
            }

            OutlinedTextField(
                value = page.title,
                onValueChange = { onUpdate(page.copy(title = it)) },
                label = { Text(if (isKhmer) "ចំណងជើងកណ្ដាល (ដិត)" else "Centered Heading") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 3 Illustration Styles
            Text(
                text = if (isKhmer) "រចនាបថរូបភាព (៣ ប្រភេទ)" else "Illustration Style (3 Modes)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IllustrationStyle.entries.forEach { style ->
                    FilterChip(
                        selected = page.illustrationStyle == style,
                        onClick = { onSelectStyle(style) },
                        label = { Text(if (isKhmer) style.labelKm else style.labelEn, maxLines = 1) }
                    )
                }
            }

            OutlinedTextField(
                value = page.imagePrompt,
                onValueChange = { onUpdate(page.copy(imagePrompt = it)) },
                label = { Text(if (isKhmer) "ពាក្យបញ្ជាគូររូបភាព (AI Illustration Prompt)" else "AI Drawing Prompt") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onDrawIllustration(page.imagePrompt.ifBlank { page.title }, page.illustrationStyle) },
                    enabled = !isGeneratingImage,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("textbook_draw_ai_image_button")
                ) {
                    Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isKhmer) "គូររូប (AI)" else "Draw (AI)", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPickImage,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isKhmer) "ជ្រើសរូបថត" else "Pick Photo", maxLines = 1)
                }
            }

            OutlinedTextField(
                value = page.imageCaption,
                onValueChange = { onUpdate(page.copy(imageCaption = it)) },
                label = { Text(if (isKhmer) "ចំណងជើងក្រោមរូប (បង្ហាញប្រភពពិត)" else "Image Caption / Provenance") },
                leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Image Height Resize Slider
            Text(
                text = if (isKhmer) "កម្ពស់រូបភាព៖ ${(page.imageHeightRatio * 100).toInt()}%" else "Image Height: ${(page.imageHeightRatio * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall
            )
            Slider(
                value = page.imageHeightRatio,
                onValueChange = { onUpdate(page.copy(imageHeightRatio = it)) },
                valueRange = 0.22f..0.48f
            )

            // Font Family Picker
            Text(
                text = if (isKhmer) "ពុម្ពអក្សរខ្មែរ Unicode (Shaping)" else "Khmer Unicode Font",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextbookFontFamily.entries.forEach { fam ->
                    FilterChip(
                        selected = page.fontFamily == fam,
                        onClick = { onUpdate(page.copy(fontFamily = fam)) },
                        label = { Text(if (isKhmer) fam.labelKm else fam.labelEn, maxLines = 1) }
                    )
                }
            }

            // Double rule & Indent toggles + Text sizes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isKhmer) "បន្ទាត់គូរក្រោមចំណងជើង" else "Double Header Rule", style = MaterialTheme.typography.labelMedium)
                Switch(
                    checked = page.showDoubleRule,
                    onCheckedChange = { onUpdate(page.copy(showDoubleRule = it)) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isKhmer) "ចូលបន្ទាត់ដើមកថាខណ្ឌ" else "First-line Indent", style = MaterialTheme.typography.labelMedium)
                Switch(
                    checked = page.firstLineIndentEnabled,
                    onCheckedChange = { onUpdate(page.copy(firstLineIndentEnabled = it)) }
                )
            }
            Text(
                text = if (isKhmer) "ទំហំអក្សរ៖ ${page.bodySizePt.toInt()}pt (ចំណងជើង ${page.headingSizePt.toInt()}pt)" else "Body ${page.bodySizePt.toInt()}pt • Heading ${page.headingSizePt.toInt()}pt",
                style = MaterialTheme.typography.labelSmall
            )
            Slider(
                value = page.bodySizePt,
                onValueChange = { onUpdate(page.copy(bodySizePt = it)) },
                valueRange = 11f..16f
            )

            HorizontalDivider()

            // Editable Separate Paragraphs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isKhmer) "កថាខណ្ឌ (${page.paragraphs.size})" else "Paragraphs (${page.paragraphs.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(
                    onClick = {
                        val updated = page.paragraphs + (if (isKhmer) "កថាខណ្ឌថ្មី..." else "New paragraph...")
                        onUpdate(page.copy(paragraphs = updated))
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(if (isKhmer) "បន្ថែម" else "Add")
                }
            }

            page.paragraphs.forEachIndexed { idx, para ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = para,
                        onValueChange = { newText ->
                            val list = page.paragraphs.toMutableList()
                            list[idx] = newText
                            onUpdate(page.copy(paragraphs = list))
                        },
                        label = { Text(if (isKhmer) "កថាខណ្ឌ ${KhmerTextbookPrompts.toKhmerNumerals(idx + 1)}" else "Paragraph ${idx + 1}") },
                        minLines = 2,
                        maxLines = 6,
                        modifier = Modifier.weight(1f)
                    )
                    if (page.paragraphs.size > 1) {
                        IconButton(
                            onClick = {
                                val list = page.paragraphs.toMutableList().apply { removeAt(idx) }
                                onUpdate(page.copy(paragraphs = list))
                            }
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete paragraph", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

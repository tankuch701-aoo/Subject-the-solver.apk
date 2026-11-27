package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CountryCurriculum
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.GradeLevel
import com.example.data.curriculum.LocalizedUiStrings
import com.example.data.curriculum.RegionPolicy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryCurriculumSheet(
    initialTab: Int = 0,
    activeCountry: CountryCurriculum,
    customCountryName: String?,
    activeLanguageCode: String,
    activeGradeLevel: GradeLevel,
    strings: LocalizedUiStrings,
    curriculumDeepDiveText: String?,
    isLoadingDeepDive: Boolean,
    onSelectCountry: (CountryCurriculum) -> Unit,
    onSelectCustomCountry: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectGradeLevel: (GradeLevel) -> Unit,
    onAnalyzeCurriculumWithAi: () -> Unit,
    onThailandQueryDetected: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var countryQuery by remember { mutableStateOf("") }
    var languageQuery by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.countryAndLanguageTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Country", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Language", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Curriculum", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            when (selectedTab) {
                0 -> {
                    CountryTabContent(
                        query = countryQuery,
                        onQueryChange = {
                            countryQuery = it
                            if (RegionPolicy.isDisallowedQueryOrCode(it)) {
                                onThailandQueryDetected()
                            }
                        },
                        activeCountry = activeCountry,
                        customCountryName = customCountryName,
                        strings = strings,
                        onSelectCountry = {
                            onSelectCountry(it)
                            selectedTab = 2
                        },
                        onSelectCustomCountry = {
                            onSelectCustomCountry(it)
                            selectedTab = 2
                        }
                    )
                }
                1 -> {
                    LanguageTabContent(
                        query = languageQuery,
                        onQueryChange = {
                            languageQuery = it
                            if (RegionPolicy.isDisallowedQueryOrCode(it)) {
                                onThailandQueryDetected()
                            }
                        },
                        activeLanguageCode = activeLanguageCode,
                        strings = strings,
                        onSelectLanguage = onSelectLanguage
                    )
                }
                else -> {
                    CurriculumDataTabContent(
                        activeCountry = activeCountry,
                        customCountryName = customCountryName,
                        activeGradeLevel = activeGradeLevel,
                        strings = strings,
                        deepDiveText = curriculumDeepDiveText,
                        isLoadingDeepDive = isLoadingDeepDive,
                        onSelectGradeLevel = onSelectGradeLevel,
                        onAnalyzeCurriculumWithAi = onAnalyzeCurriculumWithAi
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryTabContent(
    query: String,
    onQueryChange: (String) -> Unit,
    activeCountry: CountryCurriculum,
    customCountryName: String?,
    strings: LocalizedUiStrings,
    onSelectCountry: (CountryCurriculum) -> Unit,
    onSelectCustomCountry: (String) -> Unit
) {
    val isBlocked = RegionPolicy.isDisallowedQueryOrCode(query)
    val filtered = remember(query) { CurriculumCatalog.filterCountries(query) }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(strings.searchCountryHint) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("country_search_input")
    )

    if (isBlocked) {
        ThailandBlockedNoticeCard(strings = strings)
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.countryCode }) { country ->
                val isSelected = customCountryName.isNullOrBlank() &&
                    country.countryCode == activeCountry.countryCode
                Surface(
                    onClick = { onSelectCountry(country) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = country.flagEmoji,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${country.nameEn} • ${country.nameNative}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "${country.authorityName} • ${country.examSystem}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (query.trim().length >= 2 && filtered.isEmpty()) {
                item {
                    OutlinedButton(
                        onClick = { onSelectCustomCountry(query.trim()) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Use curriculum for \"${query.trim()}\"")
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageTabContent(
    query: String,
    onQueryChange: (String) -> Unit,
    activeLanguageCode: String,
    strings: LocalizedUiStrings,
    onSelectLanguage: (String) -> Unit
) {
    val isBlocked = RegionPolicy.isDisallowedQueryOrCode(query)
    val filtered = remember(query) { CurriculumCatalog.filterLanguages(query) }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(strings.searchLanguageHint) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("language_search_input")
    )

    if (isBlocked) {
        ThailandBlockedNoticeCard(strings = strings)
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.code }) { lang ->
                val isSelected = lang.code == activeLanguageCode
                Surface(
                    onClick = { onSelectLanguage(lang.code) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "${lang.englishName} (${lang.code.uppercase()})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurriculumDataTabContent(
    activeCountry: CountryCurriculum,
    customCountryName: String?,
    activeGradeLevel: GradeLevel,
    strings: LocalizedUiStrings,
    deepDiveText: String?,
    isLoadingDeepDive: Boolean,
    onSelectGradeLevel: (GradeLevel) -> Unit,
    onAnalyzeCurriculumWithAi: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 430.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.selectGradeLevel,
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GradeLevel.entries.forEach { grade ->
                FilterChip(
                    selected = grade == activeGradeLevel,
                    onClick = { onSelectGradeLevel(grade) },
                    label = { Text(strings.gradeNames[grade] ?: grade.name) }
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val title = customCountryName?.takeIf { it.isNotBlank() }
                    ?: "${activeCountry.flagEmoji} ${activeCountry.nameEn} (${activeCountry.nameNative})"
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${activeCountry.authorityName} • ${activeCountry.examSystem}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = activeCountry.pedagogicalStyle,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(
            text = strings.topPrioritiesLabel,
            style = MaterialTheme.typography.labelLarge
        )

        activeCountry.prioritizedSubjects
            .sortedBy { it.priorityRank }
            .forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${item.priorityRank}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.localSubjectTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = item.weightSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = item.coreTopics.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

        Button(
            onClick = onAnalyzeCurriculumWithAi,
            enabled = !isLoadingDeepDive,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("analyze_curriculum_ai_button")
        ) {
            if (isLoadingDeepDive) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(strings.loadingCurriculumData)
            } else {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(strings.exploreAiCurriculum)
            }
        }

        if (!deepDiveText.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FormattedSolutionText(
                    rawText = deepDiveText,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun ThailandBlockedNoticeCard(
    strings: LocalizedUiStrings,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("thailand_restricted_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Block,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.thailandRestrictedTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = strings.thailandRestrictedBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

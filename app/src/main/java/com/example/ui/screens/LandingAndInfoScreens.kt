package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HazardCategory
import com.example.data.HazardReportEntity
import com.example.data.PilotNeighborhood
import com.example.i18n.AppStrings
import com.example.ui.CitizenTab
import com.example.ui.InfoPageType
import com.example.ui.components.KarachiInteractiveMap
import com.example.ui.components.RaastaSafeWordmark
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LightBackground
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    strings: AppStrings,
    language: AppLanguage,
    reports: List<HazardReportEntity>,
    onToggleLanguage: () -> Unit,
    onReportClick: () -> Unit,
    onExploreMapClick: () -> Unit,
    onEnterAppClick: (CitizenTab) -> Unit,
    onOpenAdminClick: () -> Unit,
    onOpenInfoPage: (InfoPageType) -> Unit
) {
    var expandedFaq by remember { mutableIntStateOf(0) }
    val faqs = if (language == AppLanguage.UR) {
        listOf(
            "کیا راستہ سیف کسی سرکاری ادارے کی ایپ ہے؟" to "نہیں۔ راستہ سیف کراچی ایک آزاد شہری ٹیکنالوجی اقدام ہے اور کسی بھی سرکاری محکمے سے باضابطہ طور پر منسلک نہیں ہے۔",
            "میری رپورٹ کی تصدیق کیسے ہوگی؟" to "ہر نئی رپورٹ ماڈریٹر قطار میں جاتی ہے جہاں تصاویر، مقام اور ڈپلیکیٹ چیک کے بعد اسے تصدیق شدہ یا مسترد کیا جاتا ہے۔",
            "پائلٹ مرحلہ کس علاقے سے شروع ہو رہا ہے؟" to "پہلا مجوزہ پائلٹ علاقہ گلشنِ اقبال ہے۔ نظام کے کامیاب تجربے کے بعد نارتھ ناظم آباد، کلفٹن، صدر اور کورنگی شامل کیے جائیں گے۔",
            "میرا ڈیٹا کہاں محفوظ ہوتا ہے؟" to "فائر بیس سیٹ اپ ترک کرنے کی وجہ سے فی الحال تمام ڈیٹا صرف اس ڈیوائس پر مقامی SQLite ڈیٹا بیس میں محفوظ ہوتا ہے۔"
        )
    } else {
        listOf(
            "Is RaastaSafe affiliated with the government?" to "No. RaastaSafe Karachi is an independent civic-tech initiative and does not claim official government partnership or endorsement.",
            "How are hazard reports verified?" to "Every submission enters Pending status for moderator inspection of photos, GPS pin, and nearby duplicates before being marked Verified or Rejected.",
            "Where is the platform launching first?" to "The proposed initial pilot neighborhood is Gulshan-e-Iqbal, expanding to North Nazimabad, Clifton, Saddar, and Korangi after validation.",
            "Where is my data stored right now?" to "Because cloud setup (Firebase) was declined, all reports, audit logs, and accounts currently persist locally on this device via SQLite."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Dark navy startup hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepNavy)
            ) {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_karachi) else null
                AsyncImage(
                    model = R.drawable.img_hero_karachi,
                    contentDescription = "Karachi evening boulevard",
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepNavy.copy(alpha = 0.86f),
                                    DeepNavy.copy(alpha = 0.72f),
                                    DeepNavy.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Navbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RaastaSafeWordmark(strings.brandName, strings.brandCity, onDark = true)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .testTag("landing_language_toggle")
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onToggleLanguage)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.Language, contentDescription = "Language", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text(strings.ctaSwitchToUrdu, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }
                    }

                    // Local & Pilot badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PrimaryBlue.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = strings.pilotNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBFDBFE),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.heroHeadline,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Text(
                            text = strings.heroSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFCBD5E1)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onReportClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("landing_report_cta")
                        ) {
                            Icon(Icons.Outlined.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.ctaReportProblem, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onExploreMapClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("landing_map_cta")
                        ) {
                            Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.ctaExploreMap, maxLines = 1)
                        }
                    }

                    // Secondary quick access links
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SecondaryNavy.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEnterAppClick(CitizenTab.HOME) }
                                .testTag("landing_open_app_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(strings.ctaEnterApp, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SecondaryNavy.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenAdminClick)
                                .testTag("landing_admin_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                                Text("Admin", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                    }

                    // Honest local mode banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarningAmber.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                            Text(
                                text = strings.localModeNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFEF3C7)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        // Interactive map preview section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.sectionPilotAreas,
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepNavy
                        )
                        Text(
                            text = if (reports.isEmpty()) "0 live hazards recorded locally · Tap to explore" else "${reports.size} recorded hazard(s) on map",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                    Text(
                        text = strings.ctaExploreMap,
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryBlue,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onExploreMapClick)
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                KarachiInteractiveMap(
                    reports = reports,
                    language = language,
                    darkStyle = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    onReportClick = { onExploreMapClick() }
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PilotNeighborhood.entries.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (n.isPrimaryPilot) PrimaryBlue.copy(alpha = 0.1f) else Color.White,
                            border = BorderStroke(1.dp, if (n.isPrimaryPilot) PrimaryBlue else Color(0xFFD8E0EC))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = if (n.isPrimaryPilot) PrimaryBlue else Color(0xFF64748B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (n.isPrimaryPilot) "${n.label(language)} ★" else n.label(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepNavy
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8 Hazard Categories Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.sectionCategories, style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                val rows = HazardCategory.entries.chunked(2)
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { cat ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onReportClick),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFD8E0EC))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(PrimaryBlue.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(categoryIcon(cat), contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(19.dp))
                                    }
                                    Text(
                                        text = cat.label(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // How it works 4-step
        item {
            val steps = if (language == AppLanguage.UR) {
                listOf(
                    "1. رپورٹ کریں" to "قسم، تصویر، GPS مقام اور شدت درج کریں۔",
                    "2. ڈپلیکیٹ چیک" to "سسٹم قریبی ملتی جلتی رپورٹس کی نشاندہی کرتا ہے۔",
                    "3. تصدیق" to "ماڈریٹر شواہد کا جائزہ لے کر رپورٹ تصدیق کرتے ہیں۔",
                    "4. شفاف ٹریکنگ" to "شہری حل کے شواہد اور مکمل تاریخ دیکھ سکتے ہیں۔"
                )
            } else {
                listOf(
                    "1. Submit Hazard" to "Select category, attach photos via Photo Picker, pin GPS or tap map.",
                    "2. Duplicate Check" to "Real proximity and text comparison warns before duplicate submissions.",
                    "3. Moderation" to "Moderators inspect evidence and approve or reject with a clear reason.",
                    "4. Evidence-Backed Tracking" to "No issue is marked resolved without documented repair evidence."
                )
            }
            Column(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .background(DeepNavy)
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.sectionHowItWorks, style = MaterialTheme.typography.titleLarge, color = Color.White)
                steps.forEach { (title, desc) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SecondaryNavy,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                            }
                        }
                    }
                }
            }
        }

        // Public resource links
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.sectionResources, style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoNavCard(strings.pageAbout, Icons.Outlined.Info, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.ABOUT) }
                    InfoNavCard(strings.pageSafetyInfo, Icons.Outlined.Security, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.SAFETY) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoNavCard(strings.pageHowItWorks, Icons.Outlined.VerifiedUser, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.HOW_IT_WORKS) }
                    InfoNavCard(strings.pagePrivacyTerms, Icons.Outlined.PrivacyTip, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.PRIVACY_SCOPE) }
                }
            }
        }

        // FAQ Accordion
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.sectionFaq, style = MaterialTheme.typography.titleLarge, color = DeepNavy)
                faqs.forEachIndexed { idx, (q, a) ->
                    val expanded = expandedFaq == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { expandedFaq = if (expanded) -1 else idx },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD8E0EC))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(q, style = MaterialTheme.typography.titleSmall, color = DeepNavy, modifier = Modifier.weight(1f))
                                Icon(
                                    if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B)
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = a,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF475569),
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Honest Footer
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                color = DeepNavy
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RaastaSafeWordmark(strings.brandName, strings.brandCity, onDark = true)
                    Text(strings.tagline, style = MaterialTheme.typography.titleSmall, color = Color(0xFF93C5FD))
                    Text(strings.disclaimerNoGovt, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoNavCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFD8E0EC))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = DeepNavy, maxLines = 2)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPageScreen(
    page: InfoPageType,
    strings: AppStrings,
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val title = when (page) {
        InfoPageType.ABOUT -> strings.pageAbout
        InfoPageType.HOW_IT_WORKS -> strings.pageHowItWorks
        InfoPageType.SAFETY -> strings.pageSafetyInfo
        InfoPageType.PRIVACY_SCOPE -> strings.pagePrivacyTerms
    }

    val sections = when (page) {
        InfoPageType.ABOUT -> listOf(
            (if (language == AppLanguage.UR) "مشن" else "Mission") to
                (if (language == AppLanguage.UR) "شہریوں کی رپورٹنگ، مقام کی ذہانت اور شفاف ٹریکنگ کے ذریعے کراچی کی سڑکوں کو محفوظ بنانا۔"
                else "Make Karachi roads safer through citizen-powered reporting, geospatial awareness, and transparent verification workflows."),
            (if (language == AppLanguage.UR) "عوامی جوابدہی" else "Public Accountability") to
                (if (language == AppLanguage.UR) "کسی بھی مسئلے کو شواہد اور جائزے کے بغیر حل شدہ ظاہر نہیں کیا جاتا اور نہ ہی کسی سرکاری ادارے کے ساتھ جھوٹا اشتراک ظاہر کیا جاتا ہے۔"
                else "RaastaSafe never fabricates hazard hotspots, never claims official government affiliation without authorization, and never marks an issue resolved without reviewed evidence.")
        )
        InfoPageType.HOW_IT_WORKS -> listOf(
            "1. Pending → Under Review" to "Submitted reports receive a unique RSK-YYYY-XXXX ID and wait for moderator review.",
            "2. Verification & Duplicate Review" to "Moderators verify evidence, inspect nearby proximity matches, and approve or reject with a documented reason.",
            "3. Assignment → In Progress" to "Verified issues can be assigned to authorized civic field teams in future municipal workflows.",
            "4. Evidence Review → Resolved" to "Resolution notes and photos must be attached before marking any hazard resolved."
        )
        InfoPageType.SAFETY -> listOf(
            "Never Report While Driving" to "Pull over safely or have a passenger take photos. Your life matters more than a report.",
            "Open Manholes & Live Wires" to "Keep a safe distance during rain or waterlogging. Warn approaching commuters safely from the sidewalk.",
            "Emergency Numbers (Pakistan)" to "For immediate life-threatening emergencies, call Rescue 1122 or Police 15. RaastaSafe is NOT an emergency dispatch service."
        )
        InfoPageType.PRIVACY_SCOPE -> listOf(
            "Approximate Public Pins" to "Toggle Approximate Public Coordinates in Profile settings to mask exact GPS decimals on public map views.",
            "Zero Broad Storage Permissions" to "Photo selection uses Android's built-in Photo Picker with zero gallery/storage permissions requested.",
            "Local Storage Notice" to strings.localModeNotice
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = strings.btnBack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (page == InfoPageType.SAFETY || page == InfoPageType.ABOUT) {
                item {
                    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_safety_banner) else null
                    AsyncImage(
                        model = R.drawable.img_safety_banner,
                        contentDescription = title,
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
            sections.forEach { (heading, body) ->
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Shield, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

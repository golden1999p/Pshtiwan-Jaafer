package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.theme.MyApplicationTheme

// --- DATA STRUCTURES ---

data class ServiceOption(
    val id: String,
    val titleKurdish: String,
    val iconEmoji: String,
    val basePricePerSqm: Int, // IQD
    val descriptionKurdish: String
)

data class PlantItem(
    val nameKurdish: String,
    val nameEnglish: String,
    val typeKurdish: String, // دار، گوڵ، ڕووەک
    val wateringKurdish: String,
    val wateringDays: Int, // default days between watering
    val sunlightKurdish: String,
    val careKurdish: String, // ئاسان، ناوەند، ئەستەم
    val descriptionKurdish: String,
    val seasonalTipKurdish: String
)

data class TrackedPlant(
    val id: String,
    val plant: PlantItem,
    val nicknameKurdish: String,
    var daysLeft: Int,
    val addedDateKurdish: String
)

data class ChatMessage(
    val senderIsUser: Boolean,
    val messageText: String,
    val timestamp: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Force RTL Layout Direction for Kurdish (Sorani) support
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        HomeGardenApp(
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeGardenApp(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(0) }
    
    // Core available services
    val services = listOf(
        ServiceOption("landscaping", "دیزاینی باخچە و پاوانکردن", "🌿", 7500, "داڕشتنی پلان، کێشانی نەخشە و ڕێکخستنی سه‌وزایی به‌ مۆدێرنترین شێواز."),
        ServiceOption("planting", "چاندنی نەمام و دابینکردنی دار", "🌳", 4500, "هێنان و چاندنی باشترین نەژادی نەمامی میوە و سێبەر گونجاو لەگەڵ هاوینی کوردستان."),
        ServiceOption("mowing", "چاککردنی گیا و کاسکردنی چیمەن", "🌱", 2500, "بڕینی گیا، دانانی بەژنی ڕێکوپێک و پاککردنەوەی زەوی لە ماددە زیانبەخشەکان."),
        ServiceOption("irrigation", "دانانی سیستمی خودکاری ئاودێری", "💧", 5000, "ڕاکێشانی بۆری، دانانی دڵۆپاندنی زیرەک بە کەمترین خەسارکردنی ئاو."),
        ServiceOption("pruning", "هەڵپاچینی درەخت و خاوێنکردنەوە", "✂️", 3000, "بڕینی لقوپۆپی دارەکان بە شێوازی زانستی بۆ زیاتر گەشەکردن و گەشانەوەیان.")
    )

    // Core plant catalog
    val plantCatalog = listOf(
        PlantItem("گوڵەباخ (سەروەر)", "Damask Rose", "گوڵ", "سێ جار لە هەفتەیەکدا", 2, "خۆری تەواو", "ئاسان", "گوڵێکی دێرین و بۆنخۆشی کوردستانە کە بەرگەی گەرمی و سەرمای توند دەگرێت.", "لە بەهاری درەنگدا پێویستی بە هەڵپاچینی سوک هەیە بۆ دەرکردنی لقی نوێ."),
        PlantItem("دار زەیتوون", "Olive Tree", "دار", "دوو هەفتە جارێک", 14, "خۆری تەواو", "زۆر ئاسان", "درەختێکی هەمیشە سەوز و پڕ پیت کە پێویستی بە کەمترین ئاو هەیە و چەندین سەدە دەژی.", "خاکەکەی مەکە بە قوڕ، لێ بگەڕێ بە تەواوی وشک ببێتەوە پێش ئاودانی نوێ."),
        PlantItem("دار هەنار", "Pomegranate Tree", "دار", "یەک جار لە هەفتەیەکدا", 7, "خۆری تەواو", "ناوەند", "یەکێک لە دارە بەنرخەکانی ناوچەکە کە حەزی لە خولی ڕێکی ئاودانە لە کاتی میوەگرتندا.", "ئاودانی ناڕێک لە کاتی پیدەگەیشتندا دەبێتە هۆی قڵیشانی هەنارەکە."),
        PlantItem("گوڵی یاسەمین", "Jasmine Vine", "ڕووەک", "دوو ڕۆژ جارێک", 2, "خۆری نیمچەیی / سێبەر", "ناوەند", "ڕووەکێکی سەرکەوتووی بۆنخۆش کە باخچەکەت پڕ دەکات لە بۆنی خۆش بە تایبەت لە شەواندا.", "پێویستی بە داربەند هەیە بۆ ئەوەی بتوانێت سەرکەوێت بە سەر دیوارەکاندا."),
        PlantItem("لاڤێندەر (خەزامی)", "Lavender", "ڕووەک", "هەفتانە یەک جار", 7, "خۆری تەواو", "ئاسان", "ڕووەکی رەنگ مۆر کە بەرگرییەکی بێوێنەی لە تینوێتی هەیە و مێش و مەگەزی زیانبەخش دوور دەخاتەوە.", "پیویستی بە خاکێکی لمی و باش ئاودێڕاو هەیە بۆ دوورکەوتنەوە لە گەنیینی ڕەگ."),
        PlantItem("دار سەروو", "Cypress Tree", "دار", "دە ڕۆژ جارێک", 10, "خۆری تەواو", "ئاسان", "درەختی هەمیشە سەوزی بەرز کە وەک پەرژینی سەوز بۆ کەمکردنەوەی با و دابینکردنی حەشارگە بەکاردێت.", "لەکاتی نەمامی گەنجدا باشتر ئاوی بدە؛ کە گەورە بوو خۆڕاگر دەبێت.")
    )

    // User's tracked plants
    val userTrackedPlants = remember {
        mutableStateListOf(
            TrackedPlant("track-1", plantCatalog[0], "گوڵەباخی پێش دەرگا", 1, "٢٠٢٦/٠٤/١٥"),
            TrackedPlant("track-2", plantCatalog[1], "زەیتوونی سەر شەقامەکە", 9, "٢٠٢٦/٠٥/٠١"),
            TrackedPlant("track-3", plantCatalog[2], "هەناری ناو بەرهەیوان", 4, "٢٠٢٦/٠٥/١٠")
        )
    }

    // AI Chat History
    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(false, "سڵاو! من یارمەتیدەری زیرەکی هۆم گاردنم. چۆن دەتوانم یارمەتیت بدەم لە باخەوانی و چاندندا؟ 🍃", "17:19"),
            ChatMessage(true, "سڵاو، باشترین کات بۆ چاندنی گوڵەباخ کەیە؟", "17:20"),
            ChatMessage(false, "باشترین کات بۆ چاندنی گوڵەباخ لە خاکی کوردستاندا سەرەتای پایزە یان کۆتایی زستان (شوبات بۆ ئادار) پێش ئەوەی گەرمای هاوین دەست پێبکات بۆ ئەوەی ڕەگی باش دابکوتێت. 🌸", "17:20")
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F9F4)) // Soft plant-tinted off-white
    ) {
        // App header (Bento Grid Clean Style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GardenBackground)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Logo & Slogan
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GardenGreenPrimary)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "هۆم ",
                            style = TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = GardenTextDark
                            )
                        )
                        Text(
                            text = "گاردن 🍃",
                            style = TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = GardenGreenPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "هۆکاری سەوزبوونی تەواوی باخچەکەت",
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GardenEarthBrown
                        )
                    )
                }

                // Small badge with date
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "بەهاری ٢٠٢٦",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GardenGreenPrimary,
                                textAlign = TextAlign.Center
                            )
                        )
                        Text(
                            text = "٢٣ی ئایار",
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = AccentOrange,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }

        // Seasonal advisory banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFF9C4)) // Bright sand tint
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "زانیاری گشتی",
                tint = Color(0xFFF57F17),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ئامۆژگاری وەرزی: گەرمای کوردستان بەرەو زیادبوون دەچێت، خاک شێدار ڕابگرە و بەیانیان زوو ئاو بدە.",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Active tab container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> TabHomeScreen(
                    onBookNowClick = { selectedTab = 1 },
                    onAskAiClick = { selectedTab = 3 }
                )
                1 -> TabServicesScreen(services)
                2 -> TabPlantsScreen(plantCatalog, userTrackedPlants)
                3 -> TabAiAdvisorScreen(chatMessages)
            }
        }

        // Bottom Navigation Bar with RTL labels
        NavigationBar(
            containerColor = Color.White,
            modifier = Modifier.shadow(12.dp)
        ) {
            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = { Icon(Icons.Default.Home, contentDescription = "سەرەکی") },
                label = { Text("سەرەکی", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF2E7D32),
                    selectedTextColor = Color(0xFF2E7D32),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE8F5E9)
                )
            )
            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = { Icon(Icons.Default.Build, contentDescription = "خزمەتگوزاری") },
                label = { Text("خزمەتگوزاری", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF2E7D32),
                    selectedTextColor = Color(0xFF2E7D32),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE8F5E9)
                )
            )
            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                icon = { Icon(Icons.Default.Favorite, contentDescription = "نەمامگە") },
                label = { Text("نەمامگە", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF2E7D32),
                    selectedTextColor = Color(0xFF2E7D32),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE8F5E9)
                )
            )
            NavigationBarItem(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                icon = { Icon(Icons.Default.Search, contentDescription = "ڕاوێژکار") }, // representing chatbot/search
                label = { Text("ڕاوێژکار", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF2E7D32),
                    selectedTextColor = Color(0xFF2E7D32),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE8F5E9)
                )
            )
        }
    }
}

// ==================== TABS IMPLEMENTATION ====================

// --- TAB 1: HOME & ABOUT ---
@Composable
fun TabHomeScreen(
    onBookNowClick: () -> Unit,
    onAskAiClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bento Style Hero card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = GardenGreenPrimary)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(GardenGreenPrimary, Color(0xFF1E3F1A))
                        )
                    )
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                // Top Tag Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🌿 باشترین خزمەتگوزاری باخەوانی ٢٠٢٦",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "باخچەکەت بکە بە بەهەشتێکی بچووک",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 34.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = "باشترین خزمەتگوزاری باخەوانی، چاندنی نەمام، و دیزاینکردنی مۆدێرن بە دەستی ئەندازیاران و باخەوانانی لێهاتوو لە کوردستان.",
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onBookNowClick,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("غەملاندنی نرخ 📊", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = onAskAiClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ڕاوێژی ژیری دەستکرد 🤖", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // About section (دەربارەی ئێمە) - Styled as a Premium Bento Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, BentoBorder),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F3EA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👨‍🌾", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "دەربارەی هۆم گاردن",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GardenGreenPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "ئێمە تیمی هۆم گاردن، هەوڵدەدەین ژینگەیەکی ئارام و پڕ لە گوڵ و سەوزایی بۆ کڕیارەکانمان دابین بکەین. هۆم گاردن کۆمەڵێک ئەندازیاری کشتوکاڵی لێهاتوو کۆدەکەینەوە تا باشترین خزمەتگوزاری هەمیشەیی پێشکەش بکەین.",
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = Color(0xFF4A5D4A)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Overlapping avatar pile mirroring bento design layout
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Row(modifier = Modifier.padding(end = 6.dp)) {
                        listOf(
                            Color(0xFFC8E6C9),
                            Color(0xFFA5D6A7),
                            Color(0xFF81C784)
                        ).forEachIndexed { index, color ->
                            Box(
                                modifier = Modifier
                                    .padding(start = if (index > 0) (-12).dp else 0.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when(index) {
                                        0 -> "🌸"
                                        1 -> "🎯"
                                        else -> "🌿"
                                    },
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    Text(
                        text = "+٥٠٠ کڕیاری ڕازی لە کوردستان",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GardenGreenPrimary
                    )
                }
            }
        }

        // Feature highlights grouped into a clean Bento block
        Text(
            text = "تایبەتمەندی و ئەزموونی ئێمە",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GardenGreenPrimary,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stat 1: Elegant Quick Stat (Orange/Terracotta Highlight)
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "+١٠",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentOrange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ساڵ ئەزموونی تەواو",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = GardenGreenPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "خزمەتی هۆشیار بە سروشت",
                        fontSize = 9.sp,
                        color = GardenEarthBrown,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }

            // Stat 2: Bento Location Card (Sage Green theme #86A373)
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = GardenGreenLight),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📍", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "هەرێمی کوردستان",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "سلێمانی، هەولێر و دهۆک",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }

            // Stat 3: Local adaptation checklist
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = GardenSand),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BentoBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("☀️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ئاودێری شێدار",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = GardenGreenPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "بۆ بەرگری هاوین",
                        fontSize = 9.sp,
                        color = GardenGreenPrimary.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

// --- TAB 2: SERVICES & ONLINE ESTIMATOR ---
@Composable
fun TabServicesScreen(services: List<ServiceOption>) {
    var selectedServiceId by remember { mutableStateOf(services[0].id) }
    var gardenSizeSqm by remember { mutableStateOf(50f) }
    
    // Addons checkbox states
    var addFertilizer by remember { mutableStateOf(false) }
    var addStonePathway by remember { mutableStateOf(false) }
    var addSmartSensor by remember { mutableStateOf(false) }

    // Booking form states
    var userName by remember { mutableStateOf("") }
    var userPhone by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("هەولێر") }
    var desiredDate by remember { mutableStateOf("٢٠٢٦/٠٦/٠١") }
    var additionalNotes by remember { mutableStateOf("") }
    val cities = listOf("هەولێر", "سلێمانی", "دهۆک", "کەرکووک")
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    // Cost calculation
    val currentService = services.find { it.id == selectedServiceId } ?: services[0]
    val baseCost = (gardenSizeSqm * currentService.basePricePerSqm).toInt()
    
    val fertilizerCost = if (addFertilizer) 25000 else 0
    val pathwayCost = if (addStonePathway) 75000 else 0
    val sensorCost = if (addSmartSensor) 45000 else 0
    val totalCost = baseCost + fertilizerCost + pathwayCost + sensorCost

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "دیاریکردنی خزمەتگوزاری و غەمڵاندنی تێچوو",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GardenGreenPrimary
        )

        // Service selector cards - Styled as Premium Bento Units
        services.forEach { service ->
            val isSelected = service.id == selectedServiceId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedServiceId = service.id }
                    .shadow(if (isSelected) 2.dp else 0.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFFF1F3EA) else Color.White
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) GardenGreenPrimary else BentoBorder
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color.White else Color(0xFFF9FAF5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = service.iconEmoji,
                            fontSize = 26.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = service.titleKurdish,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GardenTextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = service.descriptionKurdish,
                            fontSize = 12.sp,
                            color = GardenEarthBrown,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تێچووی سەرەتایی: ${service.basePricePerSqm} دینار بۆ مەتری دووجا",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GardenGreenPrimary
                        )
                    }
                }
            }
        }

        // Slider for area size - Styled as a coherent Bento card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "ڕووبەری مەزەندەکراوی باخچەکەت:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GardenTextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${gardenSizeSqm.toInt()} مەتری چوارگۆشە (م²)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GardenGreenPrimary
                    )
                    Text(
                        text = "١٠م² ئاسایی - ٥٠٠م² گەورە",
                        fontSize = 11.sp,
                        color = GardenEarthBrown
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Slider(
                    value = gardenSizeSqm,
                    onValueChange = { gardenSizeSqm = it },
                    valueRange = 10f..500f,
                    colors = SliderDefaults.colors(
                        thumbColor = GardenGreenPrimary,
                        activeTrackColor = GardenGreenLight,
                        inactiveTrackColor = Color(0xFFE8ECE0)
                    )
                )
            }
        }

        // Addon Checklist cards - Styled in Bento visual container
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "خزمەتگوزاری زیادکراو و دابینکردنی تر:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GardenTextDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                
                // Addon 1
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { addFertilizer = !addFertilizer }.padding(vertical = 6.dp)
                ) {
                    Checkbox(
                        checked = addFertilizer,
                        onCheckedChange = { addFertilizer = it },
                        colors = CheckboxDefaults.colors(checkedColor = GardenGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("دابینکردنی پەینی کوردی نایاب (+25,000 دینار)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenTextDark)
                        Text("خاکێکی دەوڵەمەند بە ماددە خۆراکیە سروشتیەکان بۆ پێدانی هێزی گەشە بە ڕووەکەکان", fontSize = 11.sp, color = GardenEarthBrown)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Addon 2
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { addStonePathway = !addStonePathway }.padding(vertical = 6.dp)
                ) {
                    Checkbox(
                        checked = addStonePathway,
                        onCheckedChange = { addStonePathway = it },
                        colors = CheckboxDefaults.colors(checkedColor = GardenGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("ڕێچکەی دیزاینایی بە بەردی سروشتی (+75,000 دینار)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenTextDark)
                        Text("دروستکردنی ڕێڕەوی تێپەڕبوون لە باخچەدا بۆ دیمەنێکی مۆدێرن و ڕێگری زیان بە گیاکان", fontSize = 11.sp, color = GardenEarthBrown)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Addon 3
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { addSmartSensor = !addSmartSensor }.padding(vertical = 6.dp)
                ) {
                    Checkbox(
                        checked = addSmartSensor,
                        onCheckedChange = { addSmartSensor = it },
                        colors = CheckboxDefaults.colors(checkedColor = GardenGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("هەستەوەری ژیری کۆنترۆڵی ئاو (+45,000 دینار)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenTextDark)
                        Text("ئامادەکردنی سێنسەر لە قووڵایی خاکدا بۆ ڕێتێکردنی گەیشتنی زانیاری شێداری بە مۆبایلەکەت", fontSize = 11.sp, color = GardenEarthBrown)
                    }
                }
            }
        }

        // Live Quote Summary Box - Beautifully styled
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3EA)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "غەمڵاندنی تێچووی کۆتایی 📊",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GardenGreenPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("خزمتگوزاری سەرەکی:", fontSize = 12.sp, color = GardenEarthBrown)
                    Text("%,d دیناری عێراقی".format(baseCost), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenTextDark)
                }
                
                val addonsTotal = fertilizerCost + pathwayCost + sensorCost
                if (addonsTotal > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("تێچووی زیادکراوەکان:", fontSize = 12.sp, color = GardenEarthBrown)
                        Text("%,d دیناری عێراقی".format(addonsTotal), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenTextDark)
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                // Divider line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BentoBorder)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("کۆی گشتی غەمڵێنراو:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GardenGreenPrimary)
                    Text(
                        text = "%,d دیناری عێراقی".format(totalCost),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentOrange
                    )
                }
            }
        }

        // Booking fields
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "فۆرمی ناونووسین و ناردنی داخوازی",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GardenTextDark
                )

                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("ناوی سیانیت بنووسە") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary)
                )

                OutlinedTextField(
                    value = userPhone,
                    onValueChange = { userPhone = it },
                    label = { Text("ژمارەی مۆبایل بۆ پەیوەندیگرتن") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary)
                )

                // Simple flow layout for cities selector
                Column {
                    Text("دیاریکردنی ناوچە/شار نیشتەجێبوون", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = GardenEarthBrown)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cities.forEach { city ->
                            val isSelected = selectedCity == city
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) GardenGreenPrimary else Color(0xFFF1F3EA))
                                    .clickable { selectedCity = city }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    city,
                                    color = if (isSelected) Color.White else GardenGreenPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = desiredDate,
                    onValueChange = { desiredDate = it },
                    label = { Text("ڕێکەوتی گونجاو بۆ سەردانکردن") },
                    trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "کات") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary)
                )

                OutlinedTextField(
                    value = additionalNotes,
                    onValueChange = { additionalNotes = it },
                    label = { Text("تێبینی یان زانیاری تر دەربارەی دۆخی باخچەکەت") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary),
                    maxLines = 3
                )

                Button(
                    onClick = {
                        if (userName.isNotBlank() && userPhone.isNotBlank()) {
                            showSuccessDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = userName.isNotBlank() && userPhone.isNotBlank()
                ) {
                    Text("ناردنی داواکاری و تۆمارکردن 📩", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        userName = ""
                        userPhone = ""
                        additionalNotes = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary)
                ) {
                    Text("زۆرباشە 👍", color = Color.White)
                }
            },
            title = {
                Text(
                    text = "تۆمارکردن سەرکەوتوو بوو! 🎉",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GardenGreenPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "باخەوانی ئازیز $userName، داواکاریەکەت بە سەرکەوتوویی تۆمارکرا. کۆدی داواکاریەکەت: #HG-2026-618\n",
                        fontSize = 12.sp,
                        color = GardenTextDark
                    )
                    Text(
                        text = "شیکردنەوەی خزمەتگوزاری:\n• جۆر: ${currentService.titleKurdish}\n• شوێن: $selectedCity\n• قەبارە: ${gardenSizeSqm.toInt()} م²\n• کۆی گشتی غەمڵێنراو: %,d دینار".format(totalCost),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GardenGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ئەندازیارانی هۆم گاردن بە زووترین کات (لەکاتی کەمتر لە ١٢ کاتژمێر) پەیوەندیت پێوە دەکەن سەبارەت بە دیاریکردنی کاتی سەردان.",
                        fontSize = 11.sp,
                        color = GardenEarthBrown
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// --- TAB 3: PLANT CATALOG & WATER TRACKER ---
@Composable
fun TabPlantsScreen(
    plantCatalog: List<PlantItem>,
    userTrackedPlants: MutableList<TrackedPlant>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("هەموو") } // هەموو، دار، گوڵ، ڕووەک
    var expandedPlantName by remember { mutableStateOf<String?>(null) }
    
    // Tracking plant custom state
    var showTrackNicknameDialog by remember { mutableStateOf<PlantItem?>(null) }
    var trackerNickname by remember { mutableStateOf("") }
    
    var showWateringSuccessMessage by remember { mutableStateOf<String?>(null) }

    val filteredPlants = plantCatalog.filter {
        val matchesSearch = it.nameKurdish.contains(searchQuery, ignoreCase = true) ||
                            it.nameEnglish.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategoryFilter == "هەموو" || it.typeKurdish == selectedCategoryFilter
        matchesSearch && matchesCategory
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tracker module
        Text(
            text = "باخچەکەم و چاودێری ئاودان ⏰",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GardenGreenPrimary
        )

        if (userTrackedPlants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF6)),
                border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "هێشتا هیچ درەخت یان گوڵێکت بۆ باخچەکەت سەرپەرشت نەکردووە. لە نەمامگەی خوارەوە دانەیەک زیاد بکە بۆ تاقیکردنەوەی چاودێڕی بیرخەرەوەی زیرەک!",
                    fontSize = 12.sp,
                    color = AccentOrange,
                    modifier = Modifier.padding(18.dp),
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            userTrackedPlants.forEach { tracked ->
                val progressValue = (tracked.daysLeft.toFloat() / tracked.plant.wateringDays.toFloat()).coerceIn(0f, 1f)
                val statusColor = when {
                    tracked.daysLeft <= 1 -> Color(0xFFC13E3E) // Premium muted dark red
                    tracked.daysLeft <= 3 -> AccentOrange // Terracotta amber
                    else -> GardenGreenPrimary // Forest green
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = tracked.nicknameKurdish,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GardenTextDark
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${tracked.plant.nameKurdish} (${tracked.plant.nameEnglish})",
                                    fontSize = 12.sp,
                                    color = GardenEarthBrown
                                )
                            }
                            
                            // Badge indicating water state
                            Card(
                                colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = when {
                                        tracked.daysLeft == 0 -> "🚨 پێویستە ئاو بدرێت"
                                        tracked.daysLeft == 1 -> "⚠️ بەیانی پێویستە"
                                        else -> "${tracked.daysLeft} ڕۆژ ماوە"
                                    },
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Small water level indicator bar
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("رادەی تێربوون لە شێداری:", fontSize = 11.sp, color = GardenEarthBrown)
                                Text("${(progressValue * 100).toInt()}%", fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = progressValue,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = statusColor,
                                trackColor = Color(0xFFF1F3EA)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تۆمارکرا لە: ${tracked.addedDateKurdish}",
                                fontSize = 10.sp,
                                color = GardenEarthBrown
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Water Action Button
                                Button(
                                    onClick = {
                                        tracked.daysLeft = tracked.plant.wateringDays
                                        showWateringSuccessMessage = "ڕووەکی '${tracked.nicknameKurdish}' بە سەرکەوتوویی ئاودرا و پڕ کرایەوە! 💦"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("ئاودان 💧", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                
                                // Remove button
                                IconButton(
                                    onClick = { userTrackedPlants.remove(tracked) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "سڕینەوە",
                                        tint = GardenEarthBrown,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Horizontal divider card action
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BentoBorder))

        // Plant Catalog Module
        Text(
            text = "فەرهەنگ و نەمامگەی هۆم گاردن 🌳",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GardenGreenPrimary
        )

        // Search options
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("گەڕان بەدوای نەمام یان دارەکان...") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary),
            shape = RoundedCornerShape(14.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "گەڕان", tint = GardenEarthBrown) }
        )

        // Category pill filters
        val categories = listOf("هەموو", "دار", "گوڵ", "ڕووەک")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategoryFilter == cat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) GardenGreenPrimary else Color(0xFFF1F3EA))
                        .clickable { selectedCategoryFilter = cat }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        cat,
                        color = if (isSelected) Color.White else GardenGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // List of filtered plants
        filteredPlants.forEach { plant ->
            val isExpanded = expandedPlantName == plant.nameKurdish
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedPlantName = if (isExpanded) null else plant.nameKurdish }
                    .shadow(if (isExpanded) 1.dp else 0.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BentoBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = plant.nameKurdish,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GardenGreenPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = plant.nameEnglish,
                                fontSize = 11.sp,
                                color = GardenEarthBrown,
                                fontWeight = FontWeight.Light
                            )
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1EB)),
                                border = BorderStroke(1.dp, AccentOrange.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = plant.typeKurdish,
                                    fontSize = 10.sp,
                                    color = AccentOrange,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3EA)),
                                border = BorderStroke(1.dp, BentoBorder),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = plant.careKurdish,
                                    fontSize = 10.sp,
                                    color = GardenGreenPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Expandable section view
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BentoBorder))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = plant.descriptionKurdish,
                            fontSize = 12.sp,
                            color = GardenTextDark,
                            lineHeight = 20.sp
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Technical specs styled as high fidelity Bento inside
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF1F3EA))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("شێوازی ئاودان", fontSize = 10.sp, color = GardenEarthBrown)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(plant.wateringKurdish, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenGreenPrimary)
                            }
                            Column {
                                Text("پێویستی بە تیشکی خۆر", fontSize = 10.sp, color = GardenEarthBrown)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(plant.sunlightKurdish, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GardenGreenPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "💡 ئامۆژگاری دروێنە: ${plant.seasonalTipKurdish}",
                                fontSize = 11.sp,
                                color = AccentOrange,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            
                            Button(
                                onClick = { showTrackNicknameDialog = plant },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("سەرپەرشتکردن +", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Watering dynamic feedback pop-up message
    if (showWateringSuccessMessage != null) {
        AlertDialog(
            onDismissRequest = { showWateringSuccessMessage = null },
            confirmButton = {
                Button(
                    onClick = { showWateringSuccessMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary)
                ) {
                    Text("باشە 💧", color = Color.White)
                }
            },
            title = { Text("ئاودان سەرکەوتوو بوو", fontWeight = FontWeight.Bold, color = GardenGreenPrimary) },
            text = { Text(showWateringSuccessMessage ?: "", color = GardenTextDark) },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Add To Tracker nickname prompt
    if (showTrackNicknameDialog != null) {
        val currentPlant = showTrackNicknameDialog!!
        AlertDialog(
            onDismissRequest = { showTrackNicknameDialog = null },
            confirmButton = {
                Button(
                    onClick = {
                        val nickname = if (trackerNickname.isNotBlank()) trackerNickname else currentPlant.nameKurdish
                        userTrackedPlants.add(
                            TrackedPlant(
                                id = "track-${System.currentTimeMillis()}",
                                plant = currentPlant,
                                nicknameKurdish = nickname,
                                daysLeft = currentPlant.wateringDays,
                                addedDateKurdish = "٢٠٢٦/٠٥/٢٣"
                            )
                        )
                        showTrackNicknameDialog = null
                        trackerNickname = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary)
                ) {
                    Text("خەزنکردن", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTrackNicknameDialog = null }) {
                    Text("پەشیمانبوونەوە", color = GardenEarthBrown)
                }
            },
            title = {
                Text(
                    "ناو بنێ بۆ ئەم ڕووەکە لە باخچەکەتدا",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GardenTextDark
                )
            },
            text = {
                Column {
                    Text(
                        "ڕووەکی چاودێڕیکراو: ${currentPlant.nameKurdish}",
                        fontSize = 12.sp,
                        color = GardenEarthBrown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = trackerNickname,
                        onValueChange = { trackerNickname = it },
                        placeholder = { Text("بۆ نموونە: گوڵەباخی لای ڕاستی حەوشە") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary)
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// --- TAB 4: AI GARDENING ADVISOR ---
@Composable
fun TabAiAdvisorScreen(chatMessages: MutableList<ChatMessage>) {
    var customQuestionInput by remember { mutableStateOf("") }
    
    // Quick-tap pre-cooked expert FAQ questions
    val faqQuestions = listOf(
        "چۆن دەتوانم ڕێگری لە زەردبوونی گەڵا بکەم؟",
        "چی بکەم بۆ ئەوەی میوەی دار هەنار قڵیش نەبێت؟",
        "باشترین ڕێگا بۆ گەشەکردنی درەختی زەیتوون چییە؟",
        "کەی دەستپێکی باشترین وەرزی چاندنە لە هەولێر؟"
    )

    val scrollState = rememberScrollState()

    // Smart Keyword Response Evaluator in Kurdish Sorani
    fun answerGardeningQuestion(question: String): String {
        return when {
            question.contains("زەرد") || question.contains("گەڵا") || question.contains("زەردبوون") -> {
                "زەردبوونی گەڵاکان زۆرجار بەهۆی یەکێک لەم سێ هۆکارەیە:\n١. زیادەڕۆیی لە ئاو پێدان (کە دەبێتە هۆی گەنیینی ڕەگ و نەگەیشتنی ئۆکسجین).\n٢. کەمی کانزای ئاسن (Iron) لە خاکەکەدا، کە پێویستە دەرمانی شیلیت ئاسن بخەیتە ژێر خاکەکە.\n٣. کەمی تیشکی خۆر بۆ دروستکردنی کلۆرۆفیل."
            }
            question.contains("هەنار") || question.contains("قڵیش") -> {
                "بۆ ڕێگریکردن لە قڵیشانی هەنار:\n- ئاوددانی ڕێک و ڕێکوپێک بپارێزە؛ هەرگیز مەهێڵە خاکی دارەکە بە تەواوی ڕەق و وشک ببێتەوە و پاشان یەکسەر ئاوی زۆری پێبدەیت.\n- خۆڵەکەی شێدار بکە نەک قوڕ و لیتە.\n- لە کۆتایی بەهاردا پەینی پۆتاسیۆم بەکاربێنە کە پێستی هەنارەکان ڕەق و بەهێزت دەکات لە کێشان."
            }
            question.contains("زەیتوون") || question.contains("درەخت") -> {
                "درەختی زەیتوون خاک و مەرجی ناوچەی کوردستانی زۆر حەز لێیە:\n- زەیتوون پێویستی بە تیشکی تەواوی خۆر هەیە (لانی کەم ٦ بۆ ٨ کاتژمێر).\n- پێویستی بە خاکێکە کە بە ئاسانی ئاو تێپەڕێنێت (خاکی تێکەڵەی قورس زۆر حەز لێناکات).\n- گەنجەکەی لە هاویندا هەفتانە ئاو بدە بەڵام داری گەورە بەرگەی وشکی توند دەگرێت."
            }
            question.contains("کەی") || question.contains("چاندن") || question.contains("هەولێر") || question.contains("سلێمانی") -> {
                "لە هەرێم و فەزای کوردستاندا:\n- وەرزی چاندنی سەوزەوات و گوڵەکانی بهار لە مانگی ئازارەوە دەستپێدەکات.\n- دارە گەورە و جێگیرەکان (سیاجە، دارسێبەر بە تەمەنەکان) لە تشرینی دووەم تا شوبات دەچێنرێن کاتێک لکەکان خەوتوون تا گواستنەوەکە تووشی شۆکی نەخات."
            }
            else -> {
                "سوپاس بۆ پرسیارەکەت. ببوورە، من خەریکی فێربوونی زیاترم زانیاری تایبەتمەندم نییە لەسەر ئەم ڕووەکە بەتایبەتی. بەڵام بە گشتی، بڕیاری ئاودان و گونجاوی خاک گەورەترین کاریگەری هەیە. ئایا پێویستت بە سەردانی نوێنەری هۆم گاردن هەیە بۆ پشکنینی ڕاستەوخۆ؟"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ڕاوێژکاری باخچە بە یارمەتی ژیری دەستکرد 🤖",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GardenGreenPrimary
        )
        
        Text(
            text = "بۆ هەر کێشەیەکی ڕووەکەکانت یان شێوازی چاندن، لێرە بیپرسیارە و یەکسەر وەڵامی ئەکادیمی وەربگرە بە زمانی کوردی.",
            fontSize = 11.sp,
            color = GardenEarthBrown,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Chat display box list inside scrollable
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BentoBorder)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatMessages) { message ->
                    val alignment = if (message.senderIsUser) Alignment.End else Alignment.Start
                    val bubbleColor = if (message.senderIsUser) GardenGreenPrimary else Color(0xFFF1F3EA)
                    val textColor = if (message.senderIsUser) Color.White else GardenTextDark
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = alignment
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 14.dp,
                                topEnd = 14.dp,
                                bottomStart = if (message.senderIsUser) 14.dp else 2.dp,
                                bottomEnd = if (message.senderIsUser) 2.dp else 14.dp
                            ),
                            colors = CardDefaults.cardColors(containerColor = bubbleColor),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Text(
                                text = message.messageText,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(12.dp),
                                color = textColor
                            )
                        }
                        Text(
                            text = message.timestamp,
                            fontSize = 9.sp,
                            color = GardenEarthBrown,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Quick tapping FAQ panel
        Column {
            Text(
                text = "پرسیارە بەربڵاوەکان (کلیک کەرە چاودێر بە):",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GardenTextDark,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            
            // Render beautiful tiny chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                faqQuestions.forEach { faq ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF1F3EA))
                            .border(1.dp, BentoBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                chatMessages.add(ChatMessage(true, faq, "17:21"))
                                chatMessages.add(ChatMessage(false, answerGardeningQuestion(faq), "17:21"))
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            faq,
                            fontSize = 11.sp,
                            color = GardenGreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Question Input field with Send Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customQuestionInput,
                onValueChange = { customQuestionInput = it },
                placeholder = { Text("پرسیار لێرە بنووسە...", fontSize = 12.sp) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GardenGreenPrimary),
                shape = RoundedCornerShape(14.dp)
            )
            
            Button(
                onClick = {
                    if (customQuestionInput.isNotBlank()) {
                        val input = customQuestionInput
                        chatMessages.add(ChatMessage(true, input, "17:22"))
                        chatMessages.add(ChatMessage(false, answerGardeningQuestion(input), "17:22"))
                        customQuestionInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GardenGreenPrimary),
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "ناردن",
                    tint = Color.White
                )
            }
        }
    }
}


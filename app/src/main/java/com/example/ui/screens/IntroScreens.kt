package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.SolarPrimaryButton
import com.example.ui.components.YemeniGeomDivider
import com.example.ui.theme.SolarBorderSoft
import com.example.ui.theme.SolarEarthyGold
import com.example.ui.theme.SolarEarthyGoldSoft
import com.example.ui.theme.SolarForestGreen
import com.example.ui.theme.SolarIvoryBg
import com.example.ui.theme.SolarLogoSurface
import com.example.ui.theme.SolarSageGreen
import com.example.ui.theme.SolarTextMain
import kotlinx.coroutines.launch

/**
 * Instant, zero-network Splash Screen inspired by refined Yemeni architectural arches.
 * NEVER waits for PHP or network calls.
 */
@Composable
fun SplashScreen(platformName: String = "SMART SOLAR") {
    val scale = remember { Animatable(0.82f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, animationSpec = tween(durationMillis = 460)) }
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.solar_emblem_yemeni_1798215028267)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SolarIvoryBg, SolarSageGreen.copy(alpha = 0.55f), SolarIvoryBg)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle minimalist qamariya-inspired decorative arch halo
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .alpha(0.32f),
        ) {
            val archStroke = Stroke(width = 2.5f)
            drawArc(
                color = SolarEarthyGold,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * 0.12f, size.height * 0.1f),
                size = Size(size.width * 0.76f, size.height * 0.85f),
                style = archStroke,
            )
            drawCircle(
                color = SolarForestGreen.copy(alpha = 0.25f),
                radius = size.minDimension * 0.44f,
                style = Stroke(width = 1.5f),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(horizontal = 36.dp),
        ) {
            Surface(
                modifier = Modifier.size(134.dp),
                shape = RoundedCornerShape(34.dp),
                color = SolarLogoSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(1.5.dp, SolarEarthyGold.copy(alpha = 0.5f)),
            ) {
                AsyncImage(
                    model = R.drawable.solar_emblem_yemeni_1798215028267,
                    contentDescription = platformName,
                    placeholder = previewPainter,
                    error = painterResource(R.drawable.solar_emblem_yemeni_1798215028267),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = platformName,
                style = MaterialTheme.typography.displayLarge,
                color = SolarForestGreen,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            YemeniGeomDivider(modifier = Modifier.width(180.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = SolarEarthyGoldSoft,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = "منصة الطاقة الشمسية الذكية",
                    style = MaterialTheme.typography.titleSmall,
                    color = SolarTextMain,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                )
            }
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int,
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "صمّم منظومتك الشمسية بنفسك",
                description = "احسب احتياج منزلك من الكهرباء وتعرّف على عدد الألواح والبطاريات والعاكس المناسب بسهولة.",
                imageRes = R.drawable.onb_male_design_1798215029530,
            ),
            OnboardingPage(
                title = "تسوق منتجات الطاقة الشمسية من أفضل المتاجر",
                description = "تصفح الألواح والبطاريات والعواكس ومستلزماتها من المتاجر والبائعين المعتمدين في مكان واحد.",
                imageRes = R.drawable.onb_male_shop_1798215031493,
            ),
            OnboardingPage(
                title = "اطلب التركيب والصيانة وتابع خدماتك بسهولة",
                description = "تواصل مع مهندسين مختصين لتركيب وصيانة منظومتك مع متابعة واضحة لحالة كل طلب.",
                imageRes = R.drawable.onb_male_service_1798215029038,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SolarIvoryBg)
            .safeDrawingPadding()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SolarLogoSurface,
                    border = BorderStroke(1.dp, SolarEarthyGold.copy(alpha = 0.45f)),
                    modifier = Modifier.size(38.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.solar_emblem_yemeni_1798215028267,
                        contentDescription = "SMART SOLAR",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SMART SOLAR",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SolarForestGreen,
                )
            }
            TextButton(
                onClick = onFinish,
                modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
                Text("تخطي", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { index ->
            val page = pages[index]
            val previewPainter = if (LocalInspectionMode.current) painterResource(page.imageRes) else null
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, SolarBorderSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f),
                ) {
                    AsyncImage(
                        model = page.imageRes,
                        contentDescription = page.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.height(26.dp))
                YemeniGeomDivider(modifier = Modifier.width(120.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = SolarTextMain,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }

        // Indicator dots
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 18.dp),
        ) {
            repeat(pages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(if (active) 28.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) SolarForestGreen else SolarEarthyGold.copy(alpha = 0.45f))
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (pagerState.currentPage > 0) {
                OutlinedButton(
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SolarForestGreen),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(0.38f)
                        .testTag("onboarding_prev_button"),
                ) {
                    Text("السابق", color = SolarForestGreen, fontWeight = FontWeight.Bold)
                }
            }
            SolarPrimaryButton(
                text = if (pagerState.currentPage == pages.lastIndex) "ابدأ الآن" else "التالي",
                testTag = "onboarding_next_button",
                onClick = {
                    if (pagerState.currentPage == pages.lastIndex) {
                        onFinish()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier.weight(if (pagerState.currentPage > 0) 0.62f else 1f),
            )
        }
    }
}

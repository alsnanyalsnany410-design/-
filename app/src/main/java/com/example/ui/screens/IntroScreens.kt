package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.SolarBgLight
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldContainer
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSecondary
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SolarGoldContainer
import com.example.ui.theme.SolarLogoSurface
import com.example.ui.theme.SolarNavy
import com.example.ui.theme.SolarOutlineLight
import kotlinx.coroutines.launch

/**
 * Instant light-themed Splash Screen.
 * Makes ZERO network calls and NEVER waits for PHP or session checks.
 */
@Composable
fun SplashScreen(platformName: String = "SMART SOLAR") {
    val scale = remember { Animatable(0.78f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            alpha.animateTo(1f, animationSpec = tween(durationMillis = 480))
        }
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_smart_solar_logo_1798193169405)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SolarBgLight, SolarEmeraldContainer, SolarBgLight)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle decorative warm sun halo
        Box(
            modifier = Modifier
                .size(280.dp)
                .alpha(0.32f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SolarGoldContainer, Color.Transparent)
                    ),
                    shape = CircleShape,
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
        ) {
            Surface(
                modifier = Modifier.size(132.dp),
                shape = RoundedCornerShape(34.dp),
                color = SolarLogoSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, SolarEmeraldSecondary.copy(alpha = 0.28f)),
            ) {
                AsyncImage(
                    model = R.drawable.img_smart_solar_logo_1798193169405,
                    contentDescription = platformName,
                    placeholder = previewPainter,
                    error = painterResource(R.drawable.img_smart_solar_logo_1798193169405),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = platformName,
                style = MaterialTheme.typography.displayLarge,
                color = SolarNavy,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = SolarGoldContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = "الطاقة الشمسية الذكية",
                    style = MaterialTheme.typography.titleSmall,
                    color = SolarEmeraldDark,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "منصتك الموثوقة للمنتجات والمتاجر والخدمات الشمسية",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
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
                title = "اكتشف عالم الطاقة الشمسية",
                description = "تصفح منتجات الطاقة الشمسية ومستلزماتها من المتاجر المتاحة.",
                imageRes = R.drawable.img_onb_explore_1798193170267,
            ),
            OnboardingPage(
                title = "صمّم منظومتك الشمسية",
                description = "تعرّف على إمكانيات حساب استهلاكك وتصميم المنظومة المناسبة لاحتياجاتك.",
                imageRes = R.drawable.img_onb_design_1798193169546,
            ),
            OnboardingPage(
                title = "خدمات متكاملة في مكان واحد",
                description = "اطلب التركيب والصيانة وتابع خدماتك من خلال تطبيق SMART SOLAR.",
                imageRes = R.drawable.img_onb_services_1798193169937,
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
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
                    modifier = Modifier.size(36.dp),
                ) {
                    AsyncImage(
                        model = R.drawable.img_smart_solar_logo_1798193169405,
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
                    color = SolarEmerald,
                )
            }
            TextButton(
                onClick = onFinish,
                modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
                Text("تخطي", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, SolarOutlineLight),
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
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = SolarNavy,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 20.dp),
        ) {
            repeat(pages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(if (active) 30.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) SolarEmerald else SolarGold.copy(alpha = 0.4f))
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
                    border = BorderStroke(1.dp, SolarEmerald),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(0.38f)
                        .testTag("onboarding_prev_button"),
                ) {
                    Text("السابق", color = SolarEmerald, fontWeight = FontWeight.Bold)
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

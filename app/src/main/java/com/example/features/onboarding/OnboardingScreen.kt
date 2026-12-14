package com.example.features.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.PersianUtils.toFa
import com.example.shared.components.GradientPrimaryButton
import com.example.shared.mascot.CodiMascot
import com.example.shared.mascot.CodiMood
import com.example.ui.theme.CodeToAccentMint
import com.example.ui.theme.CodeToBackground
import com.example.ui.theme.CodeToBorder
import com.example.ui.theme.CodeToMainText
import com.example.ui.theme.CodeToPrimaryBlue
import com.example.ui.theme.CodeToSecondaryPurple
import com.example.ui.theme.CodeToSecondaryText
import com.example.ui.theme.CodeToSurface
import com.example.ui.theme.CodeToSurfaceElevated
import com.example.ui.theme.CodeToWarningYellow
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val title: String,
    val description: String,
    val badge: String,
    val mood: CodiMood,
    val useHeroArtwork: Boolean = false,
)

private val onboardingPages = listOf(
    OnboardingPageData(
        title = "به کدتو خوش اومدی!",
        description = "اینجا دنیای یادگیری پایتون از صفرِ صفر تا ساخت پروژه‌های واقعی است؛ کاملاً به زبان فارسی و بدون نیاز به اینترنت.",
        badge = "۱ از ۵  •  شروع سفر",
        mood = CodiMood.WAVING,
        useHeroArtwork = true,
    ),
    OnboardingPageData(
        title = "با کُدی آشنا شو!",
        description = "کُدی هم‌مسیر هوشمند تو در تمام درس‌ها، تمرین‌ها و خطاهای کدنویسی است تا هیچ‌وقت وسط راه گیر نکنی.",
        badge = "۲ از ۵  •  همراه همیشه آماده",
        mood = CodiMood.HAPPY,
    ),
    OnboardingPageData(
        title = "پایتون رو قدم به قدم یاد بگیر",
        description = "۱۲ سطح جامع، ۶۰ ماژول و ۱۸۰ درس با مثال‌های واقعی، نکات طلایی و توضیح ساده‌ی اصطلاحات برنامه‌نویسی.",
        badge = "۳ از ۵  •  مسیر ساختاریافته",
        mood = CodiMood.THINKING,
    ),
    OnboardingPageData(
        title = "کدنویسی واقعی داخل اپلیکیشن",
        description = "در ویرایشگر پایتونِ کدتو کد بنویس، دکمه اجرا را بزن و خروجی واقعی را در لحظه ببین و باگ‌ها را شکار کن.",
        badge = "۴ از ۵  •  تمرین عملی",
        mood = CodiMood.ENCOURAGING,
    ),
    OnboardingPageData(
        title = "پیشرفتت رو دنبال کن و نشان بگیر",
        description = "با هر درس و چالش روزانه امتیاز XP بگیر، زنجیره روزانه‌ات را حفظ کن و نشان‌های قهرمانی کدتو را باز کن!",
        badge = "۵ از ۵  •  آماده شروعی؟",
        mood = CodiMood.CELEBRATING,
    ),
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CodeToBackground, CodeToSurface, CodeToBackground)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Skip row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CodeTo • کدتو",
                style = MaterialTheme.typography.titleMedium,
                color = CodeToAccentMint,
            )
            if (!isLastPage) {
                TextButton(
                    onClick = onFinishOnboarding,
                    modifier = Modifier.testTag("skip_onboarding_button"),
                ) {
                    Text("رد شدن", color = CodeToSecondaryText)
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIndex ->
            val page = onboardingPages[pageIndex]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CodeToPrimaryBlue.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CodeToPrimaryBlue.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = page.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = CodeToAccentMint,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                Spacer(Modifier.height(24.dp))

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = CodeToSurface,
                    border = BorderStroke(1.dp, CodeToBorder),
                    modifier = Modifier.size(210.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (page.useHeroArtwork) {
                            Image(
                                painter = painterResource(id = R.drawable.img_codi_mascot_1797095542687),
                                contentDescription = "کُدی ربات کدتو",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(182.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                            )
                        } else {
                            CodiMascot(size = 165.dp, mood = page.mood)
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CodeToMainText,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CodeToSecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }

        // Page dots indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            repeat(onboardingPages.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (active) 28.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) CodeToAccentMint else CodeToSurfaceElevated
                        )
                )
            }
        }

        if (isLastPage) {
            GradientPrimaryButton(
                text = "شروع یادگیری",
                icon = Icons.Filled.CheckCircle,
                onClick = onFinishOnboarding,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_learning_button",
            )
        } else {
            GradientPrimaryButton(
                text = "ادامه (${(pagerState.currentPage + 1).toFa()}/۵)",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "next_onboarding_button",
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

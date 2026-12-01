package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.AyanViewModel
import com.example.ui.components.BeforeAfterSlider
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: AyanViewModel,
    onBookClick: (String?) -> Unit,
    onOfferClick: (String) -> Unit = {},
    onOpenAdminTab: (String) -> Unit = {},
    onOpenWebsite: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val isDark = viewModel.isDarkMode
    val businessConfig by viewModel.businessConfig.collectAsState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item(key = "hero") {
                Column {
                    HeroSection(
                        config = businessConfig,
                        isDark = isDark,
                        isAdminUnlocked = viewModel.isAdminUnlocked,
                        onBookClick = onBookClick,
                        onViewServicesClick = {
                            scope.launch { listState.animateScrollToItem(1) }
                        },
                        onEditClick = { onOpenAdminTab("Brand & Home") }
                    )
                    StatsBanner(config = businessConfig, isDark = isDark)
                }
            }

            item(key = "services") {
                ServicesSection(
                    viewModel = viewModel,
                    isDark = isDark,
                    onBookClick = onBookClick,
                    onEditClick = { onOpenAdminTab("Services & Prices") }
                )
            }

            item(key = "estimator") {
                ServiceCostEstimator(viewModel, isDark, onBookClick)
            }

            item(key = "rate_card") {
                KarachiPremiumPricingCard(
                    viewModel = viewModel,
                    isDark = isDark,
                    onBookClick = onBookClick,
                    onEditClick = { onOpenAdminTab("Services & Prices") }
                )
            }

            item(key = "transformations") {
                BeforeAfterSlider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    isDark = isDark,
                    title = businessConfig.beforeAfterTitle,
                    subtitle = businessConfig.beforeAfterSubtitle,
                    beforePhotoUri = businessConfig.beforePhotoUri,
                    afterPhotoUri = businessConfig.afterPhotoUri
                )
            }

            item(key = "offers") {
                SeasonalOffers(
                    viewModel = viewModel,
                    isDark = isDark,
                    onOfferClick = onOfferClick,
                    onEditClick = { onOpenAdminTab("Offers") }
                )
            }

            item(key = "marketplace") {
                MarketplaceSection(
                    viewModel = viewModel,
                    isDark = isDark,
                    onEditClick = { onOpenAdminTab("Products") }
                )
            }

            item(key = "technicians") {
                MeetOurTechnicians(
                    viewModel = viewModel,
                    isDark = isDark,
                    onEditClick = { onOpenAdminTab("Techs") }
                )
            }

            item(key = "testimonials") {
                CustomerTestimonials(viewModel, isDark)
            }

            item(key = "coverage") {
                ServiceCoverageMap(
                    config = businessConfig,
                    isDark = isDark,
                    isAdminUnlocked = viewModel.isAdminUnlocked,
                    onEditClick = { onOpenAdminTab("Brand & Home") }
                )
            }

            item(key = "contact") {
                ContactFormSection(
                    viewModel = viewModel,
                    config = businessConfig,
                    isDark = isDark,
                    onOpenWebPreview = onOpenWebsite
                )
            }

            item(key = "newsletter") {
                NewsletterSection(viewModel)
            }
        }
    }
}

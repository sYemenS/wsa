package com.example.ui.cards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.UserProfile
import com.example.ui.components.AppPhoto
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OrbitLoadingView
import com.example.ui.theme.AquaMint
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LikeGreen
import com.example.ui.theme.SkipCrimson
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmSunset
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CardsScreen(
    viewModel: CardsViewModel,
    onOpenProfile: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidian)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_wasl_emblem_1796223682025),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.deck.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = "${uiState.deck.size} بالقرب منك",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftLavender,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    OrbitLoadingView()
                }
            }
            uiState.deck.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Rounded.Explore,
                    title = stringResource(R.string.cards_empty_title),
                    subtitle = stringResource(R.string.cards_empty_subtitle),
                    actionLabel = stringResource(R.string.cards_reload_action),
                    actionTestTag = "reload_cards_button",
                    onAction = viewModel::resetDeck
                )
            }
            else -> {
                val topUser = uiState.deck.first()
                val nextUser = uiState.deck.getOrNull(1)

                key(topUser.id) {
                    SwipeCardDeckHost(
                        topUser = topUser,
                        nextUser = nextUser,
                        onSwiped = { liked -> viewModel.swipeCard(topUser, liked) },
                        onOpenProfile = { onOpenProfile(topUser.id) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                    )
                }
            }
        }
    }

    val matched = uiState.matchedUser
    if (matched != null) {
        MatchDialog(
            currentUserPhoto = uiState.currentUserPhoto,
            matchedUser = matched,
            onStartChat = {
                viewModel.startChatWithMatchedUser(matched, onOpenChat)
            },
            onKeepSwiping = viewModel::dismissMatch
        )
    }
}

@Composable
private fun SwipeCardDeckHost(
    topUser: UserProfile,
    nextUser: UserProfile?,
    onSwiped: (liked: Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 120.dp.toPx() }
    val flingDistancePx = with(density) { 540.dp.toPx() }

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var photoIndex by remember { mutableIntStateOf(0) }
    var isFlinging by remember { mutableIntStateOf(0) }

    val dragProgress = (abs(offsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)
    val likeStampAlpha = (offsetX.value / swipeThresholdPx).coerceIn(0f, 1f)
    val skipStampAlpha = (-offsetX.value / swipeThresholdPx).coerceIn(0f, 1f)

    fun triggerAnimatedSwipe(liked: Boolean) {
        if (isFlinging != 0) return
        isFlinging = 1
        scope.launch {
            val targetX = if (liked) flingDistancePx else -flingDistancePx
            offsetX.animateTo(targetX, animationSpec = tween(durationMillis = 260))
            onSwiped(liked)
        }
    }

    Column(
        modifier = modifier.padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Card stack container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            // Next card peeking behind
            if (nextUser != null) {
                val underScale = 0.94f + (0.06f * dragProgress)
                val underAlpha = 0.65f + (0.35f * dragProgress)
                ProfileSwipeCard(
                    user = nextUser,
                    photoIndex = 0,
                    likeAlpha = 0f,
                    skipAlpha = 0f,
                    onNextPhoto = {},
                    onPreviousPhoto = {},
                    onOpenProfile = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(underScale)
                        .alpha(underAlpha)
                )
            }

            // Active draggable top card
            val rotationDeg = (offsetX.value / 28f).coerceIn(-16f, 16f)
            ProfileSwipeCard(
                user = topUser,
                photoIndex = photoIndex,
                likeAlpha = likeStampAlpha,
                skipAlpha = skipStampAlpha,
                onNextPhoto = {
                    if (topUser.photos.size > 1) {
                        photoIndex = (photoIndex + 1) % topUser.photos.size
                    }
                },
                onPreviousPhoto = {
                    if (topUser.photos.size > 1) {
                        photoIndex = if (photoIndex - 1 < 0) topUser.photos.lastIndex else photoIndex - 1
                    }
                },
                onOpenProfile = onOpenProfile,
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .graphicsLayer { rotationZ = rotationDeg }
                    .pointerInput(topUser.id) {
                        detectDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > swipeThresholdPx -> triggerAnimatedSwipe(true)
                                        offsetX.value < -swipeThresholdPx -> triggerAnimatedSwipe(false)
                                        else -> {
                                            launch {
                                                offsetX.animateTo(
                                                    0f,
                                                    spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                            launch {
                                                offsetY.animateTo(
                                                    0f,
                                                    spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    launch { offsetX.animateTo(0f) }
                                    launch { offsetY.animateTo(0f) }
                                }
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo((offsetY.value + dragAmount.y * 0.45f).coerceIn(-120f, 120f))
                            }
                        }
                    }
                    .testTag("active_profile_card")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons Row (Like / Info / Skip)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Like button (right side in RTL = first item)
            ActionCircleButton(
                icon = Icons.Rounded.Favorite,
                contentDescription = stringResource(R.string.cards_like_stamp),
                tint = LikeGreen,
                borderColor = LikeGreen.copy(alpha = 0.55f),
                size = 64.dp,
                iconSize = 30.dp,
                onClick = { triggerAnimatedSwipe(true) },
                testTag = "card_like_button"
            )

            // Open Profile info button
            ActionCircleButton(
                icon = Icons.Rounded.Info,
                contentDescription = "عرض الملف الشخصي",
                tint = SoftLavender,
                borderColor = ElectricPurple.copy(alpha = 0.55f),
                size = 50.dp,
                iconSize = 24.dp,
                onClick = onOpenProfile,
                testTag = "card_info_button"
            )

            // Skip button
            ActionCircleButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cards_skip_stamp),
                tint = SkipCrimson,
                borderColor = SkipCrimson.copy(alpha = 0.55f),
                size = 64.dp,
                iconSize = 30.dp,
                onClick = { triggerAnimatedSwipe(false) },
                testTag = "card_skip_button"
            )
        }
    }
}

@Composable
private fun ProfileSwipeCard(
    user: UserProfile,
    photoIndex: Int,
    likeAlpha: Float,
    skipAlpha: Float,
    onNextPhoto: () -> Unit,
    onPreviousPhoto: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePhoto = user.photos.getOrElse(photoIndex) { user.primaryPhoto }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Photo Layer
            AppPhoto(
                photoRef = activePhoto,
                contentDescription = user.name,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(user.id, user.photos.size) {
                        detectTapGestures { offset ->
                            if (offset.x < size.width * 0.45f) {
                                onNextPhoto()
                            } else {
                                onPreviousPhoto()
                            }
                        }
                    }
            )

            // Top story-style progress bars for cycling photos
            if (user.photos.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    user.photos.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (index == photoIndex) Color.White
                                    else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            // LIKE overlay stamp (visible when swiping right)
            if (likeAlpha > 0.05f) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LikeGreen.copy(alpha = 0.22f),
                    border = BorderStroke(2.5.dp, AquaMint),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 42.dp, start = 20.dp)
                        .rotate(12f)
                        .alpha(likeAlpha)
                ) {
                    Text(
                        text = stringResource(R.string.cards_like_stamp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AquaMint,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // SKIP overlay stamp (visible when swiping left)
            if (skipAlpha > 0.05f) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkipCrimson.copy(alpha = 0.22f),
                    border = BorderStroke(2.5.dp, SkipCrimson),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 42.dp, end = 20.dp)
                        .rotate(-12f)
                        .alpha(skipAlpha)
                ) {
                    Text(
                        text = stringResource(R.string.cards_skip_stamp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SkipCrimson,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom gradient info panel (tap to open full profile)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .clickable(onClick = onOpenProfile)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${user.name}، ${user.age}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (user.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(LikeGreen)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = WarmSunset,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${user.city} • على بُعد ${user.distanceKm} كم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                if (user.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = user.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    borderColor: Color,
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = DarkSurface,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(size)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

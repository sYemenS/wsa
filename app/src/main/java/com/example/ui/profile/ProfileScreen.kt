package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Gender
import com.example.ui.components.AppPhoto
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.OrbitLoadingView
import com.example.ui.components.ReportUserDialog
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LikeGreen
import com.example.ui.theme.SkipCrimson
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmSunset

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    showChatFab: Boolean,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val reportSubmittedText = stringResource(R.string.report_submitted_msg)
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.reportSubmitted) {
        if (uiState.reportSubmitted) {
            snackbarHostState.showSnackbar(reportSubmittedText)
            viewModel.clearReportNotice()
        }
    }

    LaunchedEffect(uiState.unmatchedDone) {
        if (uiState.unmatchedDone) {
            onBack()
        }
    }

    val user = uiState.user

    Scaffold(
        containerColor = DeepObsidian,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showChatFab && user != null && uiState.isMatched) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.startChat(onOpenChat) },
                    containerColor = VibrantOrange,
                    contentColor = Color.White,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubble,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.match_start_chat),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag("profile_start_chat_fab")
                )
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading || user == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    OrbitLoadingView()
                }
            }
            else -> {
                val photos = user.photos.ifEmpty { listOf("") }
                val pagerState = rememberPagerState(pageCount = { photos.size })

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = if (showChatFab) 96.dp else 32.dp)
                ) {
                    // Hero Photo Pager
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(440.dp)
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            AppPhoto(
                                photoRef = photos[page],
                                contentDescription = user.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Top overlay controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.52f))
                                    .testTag("profile_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.reg_btn_back),
                                    tint = Color.White
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.52f))
                                        .testTag("profile_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "خيارات",
                                        tint = Color.White
                                    )
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    containerColor = DarkSurface
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_report)) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.Flag,
                                                contentDescription = null,
                                                tint = WarmSunset
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.setReportDialogVisible(true)
                                        }
                                    )
                                    if (uiState.isMatched) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    stringResource(R.string.action_unmatch),
                                                    color = SkipCrimson
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Rounded.HeartBroken,
                                                    contentDescription = null,
                                                    tint = SkipCrimson
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                viewModel.setUnmatchDialogVisible(true)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom gradient + dot indicators
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, DeepObsidian)
                                    )
                                )
                        )

                        if (photos.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                photos.indices.forEach { index ->
                                    val selected = pagerState.currentPage == index
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(if (selected) 24.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) VibrantOrange
                                                else Color.White.copy(alpha = 0.45f)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Profile Info Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${user.name}، ${user.age}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            if (user.isOnline) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = LikeGreen.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, LikeGreen.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = stringResource(R.string.chat_online),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LikeGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DarkSurface,
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = WarmSunset,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${user.city} • ${user.distanceKm} كم",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DarkSurface,
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Text(
                                    text = if (user.gender == Gender.FEMALE) {
                                        stringResource(R.string.gender_female)
                                    } else {
                                        stringResource(R.string.gender_male)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SoftLavender,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = stringResource(R.string.profile_about_header),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ElectricPurple,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = user.bio.ifBlank { stringResource(R.string.profile_no_bio) },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showReportDialog && user != null) {
        ReportUserDialog(
            userName = user.name,
            onDismiss = { viewModel.setReportDialogVisible(false) },
            onSubmit = viewModel::submitReport
        )
    }

    if (uiState.showUnmatchDialog && user != null) {
        ConfirmActionDialog(
            title = "${stringResource(R.string.action_unmatch)}؟",
            message = "سيتم إلغاء التطابق وحذف المحادثة مع ${user.name}.",
            confirmText = stringResource(R.string.action_unmatch),
            onDismiss = { viewModel.setUnmatchDialogVisible(false) },
            onConfirm = viewModel::confirmUnmatch
        )
    }
}

package com.recipic.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.R
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

data class RecipicTabItem(
    val route: String,
    val label: String,
    val icon: RecipicIconName,
)

@Composable
fun RecipicBrandTopBar(
    modifier: Modifier = Modifier,
    avatarUri: String? = null,
    showAvatar: Boolean = false,
    onAvatarClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding()
            .height(RecipicMetrics.topBarHeight)
            .padding(horizontal = RecipicSpacing.toolbarHorizontal),
    ) {
        BrandIdentity()
        when {
            trailing != null -> trailing()
            showAvatar -> {
                val avatarModifier = Modifier
                    .size(RecipicMetrics.avatarSmall)
                    .clip(CircleShape)
                    .background(colors.tint)
                    .then(
                        if (onAvatarClick != null) {
                            Modifier.clickable(role = Role.Button, onClick = onAvatarClick)
                        } else {
                            Modifier
                        }
                    )
                if (!avatarUri.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = R.drawable.avatar),
                        placeholder = painterResource(id = R.drawable.avatar),
                        modifier = avatarModifier,
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.avatar),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = avatarModifier,
                    )
                }
            }
        }
    }
}

@Composable
fun RecipicTabTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showLogoRight: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding()
            .height(RecipicMetrics.topBarHeight)
            .padding(horizontal = RecipicSpacing.toolbarHorizontal),
    ) {
        Text(
            text = title,
            style = RecipicTheme.typography.topBarTitle,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when {
            trailing != null -> trailing()
            showLogoRight -> RecipicLogo(size = 32.dp)
        }
    }
}

@Composable
fun RecipicInnerTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showLogoRight: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = RecipicTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding()
            .height(RecipicMetrics.topBarHeight)
            .padding(horizontal = RecipicSpacing.toolbarHorizontal),
    ) {
        RecipicIconButton(
            icon = RecipicIconName.Back,
            contentDescription = "Back",
            onClick = onBack,
        )
        Text(
            text = title,
            style = RecipicTheme.typography.topBarTitle,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when {
            trailing != null -> trailing()
            showLogoRight -> RecipicLogo(size = 28.dp)
        }
    }
}

/**
 * Exact Figma 5-tab floating bottom navigation bar (node 2:21):
 * Active tab displays warm-tint rounded pill around the icon + accent label beneath it.
 */
@Composable
fun RecipicFloatingTabBar(
    tabs: List<RecipicTabItem>,
    selectedRoute: String,
    onSelect: (RecipicTabItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    val barShape = RoundedCornerShape(RecipicRadius.navBar)
    val pillShape = RoundedCornerShape(RecipicRadius.navPill)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .navigationBarsPadding()
            .padding(horizontal = RecipicSpacing.toolbarHorizontal, vertical = RecipicSpacing.sm),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.navItemGap),
            modifier = Modifier
                .fillMaxWidth()
                .clip(barShape)
                .background(colors.card)
                .border(1.dp, colors.line, barShape)
                .padding(RecipicSpacing.navPadding),
        ) {
            tabs.forEach { tab ->
                val isSelected = tab.route == selectedRoute
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = RecipicMetrics.navItemMinHeight)
                        .clip(pillShape)
                        .clickable(role = Role.Tab) { onSelect(tab) }
                        .padding(vertical = 2.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(pillShape)
                            .background(if (isSelected) colors.tint else Color.Transparent)
                            .padding(
                                horizontal = RecipicSpacing.navPillPaddingX,
                                vertical = RecipicSpacing.navPillPaddingY,
                            ),
                    ) {
                        RecipicIcon(
                            name = tab.icon,
                            size = RecipicMetrics.navIconSize,
                            tint = if (isSelected) colors.accent else colors.muted,
                            contentDescription = tab.label,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = RecipicTheme.typography.navLabel,
                        color = if (isSelected) colors.accent else colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun RecipicScreenShell(
    topBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    keyboardAware: Boolean = false,
    contentGap: Dp = RecipicSpacing.sectionGap,
    bottomControls: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = RecipicTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .then(if (keyboardAware) Modifier.imePadding() else Modifier),
    ) {
        topBar()
        Column(
            verticalArrangement = Arrangement.spacedBy(contentGap),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (bottomControls == null) Modifier.navigationBarsPadding() else Modifier)
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(
                    horizontal = RecipicSpacing.screenHorizontal,
                    vertical = RecipicSpacing.md,
                ),
            content = content,
        )
        if (bottomControls != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bg)
                    .navigationBarsPadding()
                    .padding(
                        horizontal = RecipicSpacing.screenHorizontal,
                        vertical = RecipicSpacing.md,
                    ),
                content = bottomControls,
            )
        }
    }
}

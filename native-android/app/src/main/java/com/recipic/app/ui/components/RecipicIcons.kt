package com.recipic.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

enum class RecipicIconName {
    Home,
    Camera,
    Chat,
    Book,
    User,
    Search,
    Scan,
    Chevron,
    Back,
    Heart,
    Clock,
    Spark,
    Alert,
    More,
    Play,
    Rotate,
    Plus,
    Minus,
    Check,
    Close,
    Flash,
    Image,
    Moon,
    Settings,
    Send,
}

private data class IconSpec(
    val viewport: Float,
    val pathData: String,
    val filled: Boolean = false,
    val strokeWidth: Float = 1.8f,
)

/**
 * Exact vector paths exported from Figma file RECIPIC-APP.
 */
private val FigmaIconSpecs: Map<RecipicIconName, IconSpec> = mapOf(
    RecipicIconName.Home to IconSpec(
        19f,
        "M2.375 7.91667L9.5 2.375L16.625 7.91667V15.0417C16.625 15.4616 16.4582 15.8643 16.1613 16.1613C15.8643 16.4582 15.4616 16.625 15.0417 16.625H11.875V11.875H7.125V16.625H3.95833C3.53841 16.625 3.13568 16.4582 2.83875 16.1613C2.54181 15.8643 2.375 15.4616 2.375 15.0417V7.91667Z",
    ),
    RecipicIconName.Camera to IconSpec(
        19f,
        "M2.375 6.33333C2.375 5.91341 2.54181 5.51068 2.83875 5.21375C3.13568 4.91682 3.53841 4.75 3.95833 4.75H6.33333L7.91667 3.16667H11.0833L12.6667 4.75H15.0417C15.4616 4.75 15.8643 4.91682 16.1613 5.21375C16.4582 5.51068 16.625 5.91341 16.625 6.33333V14.25C16.625 14.6699 16.4582 15.0727 16.1613 15.3696C15.8643 15.6665 15.4616 15.8333 15.0417 15.8333H3.95833C3.53841 15.8333 3.13568 15.6665 2.83875 15.3696C2.54181 15.0727 2.375 14.6699 2.375 14.25V6.33333ZM12.6667 10.2917C12.6667 9.45181 12.333 8.64636 11.7392 8.0525C11.1453 7.45863 10.3399 7.125 9.5 7.125C8.66015 7.125 7.85469 7.45863 7.26083 8.0525C6.66696 8.64636 6.33333 9.45181 6.33333 10.2917C6.33333 11.1315 6.66696 11.937 7.26083 12.5308C7.85469 13.1247 8.66015 13.4583 9.5 13.4583C10.3399 13.4583 11.1453 13.1247 11.7392 12.5308C12.333 11.937 12.6667 11.1315 12.6667 10.2917Z",
    ),
    RecipicIconName.Chat to IconSpec(
        19f,
        "M9.5 6.33333V12.6667M6.33333 9.5H12.6667M15.8333 9.5C15.8333 11.1797 15.1661 12.7906 13.9783 13.9783C12.7906 15.1661 11.1797 15.8333 9.5 15.8333H3.16667L4.75 12.6667C4.06235 11.8598 3.58826 10.8932 3.37119 9.85546C3.15412 8.81775 3.20101 7.74216 3.50758 6.72729C3.81415 5.71242 4.37057 4.79074 5.12585 4.04676C5.88112 3.30278 6.81107 2.76029 7.83044 2.46905C8.84981 2.1778 9.92599 2.1471 10.9603 2.37977C11.9946 2.61244 12.954 3.10104 13.7504 3.80076C14.5469 4.50049 15.1549 5.38895 15.5189 6.38469C15.8828 7.38044 15.9909 8.45161 15.8333 9.5Z",
    ),
    RecipicIconName.Book to IconSpec(
        19f,
        "M9.5 15.8333C11.875 14.25 13.4583 14.25 15.8333 15.0417V3.95833C13.4583 3.16667 11.875 3.16667 9.5 4.75C7.125 3.16667 5.54167 3.16667 3.16667 3.95833V15.0417C5.54167 14.25 7.125 14.25 9.5 15.8333ZM9.5 4.75V15.8333",
    ),
    RecipicIconName.User to IconSpec(
        19f,
        "M3.16667 16.625V15.0417C3.16667 13.9919 3.5837 12.985 4.32604 12.2427C5.06837 11.5004 6.07518 11.0833 7.125 11.0833H11.875C12.9248 11.0833 13.9316 11.5004 14.674 12.2427C15.4163 12.985 15.8333 13.9919 15.8333 15.0417V16.625M12.6667 6.33333C12.6667 5.49348 12.333 4.68803 11.7392 4.09416C11.1453 3.5003 10.3399 3.16667 9.5 3.16667C8.66015 3.16667 7.85469 3.5003 7.26083 4.09416C6.66696 4.68803 6.33333 5.49348 6.33333 6.33333C6.33333 7.17319 6.66696 7.97864 7.26083 8.5725C7.85469 9.16637 8.66015 9.5 9.5 9.5C10.3399 9.5 11.1453 9.16637 11.7392 8.5725C12.333 7.97864 12.6667 7.17319 12.6667 6.33333Z",
    ),
    RecipicIconName.Search to IconSpec(
        18f,
        "M11.25 11.25L15 15M12 7.5C12 6.30653 11.5259 5.16193 10.682 4.31802C9.83807 3.47411 8.69347 3 7.5 3C6.30653 3 5.16193 3.47411 4.31802 4.31802C3.47411 5.16193 3 6.30653 3 7.5C3 8.69347 3.47411 9.83807 4.31802 10.682C5.16193 11.5259 6.30653 12 7.5 12C8.69347 12 9.83807 11.5259 10.682 10.682C11.5259 9.83807 12 8.69347 12 7.5Z",
    ),
    RecipicIconName.Scan to IconSpec(
        19f,
        "M6.33333 2.375H2.375V6.33333M12.6667 2.375H16.625V6.33333M2.375 12.6667V16.625H6.33333M16.625 12.6667V16.625H12.6667M5.54167 9.5H13.4583",
    ),
    RecipicIconName.Chevron to IconSpec(16f, "M6 4L10 8L6 12"),
    RecipicIconName.Back to IconSpec(18f, "M14.25 9H3.75M9 14.25L3.75 9L9 3.75"),
    RecipicIconName.Heart to IconSpec(
        18f,
        "M9 15.75L3 9.75C-1.5 5.25 5.25 0.75 9 5.25C12.75 0.75 19.5 5.25 15 9.75L9 15.75Z",
    ),
    RecipicIconName.Clock to IconSpec(
        17f,
        "M8.5 4.25V8.5L11.3333 9.91667M15.5833 8.5C15.5833 6.62138 14.8371 4.81971 13.5087 3.49133C12.1803 2.16294 10.3786 1.41667 8.5 1.41667C6.62138 1.41667 4.81971 2.16294 3.49133 3.49133C2.16294 4.81971 1.41667 6.62138 1.41667 8.5C1.41667 10.3786 2.16294 12.1803 3.49133 13.5087C4.81971 14.8371 6.62138 15.5833 8.5 15.5833C10.3786 15.5833 12.1803 14.8371 13.5087 13.5087C14.8371 12.1803 15.5833 10.3786 15.5833 8.5Z",
    ),
    RecipicIconName.Spark to IconSpec(
        25f,
        "M12.5 2.08333C13.5417 8.33333 16.6667 11.4583 22.9167 12.5C16.6667 13.5417 13.5417 16.6667 12.5 22.9167C11.4583 16.6667 8.33333 13.5417 2.08333 12.5C8.33333 11.4583 11.4583 8.33333 12.5 2.08333Z",
    ),
    RecipicIconName.Alert to IconSpec(
        34f,
        "M17 12.75V18.4167M17 22.6667H17.0142M15.5833 5.66667L2.83333 26.9167H31.1667L18.4167 5.66667H15.5833Z",
        strokeWidth = 2.6f,
    ),
    RecipicIconName.More to IconSpec(
        18f,
        "M3.75 9H3.7575M9.0075 9H9.015M14.265 9H14.2725",
        strokeWidth = 2.6f,
    ),
    RecipicIconName.Play to IconSpec(19f, "M6.33333 3.95833L15.8333 9.5L6.33333 15.0417V3.95833Z"),
    RecipicIconName.Rotate to IconSpec(
        22f,
        "M18.3333 7.33333C17.5262 5.93529 16.2803 4.84266 14.7888 4.22488C13.2974 3.60711 11.6438 3.49873 10.0845 3.91654C8.52516 4.33436 7.14729 5.25503 6.16456 6.53575C5.18182 7.81647 4.64915 9.38568 4.64915 11C4.64915 12.6143 5.18182 14.1835 6.16456 15.4642C7.14729 16.745 8.52516 17.6656 10.0845 18.0835C11.6438 18.5013 13.2974 18.3929 14.7888 17.7751C16.2803 17.1573 17.5262 16.0647 18.3333 14.6667M13.75 7.33333H18.3333V2.75",
    ),
    RecipicIconName.Plus to IconSpec(14f, "M2.91667 7H11.0833M7 2.91667V11.0833", strokeWidth = 2.0f),
    RecipicIconName.Minus to IconSpec(20f, "M4.16667 10H15.8333"),
    RecipicIconName.Check to IconSpec(14f, "M2.91667 7L5.25 9.33333L11.0833 3.5", strokeWidth = 2.2f),
    RecipicIconName.Close to IconSpec(21f, "M5.25 5.25L15.75 15.75M15.75 5.25L5.25 15.75"),
    RecipicIconName.Flash to IconSpec(21f, "M11.375 1.75L4.375 12.25H9.625L8.75 19.25L16.625 8.75H10.5L11.375 1.75Z"),
    RecipicIconName.Image to IconSpec(
        22f,
        "M3.66667 16.5L8.25 11L11.9167 14.6667L14.6667 11L19.25 16.5M7.33333 7.33333H7.3425M2.75 3.66667H19.25V18.3333H2.75V3.66667Z",
    ),
    RecipicIconName.Moon to IconSpec(
        19f,
        "M15.8333 11.875C14.6205 12.6176 13.193 12.9303 11.7807 12.7628C10.3685 12.5954 9.0537 11.9575 8.0481 10.9519C7.0425 9.9463 6.40462 8.63152 6.23717 7.21928C6.06972 5.80704 6.38245 4.37954 7.125 3.16667C5.9137 3.48662 4.80817 4.12032 3.91992 5.00385C3.03166 5.88738 2.39208 6.9895 2.06567 8.19908C1.73925 9.40866 1.73755 10.6829 2.06074 11.8934C2.38392 13.1038 3.02056 14.2076 3.90646 15.0935C4.79236 15.9794 5.89619 16.6161 7.10663 16.9393C8.31708 17.2624 9.59134 17.2607 10.8009 16.9343C12.0105 16.6079 13.1126 15.9683 13.9962 15.0801C14.8797 14.1918 15.5134 13.0863 15.8333 11.875Z",
    ),
    RecipicIconName.Settings to IconSpec(
        19f,
        "M2.375 5.54167H16.625M2.375 13.4583H16.625M6.33333 3.95833V7.125M12.6667 11.875V15.0417",
    ),
    RecipicIconName.Send to IconSpec(
        26f,
        "M0 9.55203L0.373316 8.59234L1.11963 8.02405L23.6189 0.133235L24.5786 0.0267105L25.1117 0.221846L26 1.34147L25.6982 2.94094L18.2339 24.2671L17.7541 25.3335L16.9011 25.9381L15.9414 25.9733L15.2301 25.5467L14.8399 25.0136L10.6099 15.4881L1.11963 11.2582L0.266631 10.5117L0 9.55203ZM2.57738 9.65871L23.7788 2.30115L16.368 23.4674L12.5293 14.8835L16.5812 10.8316L16.6527 10.1918L16.4745 9.76523L15.8347 9.374L14.9817 9.62352L11.143 13.4622L2.57738 9.65871Z",
        filled = true,
    ),
)

@Composable
fun RecipicIcon(
    name: RecipicIconName,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = RecipicTheme.colors.ink,
    filled: Boolean = false,
    contentDescription: String? = null,
) {
    val spec = FigmaIconSpecs.getValue(name)
    val shouldFill = filled || spec.filled
    val vector = remember(name, tint, shouldFill) {
        val nodes = PathParser().parsePathString(spec.pathData).toNodes()
        ImageVector.Builder(
            name = name.name,
            defaultWidth = size,
            defaultHeight = size,
            viewportWidth = spec.viewport,
            viewportHeight = spec.viewport,
        ).apply {
            addPath(
                pathData = nodes,
                fill = if (shouldFill) SolidColor(tint) else null,
                stroke = if (shouldFill) null else SolidColor(tint),
                strokeLineWidth = spec.strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }

    Image(
        imageVector = vector,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
    )
}

/**
 * Official Recipic P-lens logo symbol (exact paths from assets/logo/recipic-symbol.svg).
 * Adapts stem and ring ink between Light and Dark themes while preserving brand orange (#F24E0F).
 */
@Composable
fun RecipicLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    inkColor: Color = RecipicTheme.colors.ink,
    orangeColor: Color = RecipicTheme.colors.orange,
    glintColor: Color = RecipicTheme.colors.paper,
) {
    val vector = remember(inkColor, orangeColor, glintColor) {
        ImageVector.Builder(
            name = "RecipicSymbol",
            defaultWidth = 32.dp,
            defaultHeight = 32.dp,
            viewportWidth = 32f,
            viewportHeight = 32f,
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M10.6667 8.53333C10.6667 7.06057 9.47276 5.86667 8 5.86667C6.52724 5.86667 5.33333 7.06057 5.33333 8.53333V25.6C5.33333 27.0728 6.52724 28.2667 8 28.2667C9.47276 28.2667 10.6667 27.0728 10.6667 25.6V8.53333Z"
                ).toNodes(),
                fill = SolidColor(inkColor),
            )
            addPath(
                pathData = PathParser().parsePathString(
                    "M26.1333 15.4667C26.1333 19.5904 22.7904 22.9333 18.6667 22.9333C14.5429 22.9333 11.2 19.5904 11.2 15.4667C11.2 11.3429 14.5429 8 18.6667 8C22.7904 8 26.1333 11.3429 26.1333 15.4667Z"
                ).toNodes(),
                stroke = SolidColor(inkColor),
                strokeLineWidth = 4.26667f,
            )
            addPath(
                pathData = PathParser().parsePathString(
                    "M18.6667 19.2C20.7285 19.2 22.4 17.5285 22.4 15.4667C22.4 13.4048 20.7285 11.7333 18.6667 11.7333C16.6048 11.7333 14.9333 13.4048 14.9333 15.4667C14.9333 17.5285 16.6048 19.2 18.6667 19.2Z"
                ).toNodes(),
                fill = SolidColor(orangeColor),
            )
            addPath(
                pathData = PathParser().parsePathString(
                    "M17.3333 15.4667C18.0697 15.4667 18.6667 14.8697 18.6667 14.1333C18.6667 13.397 18.0697 12.8 17.3333 12.8C16.597 12.8 16 13.397 16 14.1333C16 14.8697 16.597 15.4667 17.3333 15.4667Z"
                ).toNodes(),
                fill = SolidColor(glintColor),
            )
            addPath(
                pathData = PathParser().parsePathString(
                    "M27.2 7.2C28.2309 7.2 29.0667 6.36426 29.0667 5.33333C29.0667 4.3024 28.2309 3.46667 27.2 3.46667C26.1691 3.46667 25.3333 4.3024 25.3333 5.33333C25.3333 6.36426 26.1691 7.2 27.2 7.2Z"
                ).toNodes(),
                fill = SolidColor(orangeColor),
            )
        }.build()
    }

    Image(
        imageVector = vector,
        contentDescription = "Recipic logo",
        modifier = modifier.size(size),
    )
}

@Composable
fun BrandIdentity(
    modifier: Modifier = Modifier,
    logoSize: Dp = 28.dp,
) {
    val colors = RecipicTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
    ) {
        RecipicLogo(size = logoSize)
        Text(
            text = "Recipic",
            style = RecipicTheme.typography.wordmark,
            color = colors.ink,
        )
    }
}

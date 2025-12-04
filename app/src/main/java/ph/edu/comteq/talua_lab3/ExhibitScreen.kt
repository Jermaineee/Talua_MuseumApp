package ph.edu.comteq.talua_lab3

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlin.math.abs

data class ArtworkInfo(val title: String, val years: String, val bornAt: String, val comment: String)

private fun loadArtworks(context: Context): List<ArtworkInfo> {
    return try {
        val json = context.assets.open("artworks.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ArtworkInfo(
                        title = obj.getString("title"),
                        years = obj.getString("years"),
                        bornAt = obj.getString("born_at"),
                        comment = obj.getString("comment")
                    )
                )
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("ExhibitScreen", "Failed to load artworks from JSON", e)
        emptyList()
    }
}

private fun artworkImageForIndex(index: Int): Int {
    return when (index) {
        0 -> R.drawable.mona_lisa
        1 -> R.drawable.lady_ermine
        2 -> R.drawable.litta_madonna
        else -> R.drawable.lady_ermine
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ExhibitScreen(artworkIndex: Int, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val artworks = remember { loadArtworks(context) }
    val pageCount = if (artworks.isEmpty()) 1 else artworks.size
    val pagerState = rememberPagerState(
        initialPage = artworkIndex.coerceIn(0, pageCount - 1)
    ) { pageCount }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF202020)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) { page ->
                val rawOffset = (page - pagerState.currentPage) + pagerState.currentPageOffsetFraction
                val pageOffset = rawOffset.coerceIn(-1f, 1f)
                val imageResource = artworkImageForIndex(page)

                Box(
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .fillMaxSize()
                        .graphicsLayer {
                            val norm = abs(pageOffset).coerceIn(0f, 1f)
                            translationY = 80f * norm - 90f * (1f - norm)

                            val emphasis = 1f - norm
                            val scale = 1f + 0.06f * emphasis
                            scaleX = scale
                            scaleY = scale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    PetalArtworkLayout(
                        imageRes = imageResource,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            AnimatedContent(
                targetState = pagerState.currentPage,
                label = "artworkTextTransition",
                transitionSpec = {
                    (slideInVertically { height -> height / 2 } + fadeIn()) togetherWith
                            (slideOutVertically { height -> -height / 2 } + fadeOut())
                }
            ) { page ->
                val currentArtwork: ArtworkInfo? =
                    if (artworks.isNotEmpty() && page in artworks.indices) {
                        artworks[page]
                    } else null
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.85f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFC69A18)),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = currentArtwork?.title ?: "",
                                    fontSize = 20.sp,
                                    fontFamily = playfairdisplayregular,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (currentArtwork != null) {
                                        "${currentArtwork.years}, ${currentArtwork.bornAt}"
                                    } else {
                                        ""
                                    },
                                    fontSize = 13.sp,
                                    fontFamily = optima
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                color = Color(0xFF1F1F1F),
                                shape = RoundedCornerShape(40.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("↗", color = Color.White, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.quote),
                            contentDescription = "Quote icon",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = currentArtwork?.comment ?: "",
                            color = Color(0xFFEAEAEA),
                            fontSize = 14.sp,
                            fontFamily = optima,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            TextButton(
                onClick = {
                    scope.launch {
                        if (artworks.isNotEmpty() && artworkIndex in artworks.indices) {
                            pagerState.animateScrollToPage(artworkIndex)
                        }
                        onBackClick()
                    }
                }
            ) {
                Text("Back to artists", color = Color(0xFFEAEAEA))
            }
        }
    }
}

@Composable
private fun PetalArtworkLayout(
    imageRes: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val strokeWidth = size.minDimension * 0.045f
            val radius = (size.minDimension - strokeWidth) / 2f
            val petalColor = Color(0xFF303030)
            val topLeft = Offset(
                x = center.x - radius,
                y = center.y - radius
            )
            val petalAngles = listOf(-60f, 0f, 60f, 120f)

            petalAngles.forEach { angle ->
                drawArc(
                    color = petalColor,
                    startAngle = angle - 45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth),
                    topLeft = topLeft,
                    size = Size(radius * 2f, radius * 2f)
                )
            }
        }

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(0.75f)
                .clip(
                    RoundedCornerShape(
                        topStart = 120.dp,
                        topEnd = 120.dp,
                        bottomStart = 48.dp,
                        bottomEnd = 48.dp
                    )
                ),
            contentScale = ContentScale.Crop
        )
    }
}
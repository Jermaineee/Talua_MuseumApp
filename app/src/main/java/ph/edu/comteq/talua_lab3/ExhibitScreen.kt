package ph.edu.comteq.talua_lab3

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import org.json.JSONArray

data class ArtworkInfo(val title: String, val years: String, val bornAt: String, val comment: String)

private fun loadArtwork(context: Context, artworkIndex: Int): ArtworkInfo? {
    return try {
        val json = context.assets.open("artworks.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        if (artworkIndex in 0 until arr.length()) {
            val obj = arr.getJSONObject(artworkIndex)
            ArtworkInfo(
                title = obj.getString("title"),
                years = obj.getString("years"),
                bornAt = obj.getString("born_at"),
                comment = obj.getString("comment")
            )
        } else null
    } catch (e: Exception) {
        // Log the error for debugging purposes
        android.util.Log.e("ExhibitScreen", "Failed to load artwork at index $artworkIndex", e)
        null
    }
}

@Composable
fun ExhibitScreen(artworkIndex: Int, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val artwork = remember(artworkIndex) { loadArtwork(context, artworkIndex) }
    val imageResource = when (artworkIndex) {
        0 -> R.drawable.mona_lisa
        1 -> R.drawable.lady_ermine
        2 -> R.drawable.litta_madonna
        else -> R.drawable.lady_ermine
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF202020))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(24.dp))

        Image(
            painter = painterResource(id = imageResource),
            contentDescription = "Artwork: ${artwork?.title ?: "Unknown artwork"}",
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(0.75f)
                .clip(RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(20.dp))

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
                        text = artwork?.title ?: "",
                        fontSize = 20.sp,
                        fontFamily = playfairdisplayregular,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${artwork?.years ?: ""}, ${artwork?.bornAt ?: ""}",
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
                text = artwork?.comment ?: "",
                color = Color(0xFFEAEAEA),
                fontSize = 14.sp,
                fontFamily = optima,
                lineHeight = 20.sp
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}
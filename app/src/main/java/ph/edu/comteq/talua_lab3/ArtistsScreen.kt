package ph.edu.comteq.talua_lab3

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ArtistsScreen(onExhibitClick: (Int) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            var selectedTab by remember { mutableIntStateOf(0) }
            var searchText by remember { mutableStateOf("") }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Explore the art of",
                color = Color(0xFF1F1F1F),
                fontSize = 18.sp,
                fontFamily = playfairdisplayregular,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = "Renaissance",
                color = Color(0xFFCB9A18),
                fontSize = 32.sp,
                fontFamily = playfairdisplayregular,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                placeholder = { Text("Type to search…", color = Color(0xFF7F7F7F), fontSize = 14.sp) },
                shape = RoundedCornerShape(6.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF7A7A7A),
                    unfocusedBorderColor = Color(0xFF9C9C9C),
                    focusedContainerColor = Color(0xFFEDE6D4),
                    unfocusedContainerColor = Color(0xFFEDE6D4),
                    cursorColor = Color(0xFF3A3A3A)
                ),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                trailingIcon = {
                    IconButton(
                        onClick = { /* TODO: Implement scan functionality */ }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_scan),
                            contentDescription = "Scan",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color.Black,
                divider = { HorizontalDivider(color = Color(0xFF7A7A7A)) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Artists", fontSize = 14.sp) },
                    selectedContentColor = Color(0xFFCB9A18),
                    unselectedContentColor = Color(0xFF9A9A9A)
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Artworks", fontSize = 14.sp) },
                    selectedContentColor = Color(0xFFCB9A18),
                    unselectedContentColor = Color(0xFF9A9A9A)
                )
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                val artists = listOf(
                    Triple(R.drawable.leonardo_da_vinci, "Leonardo da Vinci", "1452 - 1519"),
                    Triple(R.drawable.michelangelo, "Michelangelo", "1475 - 1564"),
                    Triple(R.drawable.gustav_klimt, "Gustav Klimt", "1862 - 1918")
                )
                
                val filteredArtists = if (searchText.isBlank()) {
                    artists
                } else {
                    artists.filter { (_, name, _) ->
                        name.contains(searchText, ignoreCase = true)
                    }
                }
                
                filteredArtists.forEach { (avatar, name, years) ->
                    val artworks = when (name) {
                        "Leonardo da Vinci" -> listOf(
                            R.drawable.mona_lisa to 0,
                            R.drawable.lady_ermine to 1,
                            R.drawable.litta_madonna to 2
                        )
                        "Michelangelo" -> listOf(
                            R.drawable.david to 3,
                            R.drawable.delphic_sibyl to 4,
                            R.drawable.torment_of_saint_anthony to 5
                        )
                        "Gustav Klimt" -> listOf(
                            R.drawable.the_kiss to 6,
                            R.drawable.lady_with_fan to 7,
                            R.drawable.adele_bloch_bauer to 8
                        )
                        else -> emptyList()
                    }
                    
                    ArtistSection(
                        avatar = avatar,
                        name = name,
                        years = years,
                        artworks = artworks,
                        onArtworkClick = onExhibitClick
                    )
                }
                
                if (filteredArtists.isEmpty() && searchText.isNotBlank()) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "No artists found for \"$searchText\"",
                        color = Color(0xFF9A9A9A),
                        fontSize = 14.sp,
                        fontFamily = optima,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                val allArtworks = listOf(
                    Triple(R.drawable.mona_lisa, "Mona Lisa", 0),
                    Triple(R.drawable.lady_ermine, "Lady with an Ermine", 1),
                    Triple(R.drawable.litta_madonna, "Litta Madonna", 2),
                    Triple(R.drawable.david, "David", 3),
                    Triple(R.drawable.delphic_sibyl, "Delphic Sibyl", 4),
                    Triple(R.drawable.torment_of_saint_anthony, "The Torment of Saint Anthony", 5),
                    Triple(R.drawable.the_kiss, "The Kiss", 6),
                    Triple(R.drawable.lady_with_fan, "Lady with Fan", 7),
                    Triple(R.drawable.adele_bloch_bauer, "Portrait of Adele Bloch-Bauer I", 8)
                )
                
                val filteredArtworks = if (searchText.isBlank()) {
                    allArtworks
                } else {
                    allArtworks.filter { (_, title, _) ->
                        title.contains(searchText, ignoreCase = true)
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                Text(
                    "Browse featured artworks",
                    color = Color(0xFF4F4F4F),
                    fontFamily = optima,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(16.dp))
                
                if (filteredArtworks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        filteredArtworks.forEach { (imageRes, title, index) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(140.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = imageRes),
                                    contentDescription = title,
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onExhibitClick(index) },
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontFamily = optima,
                                    color = Color(0xFF2C2C2C),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                } else if (searchText.isNotBlank()) {
                    Text(
                        text = "No artworks found for \"$searchText\"",
                        color = Color(0xFF9A9A9A),
                        fontSize = 14.sp,
                        fontFamily = optima,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ArtistSection(
    avatar: Int,
    name: String,
    years: String,
    artworks: List<Pair<Int, Int>>,
    onArtworkClick: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = avatar),
            contentDescription = "Artist avatar: $name",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 20.sp,
                fontFamily = playfairdisplayregular,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = Color(0xFF2C2C2C)
            )
            Text(
                text = years,
                fontSize = 13.sp,
                color = Color(0xFF9A9A9A),
                fontFamily = optima
            )
        }
    }

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        artworks.forEach { (resId, jsonIndex) ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Artwork thumbnail",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onArtworkClick(jsonIndex) },
                contentScale = ContentScale.Crop
            )
        }
    }

    Spacer(Modifier.height(20.dp))
} 
package ph.edu.comteq.talua_lab3

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(onExploreClick: () -> Unit) {
    val museumReveal = remember { Animatable(0f) }
    var startTitleTyping by remember { mutableStateOf(false) }
    var startIntroTyping by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        museumReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
        startTitleTyping = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Gallery Logo",
            modifier = Modifier.size(90.dp)
        )

        Spacer(modifier = Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .drawWithContent {
                    if (museumReveal.value <= 0f) return@drawWithContent

                    val revealHeight = size.height * museumReveal.value
                    clipRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = revealHeight
                    ) {
                        this@drawWithContent.drawContent()
                    }
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.louvre),
                contentDescription = "Louvre",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        TypingText(
            text = "Experience Art",
            modifier = Modifier.fillMaxWidth(),
            start = startTitleTyping,
            onFinished = { startIntroTyping = true },
            style = TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700),
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        TypingText(
            text = "We are thrilled to invite you to join us for an\n" +
                    "extraordinary event that will immerse you in the world of art.",
            modifier = Modifier.fillMaxWidth(),
            start = startIntroTyping,
            style = TextStyle(
                fontSize = 16.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onExploreClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("Explore Now", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun TypingText(
    text: String,
    modifier: Modifier = Modifier,
    start: Boolean,
    style: TextStyle,
    onFinished: () -> Unit = {}
) {
    var visibleCharacters by remember { mutableIntStateOf(0) }
    var hasFinished by remember { mutableStateOf(false) }

    LaunchedEffect(start) {
        if (start && !hasFinished) {
            for (i in 1..text.length) {
                visibleCharacters = i
                delay(40)
            }
            hasFinished = true
            onFinished()
        }
    }

    Text(
        text = text.take(visibleCharacters),
        modifier = modifier,
        style = style
    )
}

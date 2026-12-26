package ir.mrghost.gamebase.utils

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import ir.mrghost.gamebase.R
import ir.mrghost.gamebase.data.local.Game

@Composable
fun GameItem(game: Game, typeGameView: TypeGameView, navController: NavController) {
    val cardModifier = when (typeGameView) {
        TypeGameView.Compact -> Modifier.width(220.dp).height(140.dp)
        TypeGameView.Big -> Modifier.width(300.dp).height(180.dp)
    }

    GlassCard(
        modifier = cardModifier.clickable {
            navController.navigate("detail/${game.id}")
        },
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!game.imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = game.imageUrl,
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val imageRes = if (game.image != 0) game.image else R.drawable.placeholder
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Translucent Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x990D0E15),
                                Color(0xED0D0E15)
                            )
                        )
                    )
            )

            // Content info row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = game.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Glass Rating Chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x66000000),
                    border = Utils.CustomBorder,
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = String.format("%.1f", game.rating),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        val starIcon = if (game.rating >= 4.5f) R.drawable.star_24 else R.drawable.star_half_24
                        Icon(
                            painter = painterResource(starIcon),
                            contentDescription = null,
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.height(14.dp).width(14.dp)
                        )
                    }
                }
            }
        }
    }
}

enum class TypeGameView {
    Compact,
    Big
}

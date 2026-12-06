package com.my.purplevision.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import com.my.purplevision.resources.R

data class Chips(
    val title: String,
    val url: String
)

val chips =  listOf(
    Chips("Discord", "https://discord.gg/malditosshelby"),
    Chips("Tiktok", "https://www.tiktok.com/@aguamolhadarp?_r=1&_t=ZS-9Bw8thg58wE")
)
@Composable
fun ChipSection() {
    val uriHandler = LocalUriHandler.current
    LazyRow {
        items(chips.size) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(start = 15.dp, top = 15.dp, bottom = 15.dp)
                    .clickable {
                        uriHandler.openUri(chips[it].url)
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (it == 0) Color(0xFF5865F2)
else Color(0xFF24212B)
                    )
                    .padding(15.dp)
            )
            {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                {
                    Icon(
    painter = painterResource(
        id = if (it == 0)
            R.drawable.ic_discord_social
        else
            R.drawable.ic_tiktok_social
    ),
    contentDescription = null,
    tint = Color.White,
    modifier = Modifier.size(22.dp)
)

Spacer(modifier = Modifier.width(10.dp))

Text(
    text = chips[it].title,
    color = Color.White
)
                }
            }
        }
    }
}

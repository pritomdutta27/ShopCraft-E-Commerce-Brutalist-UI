package site.pritom.designsystems.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import site.pritom.designsystems.BrutalistContainer
import site.pritom.designsystems.R


@Composable
fun FilterItem(
    isSelectedAnyItem: Boolean = false,
    onClickAll: ()-> Unit
) {
    BrutalistContainer(
        enabled = true,
        backgroundColor = if (isSelectedAnyItem) Color(0xFF009688) else Color(0xFF9BA3EB),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        onClickItem = onClickAll
    ) {

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.filter_icon),
                contentDescription = "Filter",
                tint = Color.White,
            )

            Text(
                text = "All",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )

//            Box(
//                modifier = Modifier
//                    .size(20.dp)
//                    .clip(RoundedCornerShape(50))
//                    .background(Color.Black),
//                contentAlignment = Alignment.Center
//            ) {
//                Text(
//                    text = "2",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = Color.White
//                )
//            }

        }
    }
}


@Preview(showBackground = true)
@Composable
fun FilterItemPreview() {
    FilterItem(isSelectedAnyItem = false, onClickAll = {})
}
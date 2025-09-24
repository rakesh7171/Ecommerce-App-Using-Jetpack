package com.example.ecommerceapp.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.tbuonomo.viewpagerdotsindicator.compose.DotsIndicator
import com.tbuonomo.viewpagerdotsindicator.compose.model.DotGraphic
import com.tbuonomo.viewpagerdotsindicator.compose.type.ShiftIndicatorType
import androidx.compose.ui.graphics.Color

@Composable
fun BannerView(modifier: Modifier = Modifier) {
    var bannerList by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Firebase.firestore
            .collection("data")
            .document("banners")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && task.result.exists()) {
                    val urls = task.result.get("urls") as? List<*>
                    bannerList = urls?.filterIsInstance<String>() ?: emptyList()
                    isLoading = false
                } else {
                    isError = true
                    isLoading = false
                }
            }
    }

    when {
        isLoading -> {
            Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        isError -> {
            Text(
                text = "Failed to load banners",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
        bannerList.isNotEmpty() -> {
            Column(modifier = modifier) {
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { bannerList.size }
                )

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 24.dp
                ) { page ->
                    AsyncImage(
                        model = bannerList[page],
                        contentDescription = "Banner Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DotsIndicator(
                        dotCount = bannerList.size,
                        type = ShiftIndicatorType(
                            DotGraphic(
                                color = Color.Red,
                                size = 10.dp
                            )
                        ),
                        pagerState = pagerState
                    )
                }
            }
        }
    }
}

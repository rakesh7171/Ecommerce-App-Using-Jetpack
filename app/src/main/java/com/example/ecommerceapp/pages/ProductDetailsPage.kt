package com.example.ecommerceapp.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecommerceapp.AppUtil
import com.example.ecommerceapp.userModel.ProductModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.tbuonomo.viewpagerdotsindicator.compose.DotsIndicator
import com.tbuonomo.viewpagerdotsindicator.compose.model.DotGraphic
import com.tbuonomo.viewpagerdotsindicator.compose.type.ShiftIndicatorType

@Composable
fun ProductDetailsPage(modifier: Modifier=Modifier,productId:String) {
    var product by remember {
        mutableStateOf(ProductModel())
    }
    var context= LocalContext.current
    LaunchedEffect(Unit) {
        Firebase.firestore.collection("data")
            .document("stock")
            .collection("products")
            .document(productId).get()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    val result = it.result.toObject(ProductModel::class.java)
                    if (result != null) {
                        product = result
                    }
                }
            }
    }
    Column (
        modifier=modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ){
        Text(
            text = product.title,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.padding( 8.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column {
            val pagerState = rememberPagerState(
                initialPage = 0,
                pageCount = { product.images.size } // ✅ use lambda here
            )

            HorizontalPager(
                state = pagerState,
                pageSpacing = 24.dp
            ) { page ->
                AsyncImage(
                    model = product.images[page],
                    contentDescription = "Product Image",

                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .height(220.dp)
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
                    dotCount = product.images.size,
                    type = ShiftIndicatorType(
                        DotGraphic(
                            color = androidx.compose.ui.graphics.Color.Red, // visible test
                            size = 10.dp
                        )
                    ),
                    pagerState = pagerState
                )
            }

       Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$" + product.price,
                    fontSize = 16.sp,
                    style = TextStyle(textDecoration = TextDecoration.LineThrough)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$" + product.actualPrice, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier= Modifier.width(8.dp))
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Add to Favorite"
                    )

                }
            }
            Spacer(modifier= Modifier.height(16.dp))
            Button(onClick = { AppUtil.addItemToCart(context,productId)}
            ,modifier= Modifier.fillMaxWidth().height(50.dp)) {
                Text(text = "Add to Cart", fontSize = 16.sp)
            }
            Spacer(modifier= Modifier.height(8.dp))
            Text(text = "Product Description :",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp)
            Spacer(modifier= Modifier.height(8.dp))
            Text(text = product.description,
                fontSize = 16.sp)
            Spacer(modifier=Modifier.height(8.dp))
            Text(text = "Other Product Details :",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp)
            Spacer(modifier=Modifier.height(8.dp))
            product.otherDetails.forEach { (key, value) ->
               Row(
                   modifier = Modifier.fillMaxWidth().padding(8.dp)
               ) {
                   Text(text = "$key: $value", fontSize = 16.sp,
                       fontWeight = FontWeight.SemiBold)
               }
            }
        }

    }
}
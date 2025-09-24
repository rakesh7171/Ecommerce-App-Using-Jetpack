package com.example.ecommerceapp.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecommerceapp.AppUtil
import com.example.ecommerceapp.GlobalNavigation
import com.example.ecommerceapp.userModel.ProductModel
import com.example.ecommerceapp.userModel.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
@Composable
fun CheckoutPage(modifier: Modifier = Modifier) {
 //   Text(text = "Checkout Page", modifier = modifier)

    val userModel = remember { mutableStateOf(UserModel()) }
    val productList = remember { mutableStateListOf<ProductModel>() }
    val subTotal = remember { mutableStateOf(0f) }
    val discount = remember { mutableStateOf(0f) }
    val tax = remember { mutableStateOf(0f) }
    val total = remember { mutableStateOf(0f) }

    fun calculateAndAssign() {
        subTotal.value = 0f
        productList.forEach {
            if (it.actualPrice.isNotEmpty()) {
                val qty = userModel.value.cartItems[it.id] ?: 0
                subTotal.value += it.actualPrice.toFloat() * qty
            }
        }
        discount.value = subTotal.value * (AppUtil.getDiscountPercentage()) / 100
        tax.value = subTotal.value * 0.05f
        total.value ="%.2f".format(subTotal.value - discount.value + tax.value).toFloat()
    }

    LaunchedEffect(Unit) {
        Firebase.firestore.collection("users")
            .document(FirebaseAuth.getInstance().currentUser?.uid!!)
            .get().addOnSuccessListener { doc ->
                val result = doc.toObject(UserModel::class.java)
                if (result != null) {
                    userModel.value = result
                    Firebase.firestore.collection("data")
                        .document("stock").collection("products")
                        .whereIn("id", userModel.value.cartItems.keys.toList())
                        .get().addOnSuccessListener { task ->
                            val resultProducts = task.toObjects(ProductModel::class.java)
                            productList.clear()
                            productList.addAll(resultProducts)

                            // ✅ Now recalculate
                            calculateAndAssign()
                        }
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text="Checkout", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier=Modifier.height(16.dp))
        Text(text = "Deliver to :", fontWeight = FontWeight.SemiBold)
        Text(text=userModel.value.address)
        Spacer(modifier= Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier=Modifier.height(16.dp))
        RowCheckoutItems(title = "SubTotal", value = "$${subTotal.value}")
        Spacer(modifier=Modifier.height(16.dp))
        RowCheckoutItems(title = "Discount", value = "$${discount.value}")
        Spacer(modifier=Modifier.height(16.dp))
        RowCheckoutItems(title = "Tax", value = "$${tax.value}")
        Spacer(modifier=Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier=Modifier.height(16.dp))
       // RowCheckoutItems(title = "Total", value = "₹${total.value}")
        //Spacer(modifier=Modifier.height(16.dp))
        Text(
            modifier= Modifier.fillMaxWidth(),
            text = "To Pay",
            textAlign = TextAlign.Center
        )
        Text(
            modifier=Modifier.fillMaxWidth(),
            text = "$${total.value}",
            textAlign = TextAlign.Center,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier=Modifier.height(16.dp))
        Button(onClick = {
            AppUtil.startPayment(total.value)

        }
            ,modifier= Modifier.fillMaxWidth().height(50.dp)) {
            Text(text = "Pay Now", fontSize = 16.sp)
        }



    }
}
@Composable
fun RowCheckoutItems(title:String,value:String)
{
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween

    ){
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 16.sp)

    }
}
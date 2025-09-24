package com.example.ecommerceapp

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.example.ecommerceapp.userModel.Order
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.razorpay.Checkout
import org.json.JSONObject
import java.util.UUID

object AppUtil {
    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    fun addItemToCart(context: Context, productId: String) {
       val userDoc= Firebase.firestore
           .collection("users")
           .document(FirebaseAuth.getInstance().currentUser?.uid!!)
             userDoc.get().addOnCompleteListener {
                 if (it.isSuccessful){
                     val currentCart=it.result.get("cartItems") as? Map<String, Long>?:emptyMap()
                     val currentQuantity=currentCart[productId]?:0
                     val updateQuantity=currentQuantity+1;
                     val updatedCart=mapOf("cartItems.$productId" to updateQuantity)
                     userDoc.update(updatedCart)
                         .addOnCompleteListener {
                             if(it.isSuccessful)
                             {
                                 showToast(context, "Item added to cart")

                             }else{
                                 showToast(context, "Failed to add item to cart")
                             }

                             }
                         }
             }


    }
    fun removeFromCart(context: Context, productId: String,removeAll:Boolean=false) {
        val userDoc= Firebase.firestore
            .collection("users")
            .document(FirebaseAuth.getInstance().currentUser?.uid!!)
        userDoc.get().addOnCompleteListener {
            if (it.isSuccessful){
                val currentCart=it.result.get("cartItems") as? Map<String, Long>?:emptyMap()
                val currentQuantity=currentCart[productId]?:0
                val updateQuantity=currentQuantity-1;
                val updatedCart=
                if(updateQuantity<=0||removeAll)
                    mapOf("cartItems.$productId" to FieldValue.delete())
                    else
                        mapOf("cartItems.$productId" to updateQuantity)

                userDoc.update(updatedCart)


                    .addOnCompleteListener {
                        if(it.isSuccessful)
                        {
                            showToast(context, "Item removed to the cart")

                        }else{
                            showToast(context, "Failed remove item to cart")
                        }

                    }
            }
        }


    }
    fun clearCartAndToOrders() {
        val userDoc = Firebase.firestore
            .collection("users")
            .document(FirebaseAuth.getInstance().currentUser?.uid!!)
        userDoc.get().addOnCompleteListener {
            if (it.isSuccessful) {
                val currentCart = it.result.get("cartItems") as? Map<String, Long> ?: emptyMap()
                val orders = Order(
                    id = "ORD_" + UUID.randomUUID().toString().replace("-", "").take(10)
                        .uppercase(),
                    userId = FirebaseAuth.getInstance().currentUser?.uid!!,
                    date = Timestamp.now().toString(),
                    items = currentCart,
                    status = "Pending",
                    address = it.result.get("address").toString()

                )
                Firebase.firestore.collection("orders")
                    .document(orders.id).set(orders)
                    .addOnCompleteListener {
                        if (it.isSuccessful) {
                            userDoc.update("cartItems", FieldValue.delete())

                        }

                    }
            }
        }
    }



    fun getDiscountPercentage(): Float{
        return 10.0f
    }
    fun getTaxPercentage(): Float{
        return 10.0f
    }
    fun razorpayApiKey():String{
        return "rzp_test_RIiMi1j1QZ1jyd"
    }
    fun startPayment(amount: Float) {
        val checkout = Checkout()
        checkout.setKeyID(razorpayApiKey())

        val options = JSONObject()
        options.put("name", "Ecommerce App")
        options.put("description", "")
        options.put("amount", amount * 100)
        options.put("currency", "USD")
        checkout.open(GlobalNavigation.navController.context as Activity, options)
        options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")



    }


}
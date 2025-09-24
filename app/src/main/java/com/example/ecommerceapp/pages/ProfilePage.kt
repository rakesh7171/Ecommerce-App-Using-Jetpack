package com.example.ecommerceapp.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun ProfilePage() {
   Column(
       modifier = Modifier.fillMaxSize()
           .padding(16.dp)

   ){
       Text(text = "Your Profile", style = TextStyle(
           fontSize = 24.sp,
           fontWeight = FontWeight.Bold)
       )
   }
}
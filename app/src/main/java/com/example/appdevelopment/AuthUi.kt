package com.example.appdevelopment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.ui.theme.*


@Composable
fun AuthBrand(compact: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (!compact) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(OrangeAccent, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("⛽", fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        Text(
            text = "Oil Desk",
            color = OrangeAccent,
            fontWeight = FontWeight.W800,
            fontSize = if (compact) 16.sp else 22.sp
        )
        Text(
            text = "Sales & Stock",
            color = SubText,
            fontSize = if (compact) 11.sp else 13.sp
        )
    }
}

val authLabelStyle = TextStyle(
    color = SubText,
    fontSize = 11.sp,
    fontWeight = FontWeight.W600,
    letterSpacing = 0.8.sp
)

@Composable
fun authFieldColors(): TextFieldColors = TextFieldDefaults.colors(
    unfocusedIndicatorColor = BorderColor,
    unfocusedContainerColor = InputBg,
    focusedContainerColor = InputBg,
    focusedIndicatorColor = OrangeAccent,
    unfocusedTextColor = TextWhite,
    focusedTextColor = TextWhite,
    cursorColor = OrangeAccent,
    errorContainerColor = InputBg,
    errorTextColor = TextWhite
)

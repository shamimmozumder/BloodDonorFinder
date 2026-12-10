
package com.sslwireless.blooddonorfinder.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.sslwireless.blooddonorfinder.R

@Composable
fun SplashScreen() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Middle Blood Finder Logo
        Image(
            painter = painterResource(
                id = R.drawable.blood_finder_logo
            ),
            contentDescription = "Blood Finder Logo",
            modifier = Modifier
                .width(130.dp)
                .height(170.dp)
                .align(Alignment.Center)
        )

        // Bottom Company Logos
        Image(
            painter = painterResource(
                id = R.drawable.company_group_logo
            ),
            contentDescription = "Company Logos",
            modifier = Modifier
                .width(300.dp)
                .height(55.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-45).dp)
        )
    }
}

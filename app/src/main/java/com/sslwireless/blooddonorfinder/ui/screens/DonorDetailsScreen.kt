
package com.sslwireless.blooddonorfinder.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sslwireless.blooddonorfinder.models.DonorListResponse

private val BloodRed = Color(0xFFD5001C)
private val LabelGrey = Color(0xFF969BA3)
private val DividerGrey = Color(0xFFEAEAEA)
private val HeaderGrey = Color(0xFFF5F5F5)
private val CallBackground = Color(0xFFF3F3F3)

@Composable
fun DonorDetailsScreen(
    donor: DonorListResponse.Data.DonorData,
    onBackClick: () -> Unit
) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Header and donor profile section
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.56f)
                .background(HeaderGrey)
        ) {

            // Top navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(64.dp)
                    .padding(horizontal = 20.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            onBackClick()
                        }
                )

                Text(
                    text = "Donor Details",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                )

                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            // Blood group circle
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-8).dp)
                    .size(80.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = CircleShape
                    )
                    .background(
                        Color.White,
                        CircleShape
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = donor.bloodGroup ?: "",
                    color = BloodRed,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = Icons.Filled.WaterDrop,
                    contentDescription = null,
                    tint = BloodRed,
                    modifier = Modifier
                        .size(30.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                )
            }

            // Donor name
            Text(
                text = donor.name?.trim() ?: "",
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        bottom = 20.dp
                    )
            )
        }

        // Donor information section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .background(Color.White)
                .padding(horizontal = 30.dp)
        ) {

            Spacer(modifier = Modifier.height(15.dp))

            // Phone number with Call button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 70.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Phone number",
                        fontSize = 13.sp,
                        color = LabelGrey
                    )

                    Text(
                        text = donor.cellNo ?: "",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }

                // Call button
                Row(
                    modifier = Modifier
                        .background(
                            CallBackground,
                            RoundedCornerShape(40.dp)
                        )
                        .clickable {

                            val phoneNumber = donor.cellNo
                                ?.trim()
                                ?.takeIf { it.isNotEmpty() }

                            if (phoneNumber != null) {

                                val intent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.fromParts(
                                        "tel",
                                        phoneNumber,
                                        null
                                    )
                                )

                                context.startActivity(intent)
                            }
                        }
                        .padding(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        ),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = "CALL",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            DetailDivider()

            DetailItem(
                label = "Company",
                value = donor.companyName ?: ""
            )

            DetailDivider()

            DetailItem(
                label = "Employee ID",
                value = donor.empId ?: ""
            )

            DetailDivider()

            DetailItem(
                label = "Department",
                value = donor.department ?: ""
            )

            DetailDivider()

            DetailItem(
                label = "Designation",
                value = donor.designation ?: ""
            )

            DetailDivider()
        }
    }
}


@Composable
private fun DetailItem(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp)
    ) {

        Text(
            text = label,
            fontSize = 13.sp,
            color = LabelGrey
        )

        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(top = 5.dp)
        )
    }
}


@Composable
private fun DetailDivider() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerGrey)
    )
}

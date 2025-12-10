package com.example.campusconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusconnect.data.Club
import com.example.campusconnect.ui.theme.CampusConnectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubDetailsScreen(
    club: Club,
    onBack: () -> Unit,
    onJoin: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Club Details", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF5F5F7) // Light gray background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Info Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo Placeholder
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF004D40)), // Dark Green background
                        contentAlignment = Alignment.Center
                    ) {
                        // Inner lighter circle
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB2DFDB)), // Light Green
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Computer,
                                contentDescription = null,
                                tint = Color(0xFF004D40),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = club.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = club.description,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    StatRow(
                        icon = Icons.Default.Groups,
                        iconColor = Color(0xFF2196F3), // Blue
                        value = "${club.memberCount}+",
                        label = "Members"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    StatRow(
                        icon = Icons.Default.Event,
                        iconColor = Color(0xFF2196F3), // Blue
                        value = "${club.eventsHosted}",
                        label = "Events Hosted"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    StatRow(
                        icon = Icons.Default.CalendarMonth,
                        iconColor = Color(0xFF2196F3), // Blue
                        value = "${club.establishedYear}",
                        label = "Established"
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Join Button
            Button(
                onClick = onJoin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)), // iOS Blue
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Join Now", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatRow(icon: ImageVector, iconColor: Color, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = label, fontSize = 14.sp, color = Color.Gray)
        }
    }
}

@Preview
@Composable
fun ClubDetailsScreenPreview() {
    val dummyClub = Club(
        name = "Campus Coding Club",
        description = "A community for students passionate about software development and technology. We host weekly workshops, hackathons, and guest speaker events.",
        createdByUserId = "1",
        status = com.example.campusconnect.data.ClubStatus.APPROVED,
        memberCount = 150,
        eventsHosted = 25,
        establishedYear = 2018
    )
    CampusConnectTheme {
        ClubDetailsScreen(club = dummyClub, onBack = {}, onJoin = {})
    }
}

package com.example.campusconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusconnect.data.Club
import com.example.campusconnect.ui.theme.CampusConnectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubListScreen(
    availableClubs: List<Club>,
    onClubClick: (String) -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToEvents: () -> Unit // New callback
) {
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "Academic", "Arts", "Sports", "Community")
    var selectedCategory by remember { mutableStateOf("All") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Search, contentDescription = "Discover") },
                    label = { Text("Discover") },
                    selected = true,
                    onClick = { /* Already here */ },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF2563EB), selectedTextColor = Color(0xFF2563EB))
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Groups, contentDescription = "My Clubs") },
                    label = { Text("My Clubs") },
                    selected = false,
                    onClick = onNavigateToDashboard
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Events") },
                    label = { Text("Events") },
                    selected = false,
                    onClick = onNavigateToEvents
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    selected = false,
                    onClick = onNavigateToProfile
                )
            }
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Discover Clubs",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Search and Filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or keyword", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF3F4F6),
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp))
                        .clickable { /* Filter */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = Color(0xFF1F2937))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Categories
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFDBEAFE),
                            selectedLabelColor = Color(0xFF1D4ED8),
                            containerColor = Color(0xFFF3F4F6),
                            labelColor = Color(0xFF4B5563)
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Grid
            val filteredClubs = availableClubs.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredClubs) { club ->
                    ClubGridItem(club = club, onClick = { onClubClick(club.id) })
                }
            }
        }
    }
}

@Composable
fun ClubGridItem(club: Club, onClick: () -> Unit) {
    // Generate a consistent color based on name hash
    val bgColors = listOf(
        Color(0xFF266678), // Teal/Dark
        Color(0xFF5D7567), // Muted Green
        Color(0xFF152B32), // Dark Green/Blue
        Color(0xFF263340), // Dark Blue/Grey
        Color(0xFF182139), // Dark Indigo
        Color(0xFFFCD397), // Light Orange (Example from design)
        Color(0xFF4B605D)  // Greyish Green
    )
    val bgColor = bgColors[kotlin.math.abs(club.name.hashCode()) % bgColors.size]
    
    // Check roughly if color is light to change text color (simplified check)
    val isLight = (bgColor.red * 0.299 + bgColor.green * 0.587 + bgColor.blue * 0.114) > 0.5
    val contentColor = if (isLight) Color.Black else Color.White.copy(alpha = 0.9f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            // Decor - Inner Circle
             Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(1.dp, contentColor.copy(alpha = 0.3f), CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                 Text(
                     text = club.name.firstOrNull()?.toString()?.uppercase() ?: "",
                     fontSize = 32.sp,
                     color = contentColor,
                     fontWeight = FontWeight.Light
                 )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = club.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = club.description, // Using description as tagline
            fontSize = 12.sp,
            color = Color(0xFF9CA3AF), // Lighter gray
            maxLines = 2,
            lineHeight = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ClubListScreenPreview() {
    CampusConnectTheme {
        ClubListScreen(
            availableClubs = listOf(
                Club(id="1", name="Data Science Society", description="Exploring the world of data.", createdByUserId="1"),
                Club(id="2", name="Art History Club", description="Appreciating art from every era.", createdByUserId="1"),
                Club(id="3", name="Running Club", description="Run together, stay fit together.", createdByUserId="1")
            ),
            onClubClick = {},
            onNavigateToDashboard = {},
            onNavigateToProfile = {},
            onNavigateToEvents = {}
        )
    }
}

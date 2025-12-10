package com.example.campusconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusconnect.data.Club
import com.example.campusconnect.data.Post
import com.example.campusconnect.ui.theme.CampusConnectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubHomeScreen(
    club: Club,
    posts: List<Post>,
    onBack: () -> Unit,
    onCreatePost: () -> Unit,
    onManageMembership: () -> Unit // New callback
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Club Icon Placeholder
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A237E)) // Dark Blue
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = club.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${club.memberCount} Members", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                },
                actions = {
                    // Manage Membership Icon
                    IconButton(onClick = onManageMembership) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "Manage Membership")
                    }
                    IconButton(onClick = { /* Menu */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F7))
            )
        },
        containerColor = Color(0xFFF5F5F7)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(label = "Events", value = "${club.eventsHosted}", modifier = Modifier.weight(1f))
                    StatCard(label = "Posts", value = "${club.postCount}", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                StatCard(label = "Photos", value = "${club.photoCount}", modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Create Post Button
            item {
                Button(
                    onClick = onCreatePost,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDD835)), // Yellow
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Post", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Posts Feed
            items(posts) { post ->
                PostCard(post = post)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PostCard(post: Post) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.DarkGray)
            ) {
                // In a real app, use Coil/Glide to load image
                 Text(
                    "Image Placeholder", 
                    color = Color.White, 
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${post.authorName} • ${post.timeAgo}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = post.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = post.content, fontSize = 14.sp, color = Color.Gray, lineHeight = 20.sp)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Like", tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${post.likeCount}", fontSize = 14.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${post.commentCount}", fontSize = 14.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Preview
@Composable
fun ClubHomeScreenPreview() {
    val dummyClub = Club(
        name = "Astronomy Club",
        description = "",
        createdByUserId = "",
        memberCount = 124,
        eventsHosted = 12,
        postCount = 86,
        photoCount = 210
    )
    
    val dummyPosts = listOf(
        Post(
            clubId = "",
            authorName = "Alex Chen",
            timeAgo = "2 hours ago",
            title = "Stargazing event this Friday!",
            content = "Hey everyone! Quick reminder about our stargazing event this Friday at Observatory Hill. We'll have telescopes set up and hot chocolate...",
            likeCount = 24,
            commentCount = 8
        )
    )

    CampusConnectTheme {
        ClubHomeScreen(club = dummyClub, posts = dummyPosts, onBack = {}, onCreatePost = {}, onManageMembership = {})
    }
}

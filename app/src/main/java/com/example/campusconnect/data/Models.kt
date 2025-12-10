package com.example.campusconnect.data

import java.util.UUID

enum class UserRole {
    STUDENT,
    OFFICER,
    ADMIN,
    FACULTY // Added role
}

enum class ClubStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class User(
    val id: String = UUID.randomUUID().toString(),
    val fullName: String,
    val email: String,
    val password: String,
    val bio: String = "",
    val role: UserRole = UserRole.STUDENT,
    val major: String = "General Studies"
)

data class Club(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val createdByUserId: String,
    val members: MutableList<String> = mutableListOf(),
    val pendingMembers: MutableList<String> = mutableListOf(),
    val status: ClubStatus = ClubStatus.PENDING,
    val reasonForCreation: String = "", 
    val messageToOsa: String = "",
    val memberCount: Int = 0,
    val eventsHosted: Int = 0,
    val establishedYear: Int = 2024,
    val postCount: Int = 0,
    val photoCount: Int = 0
)

data class Post(
    val id: String = UUID.randomUUID().toString(),
    val clubId: String,
    val authorName: String,
    val timeAgo: String,
    val title: String,
    val content: String,
    val likeCount: Int,
    val commentCount: Int,
    val hasImage: Boolean = true 
)

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val clubId: String,
    val title: String,
    val description: String,
    val dateTime: String,
    val location: String,
    val imageUrl: String? = null
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: String
)

data class Conversation(
    val id: String = UUID.randomUUID().toString(),
    val clubId: String? = null,
    val title: String,
    val lastMessage: String,
    val lastMessageTime: String,
    val avatarUrl: String? = null,
    val isGroup: Boolean = false,
    val participants: List<String> = emptyList()
)

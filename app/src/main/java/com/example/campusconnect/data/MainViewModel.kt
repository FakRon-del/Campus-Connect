package com.example.campusconnect.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusconnect.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class MainViewModel : ViewModel() {

    // In-memory storage simulating a database
    private val _users = MutableStateFlow<List<User>>(emptyList())
    private val _clubs = MutableStateFlow<List<Club>>(emptyList())
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList()) // New: Store messages
    
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Error state for club creation
    private val _clubCreationError = MutableStateFlow<String?>(null)
    val clubCreationError: StateFlow<String?> = _clubCreationError.asStateFlow()

    init {
        // Add some dummy data for testing
        val demoStudent = User(fullName = "Demo Student", email = "student@uni.edu", password = "password", role = UserRole.STUDENT, major = "Computer Science")
        val demoAdmin = User(fullName = "OSA Admin", email = "admin@uni.edu", password = "admin", role = UserRole.ADMIN)
        
        // Add some dummy applicants
        val applicant1 = User(fullName = "Alex Johnson", email = "alex@uni.edu", password = "pass", role = UserRole.STUDENT, major = "Computer Science")
        val applicant2 = User(fullName = "Brenda Smith", email = "brenda@uni.edu", password = "pass", role = UserRole.STUDENT, major = "Business Administration")
        val applicant3 = User(fullName = "Michael Chen", email = "michael@uni.edu", password = "pass", role = UserRole.STUDENT, major = "Mechanical Engineering")

        _users.update { it + demoStudent + demoAdmin + applicant1 + applicant2 + applicant3 }
        
        // Create initial clubs
        val codingClub = Club(
            id = "coding_club",
            name = "Coding Club",
            description = "A place for programmers.",
            createdByUserId = "system",
            members = mutableListOf(demoStudent.id),
            pendingMembers = mutableListOf(applicant1.id, applicant2.id, applicant3.id), // Add pending members
            status = ClubStatus.APPROVED,
            reasonForCreation = "Official club",
            memberCount = 150,
            eventsHosted = 25,
            establishedYear = 2018,
            postCount = 12,
            photoCount = 45
        )
        
        val debateClub = Club(
            id = "debate_club",
            name = "Debate Club",
            description = "Discussing important topics.",
            createdByUserId = "system",
            status = ClubStatus.APPROVED,
            reasonForCreation = "Official club",
            memberCount = 80,
            eventsHosted = 12,
            establishedYear = 2020
        )

        _clubs.update {
            it + listOf(
                codingClub,
                debateClub,
                Club(
                    name = "Gaming Club (Pending)",
                    description = "Video games and esports.",
                    createdByUserId = demoStudent.id,
                    status = ClubStatus.PENDING,
                    reasonForCreation = "Student request",
                    messageToOsa = "Please approve!",
                    memberCount = 10,
                    eventsHosted = 0,
                    establishedYear = 2024
                )
            )
        }

        // Add dummy posts for Coding Club
        _posts.update {
            it + listOf(
                Post(
                    clubId = codingClub.id,
                    authorName = "Alex Chen",
                    timeAgo = "2 hours ago",
                    title = "Hackathon this Friday!",
                    content = "Hey everyone! Quick reminder about our hackathon this Friday. Teams of 4, great prizes!",
                    likeCount = 24,
                    commentCount = 8
                ),
                Post(
                    clubId = codingClub.id,
                    authorName = "Maria Garcia",
                    timeAgo = "1 day ago",
                    title = "Photos from our last workshop",
                    content = "Had a great time learning Kotlin with everyone. Check out these shots!",
                    likeCount = 45,
                    commentCount = 12
                )
            )
        }

        // Add dummy conversations
        _conversations.update {
            it + listOf(
                Conversation(
                    id = "conv_1",
                    title = "Eleanor Pena",
                    lastMessage = "Hey! Are you going to the meeting tonight?",
                    lastMessageTime = "10:30 AM",
                    isGroup = false
                ),
                Conversation(
                    id = "conv_2",
                    title = "Debate Club General",
                    lastMessage = "Just a reminder that our first practice is...",
                    lastMessageTime = "9:30 AM",
                    isGroup = true
                ),
                Conversation(
                    id = "conv_3",
                    title = "Cameron Williamson",
                    lastMessage = "Sounds good, I'll see you there.",
                    lastMessageTime = "Yesterday",
                    isGroup = false
                ),
                Conversation(
                    id = "conv_4",
                    title = "Annette Black",
                    lastMessage = "Thanks for sending the documents over.",
                    lastMessageTime = "Yesterday",
                    isGroup = false
                )
            )
        }

        // Add dummy messages
        _chatMessages.update {
            it + listOf(
                ChatMessage(conversationId = "conv_1", senderId = "other", senderName = "Eleanor", text = "Hey! Are you going to the meeting tonight?", timestamp = "10:30 AM"),
                ChatMessage(conversationId = "conv_2", senderId = "other", senderName = "President", text = "Just a reminder that our first practice is tomorrow at 5PM.", timestamp = "9:30 AM")
            )
        }
    }

    fun registerUser(user: User): Boolean {
        if (_users.value.any { it.email == user.email }) {
            return false // User already exists
        }
        _users.update { it + user }
        _currentUser.value = user
        return true
    }

    fun loginUser(email: String, password: String): Boolean {
        val user = _users.value.find { it.email == email && it.password == password }
        return if (user != null) {
            _currentUser.value = user
            true
        } else {
            false
        }
    }

    fun logoutUser() {
        _currentUser.value = null
    }

    // Updated to support AI Moderation
    fun createClub(name: String, description: String, reason: String, messageToOsa: String) {
        viewModelScope.launch {
            _clubCreationError.value = null
            
            // Simulate AI Moderation Check
            try {
                val response = RetrofitClient.apiService.moderateContent(mapOf("description" to description))
                if (response.isSuccessful && response.body() == false) {
                     _clubCreationError.value = "Club description violates community guidelines."
                     return@launch
                }
            } catch (e: Exception) {
                // In a prototype without a real server, we log this but proceed.
                // e.printStackTrace()
            }

            val user = _currentUser.value ?: return@launch
            val newClub = Club(
                name = name,
                description = description,
                createdByUserId = user.id,
                members = mutableListOf(user.id), // Creator is automatically a member
                status = ClubStatus.PENDING, // Needs approval
                reasonForCreation = reason,
                messageToOsa = messageToOsa
            )
            _clubs.update { it + newClub }
        }
    }

    fun joinClub(clubId: String) {
        val userId = _currentUser.value?.id ?: return
        
        _clubs.update { clubs ->
            clubs.map { club ->
                if (club.id == clubId) {
                    if (!club.members.contains(userId)) {
                         club.copy(members = (club.members + userId).toMutableList())
                    } else {
                        club
                    }
                } else {
                    club
                }
            }
        }
    }

    // Get clubs the current user is a member of
    fun getMyClubs(): List<Club> {
        val userId = _currentUser.value?.id ?: return emptyList()
        return _clubs.value.filter { it.members.contains(userId) }
    }

    // Get all approved clubs for students to join
    fun getAllApprovedClubs(): List<Club> {
        return _clubs.value.filter { it.status == ClubStatus.APPROVED }
    }
    
    // Admin functions
    fun getPendingClubs(): List<Club> {
        return _clubs.value.filter { it.status == ClubStatus.PENDING }
    }
    
    fun approveClub(clubId: String) {
        updateClubStatus(clubId, ClubStatus.APPROVED)
    }
    
    fun rejectClub(clubId: String) {
        updateClubStatus(clubId, ClubStatus.REJECTED)
    }
    
    private fun updateClubStatus(clubId: String, newStatus: ClubStatus) {
        _clubs.update { clubs ->
            clubs.map { club ->
                if (club.id == clubId) {
                    club.copy(status = newStatus)
                } else {
                    club
                }
            }
        }
    }
    
    fun getClubById(clubId: String): Club? {
        return _clubs.value.find { it.id == clubId }
    }

    fun getPostsForClub(clubId: String): List<Post> {
        return _posts.value.filter { it.clubId == clubId }
    }

    fun createPost(clubId: String, title: String, content: String) {
        val user = _currentUser.value ?: return
        val newPost = Post(
            clubId = clubId,
            authorName = user.fullName,
            timeAgo = "Just now",
            title = title,
            content = content,
            likeCount = 0,
            commentCount = 0
        )
        _posts.update { listOf(newPost) + it } // Add to top
    }

    fun createEvent(clubId: String, title: String, description: String, dateTime: String, location: String) {
        val newEvent = Event(
            clubId = clubId,
            title = title,
            description = description,
            dateTime = dateTime,
            location = location
        )
        _events.update { it + newEvent }
        
        // Update club stats
        _clubs.update { clubs ->
            clubs.map { club ->
                if (club.id == clubId) {
                    club.copy(eventsHosted = club.eventsHosted + 1)
                } else {
                    club
                }
            }
        }
        
        // Optionally create a post for the event automatically
        createPost(clubId, "New Event: $title", description)
    }

    // New functions for Membership Management
    fun getPendingMembers(clubId: String): List<User> {
        val club = _clubs.value.find { it.id == clubId } ?: return emptyList()
        return _users.value.filter { club.pendingMembers.contains(it.id) }
    }

    fun approveMember(clubId: String, userId: String) {
        _clubs.update { clubs ->
            clubs.map { club ->
                if (club.id == clubId) {
                    club.copy(
                        pendingMembers = (club.pendingMembers - userId).toMutableList(),
                        members = (club.members + userId).toMutableList(),
                        memberCount = club.memberCount + 1
                    )
                } else {
                    club
                }
            }
        }
    }

    fun declineMember(clubId: String, userId: String) {
        _clubs.update { clubs ->
            clubs.map { club ->
                if (club.id == clubId) {
                    club.copy(
                        pendingMembers = (club.pendingMembers - userId).toMutableList()
                    )
                } else {
                    club
                }
            }
        }
    }

    // Chat functions
    fun getMessages(conversationId: String): List<ChatMessage> {
        return _chatMessages.value.filter { it.conversationId == conversationId }
    }

    fun getConversation(conversationId: String): Conversation? {
        return _conversations.value.find { it.id == conversationId }
    }

    fun sendMessage(conversationId: String, text: String) {
        val user = _currentUser.value ?: return
        val newMessage = ChatMessage(
            conversationId = conversationId,
            senderId = user.id,
            senderName = user.fullName,
            text = text,
            timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        )
        _chatMessages.update { it + newMessage }
        
        // Update last message in conversation
        _conversations.update { convos ->
            convos.map { conv ->
                if (conv.id == conversationId) {
                    conv.copy(
                        lastMessage = text,
                        lastMessageTime = "Just now"
                    )
                } else {
                    conv
                }
            }
        }
    }
}

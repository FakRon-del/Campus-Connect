package com.example.campusconnect

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campusconnect.data.MainViewModel
import com.example.campusconnect.data.User
import com.example.campusconnect.data.UserRole

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val currentUser by viewModel.currentUser.collectAsState()
    val clubCreationError by viewModel.clubCreationError.collectAsState()

    var loginError by remember { mutableStateOf(false) }
    var registerError by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = "login",
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(400))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(400))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(400))
        }
    ) {
        composable("login") {
            LoginScreen(
                onLogin = { email, password ->
                    val success = viewModel.loginUser(email, password)
                    if (success) {
                        loginError = false
                        val user = viewModel.currentUser.value
                        if (user?.role == UserRole.ADMIN) {
                            navController.navigate("admin_dashboard") { popUpTo("login") { inclusive = true } }
                        } else {
                            navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                        }
                    } else {
                        loginError = true
                    }
                },
                onSignUp = { 
                    loginError = false
                    navController.navigate("register") 
                },
                onContinueWithGoogle = { /* Handle Google Sign-in */ },
                loginError = loginError
            )
        }
        composable("register") {
            RegisterScreen(
                onRegister = { fullName, email, password ->
                    val newUser = User(fullName = fullName, email = email, password = password)
                    val success = viewModel.registerUser(newUser)
                    if (success) {
                        registerError = false
                        navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                    } else {
                        registerError = true
                    }
                },
                onLogin = { 
                    registerError = false
                    navController.navigate("login") 
                },
                onBack = { navController.popBackStack() },
                registerError = registerError
            )
        }
        composable("dashboard") {
            DashboardScreen(
                myClubs = viewModel.getMyClubs(),
                onProfile = { navController.navigate("profile") },
                onNotifications = { navController.navigate("notifications") },
                onMessages = { navController.navigate("messages_list") },
                onJoinClub = { navController.navigate("club_list") },
                onCreateClub = { navController.navigate("create_club") },
                onClubClick = { clubId -> 
                    navController.navigate("club_home/$clubId")
                }
            )
        }
        composable("club_home/{clubId}") { backStackEntry ->
            val clubId = backStackEntry.arguments?.getString("clubId")
            val club = clubId?.let { viewModel.getClubById(it) }
            
            if (club != null) {
                val posts = viewModel.getPostsForClub(club.id)
                
                ClubHomeScreen(
                    club = club,
                    posts = posts,
                    onBack = { navController.popBackStack() },
                    onCreatePost = { 
                        navController.navigate("create_event/${club.id}")
                    },
                    onManageMembership = {
                        navController.navigate("membership_requests/${club.id}")
                    }
                )
            }
        }
        composable("create_event/{clubId}") { backStackEntry ->
            val clubId = backStackEntry.arguments?.getString("clubId")
            if (clubId != null) {
                CreateEventScreen(
                    onBack = { navController.popBackStack() },
                    onCreateEvent = { title, description, dateTime, location ->
                        viewModel.createEvent(clubId, title, description, dateTime, location)
                        navController.popBackStack()
                    }
                )
            }
        }
        composable("membership_requests/{clubId}") { backStackEntry ->
            val clubId = backStackEntry.arguments?.getString("clubId")
            if (clubId != null) {
                val pendingMembers = viewModel.getPendingMembers(clubId)
                
                MembershipRequestsScreen(
                    pendingMembers = pendingMembers,
                    onApprove = { userId -> 
                        viewModel.approveMember(clubId, userId)
                        navController.popBackStack() 
                        navController.navigate("membership_requests/$clubId")
                    },
                    onDecline = { userId -> 
                        viewModel.declineMember(clubId, userId)
                        navController.popBackStack() 
                        navController.navigate("membership_requests/$clubId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("messages_list") {
            val conversations by viewModel.conversations.collectAsState()
            MessagesListScreen(
                conversations = conversations,
                onConversationClick = { conversationId ->
                    navController.navigate("chat/$conversationId")
                },
                onNewChat = { /* TODO */ }
            )
        }
        composable("chat/{conversationId}") { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId")
            if (conversationId != null) {
                val allConversations by viewModel.conversations.collectAsState()
                val conversation = allConversations.find { it.id == conversationId }
                val allMessages by viewModel.chatMessages.collectAsState()
                val messages = allMessages.filter { it.conversationId == conversationId }
                
                if (conversation != null) {
                    ChatScreen(
                        conversationTitle = conversation.title,
                        messages = messages,
                        currentUserId = currentUser?.id ?: "",
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text ->
                            viewModel.sendMessage(conversationId, text)
                        }
                    )
                }
            }
        }
        composable("admin_dashboard") {
             val pendingClubs = viewModel.getPendingClubs()
             
             AdminDashboardScreen(
                 pendingClubs = pendingClubs,
                 onApprove = { clubId -> 
                     viewModel.approveClub(clubId) 
                     navController.navigate("admin_dashboard") { 
                         popUpTo("admin_dashboard") { inclusive = true } 
                     }
                 },
                 onReject = { clubId -> 
                     viewModel.rejectClub(clubId)
                     navController.navigate("admin_dashboard") { 
                         popUpTo("admin_dashboard") { inclusive = true } 
                     }
                 },
                 onProfile = { navController.navigate("profile") }
             )
        }
        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    viewModel.logoutUser()
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            )
        }
        composable("notifications") {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable("club_list") {
            ClubListScreen(
                availableClubs = viewModel.getAllApprovedClubs(),
                onClubClick = { clubId ->
                    navController.navigate("club_details/$clubId")
                },
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                },
                onNavigateToProfile = {
                    navController.navigate("profile")
                },
                onNavigateToEvents = {
                    navController.navigate("event_calendar")
                }
            )
        }
        composable("club_details/{clubId}") { backStackEntry ->
            val clubId = backStackEntry.arguments?.getString("clubId")
            val club = clubId?.let { viewModel.getClubById(it) }
            
            if (club != null) {
                ClubDetailsScreen(
                    club = club,
                    onBack = { navController.popBackStack() },
                    onJoin = {
                        viewModel.joinClub(club.id)
                        navController.popBackStack() 
                    }
                )
            }
        }
        composable("create_club") {
            CreateClubScreen(
                onBack = { navController.popBackStack() },
                onSubmit = { name, description, reason, message ->
                    viewModel.createClub(name, description, reason, message)
                    navController.popBackStack()
                },
                errorMessage = clubCreationError
            )
        }
        composable("event_calendar") {
            val events by viewModel.events.collectAsState()
            EventCalendarScreen(
                events = events,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

package com.example.campusconnect.repository

import com.example.campusconnect.data.User
import com.example.campusconnect.data.UserRole
import com.google.firebase.database.FirebaseDatabase

class UserRepository {

    private val database = FirebaseDatabase.getInstance()

    fun saveUserToDatabase(user: User, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val path = when (user.role) {
            UserRole.STUDENT, UserRole.OFFICER -> "users/students"
            UserRole.FACULTY -> "users/faculty"
            UserRole.ADMIN -> "users/admins"
        }

        val userRef = database.getReference(path).child(user.id)
        
        userRef.setValue(user)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}

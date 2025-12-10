package com.example.campusconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusconnect.ui.theme.CampusConnectTheme
import androidx.compose.foundation.Canvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    onBack: () -> Unit,
    onCreateEvent: (String, String, String, String) -> Unit // title, description, dateTime, location
) {
    var eventTitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    // Updated to match CreateClubScreen color
    val primaryBlue = Color(0xFF2563EB)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Event", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F7))
            )
        },
        containerColor = Color(0xFFF5F5F7)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Cover Image Upload
            ImageUploadBox()
            
            Spacer(modifier = Modifier.height(24.dp))

            // Event Title
            EventInputLabel("Event Title")
            EventStyledTextField(
                value = eventTitle,
                onValueChange = { eventTitle = it },
                placeholder = "e.g. Annual Bake Sale",
                primaryColor = primaryBlue
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Description
            EventInputLabel("Description")
            EventStyledTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = "Tell attendees about your event...",
                singleLine = false,
                minLines = 4,
                primaryColor = primaryBlue
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Date & Time
            EventInputLabel("Date & Time")
            EventStyledTextField(
                value = dateTime,
                onValueChange = { dateTime = it },
                placeholder = "Select a date and time",
                trailingIcon = Icons.Default.CalendarMonth,
                primaryColor = primaryBlue
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Location
            EventInputLabel("Location")
            EventStyledTextField(
                value = location,
                onValueChange = { location = it },
                placeholder = "e.g. Student Union, Room 201",
                trailingIcon = Icons.Default.LocationOn,
                primaryColor = primaryBlue
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Create Button
            val isFormValid = eventTitle.isNotBlank() && description.isNotBlank() && dateTime.isNotBlank() && location.isNotBlank()
            
            Button(
                onClick = { onCreateEvent(eventTitle, description, dateTime, location) },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Create Event", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ImageUploadBox() {
    val stroke = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
    val color = Color(0xFFD1D5DB)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp)) // Consistent with design
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(color = color, style = stroke, cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()))
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Image, 
                contentDescription = null, 
                tint = Color(0xFF2563EB), // Updated color
                modifier = Modifier.size(48.dp).background(Color(0xFFEFF6FF), RoundedCornerShape(8.dp)).padding(8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Upload Cover Image", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Add a photo to make your event stand out.", 
                fontSize = 12.sp, 
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 32.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { /* Pick Image */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDBEAFE), contentColor = Color(0xFF1D4ED8)),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text("Choose from Library", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EventInputLabel(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun EventStyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    trailingIcon: ImageVector? = null,
    primaryColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp), // Updated to match other screens
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedBorderColor = primaryColor,
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White
        ),
        singleLine = singleLine,
        minLines = minLines, // Fixed: Now correctly passed to OutlinedTextField
        trailingIcon = if (trailingIcon != null) {
            { Icon(trailingIcon, contentDescription = null, tint = Color.Gray) }
        } else null,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
    )
}

@Preview(showBackground = true)
@Composable
fun CreateEventScreenPreview() {
    CampusConnectTheme {
        CreateEventScreen(onBack = {}, onCreateEvent = { _, _, _, _ -> })
    }
}

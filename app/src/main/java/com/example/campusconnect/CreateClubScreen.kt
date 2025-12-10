package com.example.campusconnect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.Description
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClubScreen(
    onBack: () -> Unit, 
    onSubmit: (String, String, String, String) -> Unit, // name, description, reason, message
    errorMessage: String? = null
) {
    var clubName by remember { mutableStateOf("") }
    var clubCategory by remember { mutableStateOf("") }
    var clubDescription by remember { mutableStateOf("") }
    var facultyAdviser by remember { mutableStateOf("") }
    
    // Simulation for file uploads
    var rosterFileUploaded by remember { mutableStateOf(false) }
    var constitutionFileUploaded by remember { mutableStateOf(false) }

    // Dropdown state
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Academic", "Arts", "Sports", "Technology", "Community", "Social")

    val primaryBlue = Color(0xFF2563EB)
    val lightGray = Color(0xFFF3F4F6)
    val borderGray = Color(0xFFE5E7EB)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Club Request", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            Text("Step 1 of 3", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 0.33f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = primaryBlue,
                trackColor = lightGray,
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Basic Information Section
            Text("Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Club Name
            InputLabel("Club Name")
            StyledTextField(
                value = clubName,
                onValueChange = { clubName = it },
                placeholder = "Enter the name of your club"
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Club Category Dropdown
            InputLabel("Club Category")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.dp, borderGray, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (clubCategory.isEmpty()) "Select a category" else clubCategory,
                        color = if (clubCategory.isEmpty()) Color.Gray else Color.Black
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray) 
                }
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(text = category) },
                            onClick = {
                                clubCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Club Description
            InputLabel("Club Description")
            StyledTextField(
                value = clubDescription,
                onValueChange = { clubDescription = it },
                placeholder = "Briefly describe the mission and purpose of the club",
                singleLine = false,
                minLines = 4
            )
            Spacer(modifier = Modifier.height(24.dp))

            // People Section
            Text("People", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Proposed Faculty Adviser
            InputLabel("Proposed Faculty Adviser")
            StyledTextField(
                value = facultyAdviser,
                onValueChange = { facultyAdviser = it },
                placeholder = "Enter full name and department"
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Official Documents Section
            Text("Official Documents", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Initial Member Roster Upload
            InputLabel("Initial Member Roster")
            if (rosterFileUploaded) {
                UploadedFileItem(
                    fileName = "member_roster.xlsx", 
                    fileSize = "45 KB", 
                    onRemove = { rosterFileUploaded = false }
                )
            } else {
                FileUploadBox(
                    title = "Click to upload or drag and drop",
                    subtitle = "PDF, DOCX, or XLSX (MAX. 5MB)",
                    icon = Icons.Default.CloudUpload,
                    onClick = { rosterFileUploaded = true }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Club Constitution Upload
            InputLabel("Club Constitution")
            if (constitutionFileUploaded) {
                UploadedFileItem(
                    fileName = "club_constitution_v1.pdf", 
                    fileSize = "128 KB",
                    onRemove = { constitutionFileUploaded = false }
                )
            } else {
                FileUploadBox(
                    title = "Click to upload or drag and drop",
                    subtitle = "PDF or DOCX (MAX. 2MB)",
                    icon = Icons.Default.Description,
                    onClick = { constitutionFileUploaded = true }
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = { 
                    // Pass data to ViewModel. Combining new fields into 'reason' param for now 
                    // to match existing signature without major refactoring.
                    val combinedReason = "Category: $clubCategory, Adviser: $facultyAdviser"
                    onSubmit(clubName, clubDescription, combinedReason, "") 
                },
                enabled = clubName.isNotBlank() && clubCategory.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Submit for Approval", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Helper Composables - Made private to avoid conflicts with other screens

@Composable
private fun InputLabel(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedBorderColor = Color(0xFF2563EB),
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White
        ),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
    )
}

@Composable
private fun FileUploadBox(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val stroke = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
    val color = Color(0xFFD1D5DB)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFAFAFA))
            .clickable { onClick() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(color = color, style = stroke, cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()))
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 12.sp, color = Color.Gray)
            Text(text = subtitle, fontSize = 10.sp, color = Color.LightGray)
        }
    }
}

@Composable
private fun UploadedFileItem(fileName: String, fileSize: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEFF6FF), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Description, 
            contentDescription = null, 
            tint = Color(0xFF2563EB),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = fileName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = fileSize, fontSize = 12.sp, color = Color.Gray)
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Gray, modifier = Modifier.size(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateClubScreenPreview() {
    CampusConnectTheme {
        CreateClubScreen({}, { _, _, _, _ -> })
    }
}

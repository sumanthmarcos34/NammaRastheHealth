package com.mindmatrix.nammaraste.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectInfoScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "MindMatrix VTU Internship Program",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Student Name: Sumanth R", 
                fontWeight = FontWeight.Bold, 
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Project Title : 33", 
                fontWeight = FontWeight.Bold, 
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Android App Development using GenAI - Namma-Raste Health (Infrastructure)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onBackground
            )

            SectionTitle("1. The Problem Statement:")
            SectionContent("Rural roads (PMGSY) are built, but they fail quickly due to \"Water Logging\" or \"Overloaded Trucks.\" The villagers see the road being destroyed but don't know who the \"Contractor\" is or how to report a \"Minor Crack\" before it becomes a major pothole.")

            SectionTitle("2. Detailed Description (The Vision)")
            SectionContent("Namma-Raste Health is a \"Road Maintenance Tracker.\" Every rural road gets a \"Digital Life-Book.\" The app lists the road name, the contractor's name, and the \"Warranty Period.\" Citizens can report minor damages. It turns the community into \"Road Auditors,\" ensuring that public money spent on roads lasts for years.")

            SectionTitle("3. App Usage & User Flow")
            BulletPoint("Road Directory: Search for your road name.")
            BulletPoint("Damage Report: Take a photo of a crack/clogged drain -> GPS captures location.")
            BulletPoint("Contractor Info: See who built the road and their contact info (Simulated).")
            BulletPoint("Success Map: A list of \"Best Maintained Roads\" in the Taluka.")

            SectionTitle("4. Technical Implementation & Hints")
            BulletPoint("Database: Room DB to store road details and maintenance logs.")
            BulletPoint("Maps: Show the \"Segment\" of the road on a map with a Green/Red health line.")
            BulletPoint("UI: Use a Dashboard view for the Taluka road health.")

            SectionTitle("5. Impact Goals")
            BulletPoint("Asset Management: Protecting long-term public investments in infrastructure.")
            BulletPoint("Transparency: Making contractor information public and accessible.")
            BulletPoint("Rural Prosperity: Good roads reduce transport costs for farmers and students.")

            SectionTitle("6. Success Criteria for Students")
            BulletPoint("The \"Damage Report\" must be timestamped.")
            BulletPoint("The \"Road Health\" must change based on the number of reports in a 1km stretch.")
            BulletPoint("The UI must be professional and data-driven.")
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

@Composable
fun SectionContent(content: String) {
    Text(
        text = content,
        style = MaterialTheme.typography.bodyMedium,
        lineHeight = 22.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun BulletPoint(text: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
        Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        Text(
            text = text, 
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

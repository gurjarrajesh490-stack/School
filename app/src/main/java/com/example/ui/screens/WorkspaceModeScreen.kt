package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WorkspaceMode
import com.example.ui.PlaySchoolUiState
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WarmYellow

@Composable
fun WorkspaceModeScreen(
    state: PlaySchoolUiState,
    onSelectMode: (WorkspaceMode) -> Unit,
    onCreateSingleSchool: (
        schoolName: String,
        cityArea: String,
        address: String,
        phone: String,
        adminName: String,
        adminEmail: String,
        adminPassword: String,
        upiId: String
    ) -> Unit,
    onUseExistingBranch: (Int) -> Unit,
    onBackToModeChoice: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val showSingleSetupForm = state.workspaceMode == WorkspaceMode.SINGLE && state.singleSchoolId == null

    if (showSingleSetupForm) {
        BackHandler(onBack = onBackToModeChoice)
    }

    var schoolName by remember { mutableStateOf("") }
    var cityArea by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var schoolPhone by remember { mutableStateOf("") }
    var adminName by remember(state.googleDisplayName) { mutableStateOf(state.googleDisplayName) }
    var adminEmail by remember(state.googleEmail) { mutableStateOf(state.googleEmail) }
    var adminPassword by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalBlue, RoyalBlueDark)
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.5f else 0.3f),
                    RoundedCornerShape(28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Bar inside card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showSingleSetupForm) {
                        IconButton(
                            onClick = onBackToModeChoice,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("back_to_mode_choice_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Surface(
                            color = if (isDark) Color(0xFF1E3A8A) else Color(0xFFDBEAFE),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = "STEP 2 OF 2",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDark) WarmYellow else RoyalBlueDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("workspace_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out Google account",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!showSingleSetupForm) {
                    // Mode Selection View
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Choose Your School Type",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (state.googleEmail.isNotBlank()) {
                                "Signed in as ${state.googleEmail}"
                            } else {
                                "Select how you want to manage your play school"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    ModeChoiceCard(
                        title = "Single School Owner",
                        badge = "1 School Only",
                        description = "Apna khud ka ek school banayein. Pehla login Admin banega, phir andar se Staff email IDs aur Student logins manage karein.",
                        rolesLine = "Roles: Admin • Staff • Student",
                        icon = Icons.Default.Storefront,
                        containerColor = if (isDark) Color(0xFF0C2340) else PastelSkyBg.copy(alpha = 0.72f),
                        accent = if (isDark) Color(0xFF38BDF8) else PastelSkyAccent,
                        onClick = { onSelectMode(WorkspaceMode.SINGLE) },
                        testTag = "select_mode_single"
                    )

                    ModeChoiceCard(
                        title = "Multiple School Owner",
                        badge = "Franchise / Multi-Branch",
                        description = "Multiple branches aur franchises chalayein. Master Admin extra panel ke saath sabhi schools, Franchise Admins, Staff aur Students manage karein.",
                        rolesLine = "Roles: Master Admin • Franchise Admin • Staff • Student",
                        icon = Icons.Default.Apartment,
                        containerColor = if (isDark) Color(0xFF33200B) else PastelPeachBg.copy(alpha = 0.72f),
                        accent = if (isDark) Color(0xFFFB923C) else PastelPeachAccent,
                        onClick = { onSelectMode(WorkspaceMode.MULTI) },
                        testTag = "select_mode_multi"
                    )

                    Text(
                        text = "Aap baad me Settings se mode change bhi kar sakte hain.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Single School One-Time Setup Form
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Create Your School",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Single School mode me sirf 1 school banega. Aap is school ke Admin honge aur andar Staff email logins bana sakenge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = schoolName,
                        onValueChange = { schoolName = it; formError = null },
                        label = { Text("School Name *") },
                        placeholder = { Text("e.g. Little Bloom Play School") },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_school_name_input")
                    )

                    OutlinedTextField(
                        value = cityArea,
                        onValueChange = { cityArea = it; formError = null },
                        label = { Text("City / Area") },
                        placeholder = { Text("e.g. Vaishali Nagar, Jaipur") },
                        leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_school_city_input")
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("School Address (for receipts)") },
                        placeholder = { Text("Street, Landmark, City") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_school_address_input")
                    )

                    OutlinedTextField(
                        value = schoolPhone,
                        onValueChange = { schoolPhone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' } },
                        label = { Text("School Phone Number") },
                        placeholder = { Text("e.g. 7230039578") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_school_phone_input")
                    )

                    OutlinedTextField(
                        value = adminName,
                        onValueChange = { adminName = it; formError = null },
                        label = { Text("Admin / Owner Name *") },
                        placeholder = { Text("e.g. Rajesh Kumar") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_admin_name_input")
                    )

                    OutlinedTextField(
                        value = adminEmail,
                        onValueChange = { adminEmail = it; formError = null },
                        label = { Text("Admin Login Email *") },
                        placeholder = { Text("owner@gmail.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_admin_email_input")
                    )

                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it; formError = null },
                        label = { Text("Set Admin Password *") },
                        placeholder = { Text("Min 4 characters") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_admin_password_input")
                    )

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("School UPI ID (Optional)") },
                        placeholder = { Text("e.g. myschool@upi") },
                        leadingIcon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("single_school_upi_input")
                    )

                    if (formError != null) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                schoolName.trim().length < 2 -> formError = "School name daalna zaroori hai."
                                adminEmail.trim().isBlank() -> formError = "Admin email ID enter karein."
                                adminPassword.trim().length < 4 -> formError = "Password kam se kam 4 characters ka rakhein."
                                else -> onCreateSingleSchool(
                                    schoolName.trim(),
                                    cityArea.trim(),
                                    address.trim(),
                                    schoolPhone.trim(),
                                    adminName.trim().ifBlank { "School Admin" },
                                    adminEmail.trim(),
                                    adminPassword.trim(),
                                    upiId.trim()
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("create_single_school_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Create School & Open Admin Panel",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    // Existing schools quick-link for returning accounts on a new phone
                    if (state.branches.isNotEmpty()) {
                        val mintBg = if (isDark) Color(0xFF0D2E20) else PastelMintBg.copy(alpha = 0.65f)
                        val mintAccent = if (isDark) Color(0xFF4ADE80) else PastelMintAccent
                        Surface(
                            color = mintBg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, mintAccent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Cloud me pehle se school hai? Directly select karein:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                state.branches.take(3).forEach { branch ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onUseExistingBranch(branch.id) }
                                            .testTag("use_existing_branch_${branch.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = branch.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = branch.cityArea.ifBlank { branch.principalEmail },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Open school",
                                                tint = mintAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeChoiceCard(
    title: String,
    badge: String,
    description: String,
    rolesLine: String,
    icon: ImageVector,
    containerColor: Color,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = rolesLine,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

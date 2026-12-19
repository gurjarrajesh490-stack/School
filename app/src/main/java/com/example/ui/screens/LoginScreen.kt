package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BranchEntity
import com.example.data.StudentEntity
import com.example.data.TeacherEntity
import com.example.data.WorkspaceMode
import com.example.ui.PlaySchoolUiState
import com.example.ui.components.ContactFooter
import com.example.ui.components.StatusPill
import com.example.ui.theme.PastelLavenderAccent
import com.example.ui.theme.PastelLavenderBg
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBg
import com.example.ui.theme.PastelSkyAccent
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.WarmYellow

private data class RolePalette(
    val bg: Color,
    val accent: Color,
    val buttonBg: Color
)

@Composable
fun LoginScreen(
    state: PlaySchoolUiState,
    onLoginFranchiseOwner: () -> Unit,
    onLoginPrincipalCredentials: (String, String) -> String?,
    onLoginPrincipalDirect: (BranchEntity) -> String?,
    onLoginTeacherCredentials: (String, String) -> String?,
    onLoginTeacherDirect: (TeacherEntity) -> String?,
    onLoginParentCredentials: (String, String) -> String?,
    onLoginParentStudent: (StudentEntity) -> Unit,
    onSwitchWorkspaceMode: () -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val isSingleMode = state.workspaceMode == WorkspaceMode.SINGLE

    // Role IDs: 0 = Master Admin (Multi only), 1 = School Admin / Franchise Admin, 2 = Staff, 3 = Student / Parent
    var selectedRoleTab by remember(isSingleMode) { mutableIntStateOf(if (isSingleMode) 1 else 0) }
    LaunchedEffect(isSingleMode) {
        if (isSingleMode && selectedRoleTab == 0) selectedRoleTab = 1
    }

    var principalId by remember { mutableStateOf("") }
    var principalPassword by remember { mutableStateOf("") }
    var teacherId by remember { mutableStateOf("") }
    var teacherPassword by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var parentPin by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }

    val skyPalette = if (isDark) {
        RolePalette(Color(0xFF0C2340), Color(0xFF38BDF8), RoyalBlue)
    } else {
        RolePalette(PastelSkyBg, PastelSkyAccent, RoyalBlue)
    }
    val peachPalette = if (isDark) {
        RolePalette(Color(0xFF33200B), Color(0xFFFB923C), PastelPeachAccent)
    } else {
        RolePalette(PastelPeachBg, PastelPeachAccent, PastelPeachAccent)
    }
    val mintPalette = if (isDark) {
        RolePalette(Color(0xFF0D2E20), Color(0xFF4ADE80), PastelMintAccent)
    } else {
        RolePalette(PastelMintBg, PastelMintAccent, PastelMintAccent)
    }
    val lavenderPalette = if (isDark) {
        RolePalette(Color(0xFF28173F), Color(0xFFC084FC), PastelLavenderAccent)
    } else {
        RolePalette(PastelLavenderBg, PastelLavenderAccent, PastelLavenderAccent)
    }

    val schoolsList = state.visibleBranches
    val singleSchool = schoolsList.firstOrNull()
    val staffList = remember(state.teachers, isSingleMode, state.singleSchoolId) {
        if (isSingleMode && state.singleSchoolId != null) {
            state.teachers.filter { it.branchId == state.singleSchoolId }
        } else {
            state.teachers
        }
    }
    val studentList = remember(state.students, isSingleMode, state.singleSchoolId) {
        if (isSingleMode && state.singleSchoolId != null) {
            state.students.filter { it.branchId == state.singleSchoolId }
        } else {
            state.students
        }
    }

    val heroTitle = if (isSingleMode && singleSchool != null) singleSchool.name else state.settings.brandName
    val heroSubtitle = if (isSingleMode) {
        singleSchool?.cityArea?.ifBlank { "Single School Suite • Admin, Staff & Student" }
            ?: "Single School Suite"
    } else {
        "${state.branches.count { it.isActive }} Active Franchise Schools • Multi-School Suite"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Modern Hero Banner with Mode Badge & Switch Mode Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_school_hero_1797083957916),
                contentDescription = stringResource(R.string.cd_school_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                RoyalBlueDark.copy(alpha = 0.56f),
                                RoyalBlueDark.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Top bar inside Hero: Mode switch pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = WarmYellow, shape = RoundedCornerShape(99.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isSingleMode) Icons.Default.Storefront else Icons.Default.School,
                            contentDescription = null,
                            tint = RoyalBlueDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isSingleMode) "Single School Mode" else "Multi-School Franchise",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueDark
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable(onClick = onSwitchWorkspaceMode)
                        .testTag("login_switch_mode_button")
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch school mode",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Switch Mode",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = heroTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = heroSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isSingleMode) "Choose Login Type (3 Roles)" else "Choose Login Type (4 Roles)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            if (isSingleMode) {
                // Single School: 3 Role Pills (Admin, Staff, Student)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactRolePill(
                        title = "Admin",
                        subtitle = "School Head",
                        icon = Icons.Default.AdminPanelSettings,
                        selected = selectedRoleTab == 1,
                        palette = peachPalette,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_principal"),
                        onClick = { selectedRoleTab = 1; loginError = null }
                    )
                    CompactRolePill(
                        title = "Staff",
                        subtitle = "Email Login",
                        icon = Icons.Default.SupervisedUserCircle,
                        selected = selectedRoleTab == 2,
                        palette = mintPalette,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_teacher"),
                        onClick = { selectedRoleTab = 2; loginError = null }
                    )
                    CompactRolePill(
                        title = "Student",
                        subtitle = "Phone + PIN",
                        icon = Icons.Default.FamilyRestroom,
                        selected = selectedRoleTab == 3,
                        palette = lavenderPalette,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_tab_parent"),
                        onClick = { selectedRoleTab = 3; loginError = null }
                    )
                }
            } else {
                // Multi-School Franchise: 4 Role Tiles (Master Admin, Franchise Admin, Staff, Student)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleTile(
                            title = "Master Admin",
                            subtitle = "Franchise Owner",
                            icon = Icons.Default.AdminPanelSettings,
                            selected = selectedRoleTab == 0,
                            palette = skyPalette,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_tab_franchise_owner"),
                            onClick = { selectedRoleTab = 0; loginError = null }
                        )
                        RoleTile(
                            title = "Franchise Admin",
                            subtitle = "School Principal",
                            icon = Icons.Default.Apartment,
                            selected = selectedRoleTab == 1,
                            palette = peachPalette,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_tab_principal"),
                            onClick = { selectedRoleTab = 1; loginError = null }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleTile(
                            title = "Staff",
                            subtitle = "Teacher Login",
                            icon = Icons.Default.SupervisedUserCircle,
                            selected = selectedRoleTab == 2,
                            palette = mintPalette,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_tab_teacher"),
                            onClick = { selectedRoleTab = 2; loginError = null }
                        )
                        RoleTile(
                            title = "Student",
                            subtitle = "Parent + PIN",
                            icon = Icons.Default.FamilyRestroom,
                            selected = selectedRoleTab == 3,
                            palette = lavenderPalette,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_tab_parent"),
                            onClick = { selectedRoleTab = 3; loginError = null }
                        )
                    }
                }
            }

            // Active Role Login Form Card
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedRoleTab) {
                        0 -> {
                            Text(
                                text = "Master Admin / Franchise Owner",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Create multiple franchise schools, generate Franchise Admin (Principal) logins, track total students & royalties, and suspend/activate branches.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onLoginFranchiseOwner,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = skyPalette.buttonBg,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("demo_login_franchise_owner_button")
                            ) {
                                Text(
                                    text = "Enter Master Admin Panel",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = if (isSingleMode) "School Admin Login" else "Franchise Admin (Principal) Login",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = principalId,
                                onValueChange = { principalId = it; loginError = null },
                                label = { Text(if (isSingleMode) "Admin Email ID" else "Principal Login ID / Email") },
                                placeholder = { Text("e.g. admin@gmail.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("principal_email_input")
                            )
                            OutlinedTextField(
                                value = principalPassword,
                                onValueChange = { principalPassword = it; loginError = null },
                                label = { Text("Password") },
                                placeholder = { Text("Enter password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("principal_password_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginPrincipalCredentials(principalId, principalPassword)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = peachPalette.buttonBg,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("principal_login_submit_button")
                            ) {
                                Text(
                                    text = if (isSingleMode) "Sign In as Admin" else "Sign In as Franchise Admin",
                                    color = Color.White
                                )
                            }

                            if (schoolsList.isNotEmpty()) {
                                Text(
                                    text = if (isSingleMode) "Quick Login: Your School Admin" else "Quick Login: Franchise Schools",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    schoolsList.forEach { school ->
                                        QuickLoginRow(
                                            bg = peachPalette.bg,
                                            accent = peachPalette.accent,
                                            title = school.name,
                                            subtitle = "${school.principalEmail} • Pass: ${school.principalPassword}",
                                            actionLabel = if (school.isActive) "Login" else "Suspended",
                                            isSuspended = !school.isActive,
                                            testTag = "demo_principal_${school.id}",
                                            onClick = { loginError = onLoginPrincipalDirect(school) }
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = "Staff Login (Created by Admin)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = teacherId,
                                onValueChange = { teacherId = it; loginError = null },
                                label = { Text("Staff Email ID") },
                                placeholder = { Text("e.g. teacher@school.in") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("teacher_email_input")
                            )
                            OutlinedTextField(
                                value = teacherPassword,
                                onValueChange = { teacherPassword = it; loginError = null },
                                label = { Text("Password") },
                                placeholder = { Text("e.g. teach123") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("teacher_password_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginTeacherCredentials(teacherId, teacherPassword)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = mintPalette.buttonBg,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("teacher_login_submit_button")
                            ) {
                                Text("Sign In as Staff", color = Color.White)
                            }

                            if (staffList.isEmpty()) {
                                Surface(
                                    color = mintPalette.bg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Abhi koi staff email ID nahi bani hai. Pehle Admin login karein → Home → Teacher Management me jaakar Staff email ID banayein.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "Quick Staff Logins",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    staffList.take(3).forEach { teacher ->
                                        QuickLoginRow(
                                            bg = mintPalette.bg,
                                            accent = mintPalette.accent,
                                            title = "${teacher.name} (${teacher.assignedBatch})",
                                            subtitle = "${teacher.email} • ${teacher.password}",
                                            actionLabel = "Login",
                                            testTag = "demo_teacher_${teacher.id}",
                                            onClick = { loginError = onLoginTeacherDirect(teacher) }
                                        )
                                    }
                                }
                            }
                        }

                        3 -> {
                            Text(
                                text = "Student / Parent Portal Login",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = parentPhone,
                                onValueChange = { parentPhone = it; loginError = null },
                                label = { Text("Parent Mobile Number") },
                                placeholder = { Text("e.g. 9829011223") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("parent_phone_input")
                            )
                            OutlinedTextField(
                                value = parentPin,
                                onValueChange = { if (it.length <= 4) { parentPin = it; loginError = null } },
                                label = { Text("4-Digit PIN") },
                                placeholder = { Text("e.g. 1234") },
                                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("parent_pin_input")
                            )
                            if (loginError != null) {
                                Text(
                                    text = loginError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                onClick = {
                                    loginError = onLoginParentCredentials(parentPhone, parentPin)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = lavenderPalette.buttonBg,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("parent_login_submit_button")
                            ) {
                                Text("Sign In to Student Portal", color = Color.White)
                            }

                            if (studentList.isEmpty()) {
                                Surface(
                                    color = lavenderPalette.bg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Abhi koi student enrolled nahi hai. Pehle Admin login karke Students tab me admission karein.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "Quick Student / Parent Logins",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    studentList.take(3).forEach { student ->
                                        Surface(
                                            color = lavenderPalette.bg,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, lavenderPalette.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                                .clickable { onLoginParentStudent(student) }
                                                .testTag("demo_child_${student.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(lavenderPalette.accent.copy(alpha = 0.18f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.ChildCare,
                                                            contentDescription = null,
                                                            tint = lavenderPalette.accent,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Column {
                                                        Text(
                                                            text = "${student.name} (${student.batch})",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = "${student.parentPhone} • PIN ${student.parentPin}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Open",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = lavenderPalette.accent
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

            if (state.googleEmail.isNotBlank()) {
                Text(
                    text = "Cloud Vault: ${state.googleEmail}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ContactFooter(settings = state.settings)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CompactRolePill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    palette: RolePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) palette.bg else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.accent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    palette: RolePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) palette.bg else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.accent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickLoginRow(
    bg: Color,
    accent: Color,
    title: String,
    subtitle: String,
    actionLabel: String,
    isSuspended: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isSuspended) {
                        StatusPill(status = "DUE")
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSuspended) MaterialTheme.colorScheme.error else accent
            )
        }
    }
}

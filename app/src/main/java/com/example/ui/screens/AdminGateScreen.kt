package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariEmerald
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite

@Composable
fun AdminGateScreen(
    userEmail: String,
    isAdmin: Boolean,
    adminVerified: Boolean,
    onVerifyRole: ((Boolean) -> Unit) -> Unit,
    onEnterDashboard: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var checking by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ZafariWhite)
            }
            Text("ADMIN ACCESS GATE", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, if (isAdmin) ZafariRed else ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(if (isAdmin) ZafariEmerald.copy(alpha = 0.16f) else ZafariRedDeep.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isAdmin) ZafariEmerald else ZafariRedBright,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = if (isAdmin) "ADMINISTRATOR VERIFIED" else "RESTRICTED PORTAL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ZafariWhite,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isAdmin) {
                            "Signed in as $userEmail with verified administrator privileges. All mutations are enforced by Firestore security rules and logged in audit_logs."
                        } else {
                            "Signed in as $userEmail. This account does not have administrator privileges. Admin access is granted strictly via server-side RBAC in Firestore."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZafariMuted,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ZafariBlack.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, ZafariRedBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Zero hardcoded passwords • Server-verified RBAC",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZafariWhite
                            )
                        }
                    }

                    if (!adminVerified || checking) {
                        CircularProgressIndicator(color = ZafariRedBright, modifier = Modifier.size(28.dp))
                    } else if (isAdmin) {
                        Button(
                            onClick = onEnterDashboard,
                            colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enter_admin_dashboard_button")
                        ) {
                            Text("OPEN ADMIN STUDIO", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                checking = true
                                onVerifyRole { checking = false }
                            },
                            border = BorderStroke(1.dp, ZafariRedBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("RE-CHECK ADMIN ROLE", color = ZafariWhite, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = onBack,
                        border = BorderStroke(1.dp, ZafariRedBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("RETURN TO APP", color = ZafariMuted, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

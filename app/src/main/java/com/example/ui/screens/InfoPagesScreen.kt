package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InfoPage
import com.example.ui.components.ToolSectionCard
import com.example.ui.components.ValidationBanner
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Sky100
import com.example.ui.theme.Sky50

@Composable
fun InfoPagesScreen(
    currentPage: InfoPage,
    onSelectPage: (InfoPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = InfoPage.entries
    val selectedIndex = pages.indexOf(currentPage).coerceAtLeast(0)

    Column(modifier = modifier.fillMaxWidth()) {
        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            pages.forEach { page ->
                Tab(
                    selected = page == currentPage,
                    onClick = { onSelectPage(page) },
                    text = {
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    modifier = Modifier.testTag("info_tab_${page.name.lowercase()}"),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (currentPage) {
                    InfoPage.ABOUT_US -> AboutUsContent()
                    InfoPage.CONTACT_US -> ContactUsContent()
                    InfoPage.PRIVACY_POLICY -> PrivacyPolicyContent()
                    InfoPage.TERMS_OF_SERVICE -> TermsOfServiceContent()
                }
            }
        }
    }
}

@Composable
private fun AboutUsContent() {
    ToolSectionCard(title = "About QuickSolve Tools") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = "QuickSolve Tools was built for students, shoppers, professionals, writers, and families across the United States and worldwide who want fast, reliable everyday math without clutter, paywalls, or login walls.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Every calculator — from Loan Amortization and US/Metric BMI to Exact Age, Business Day counting, and Unit Conversions — runs with transparent formulas and instant validation directly on your device.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }

    ToolSectionCard(title = "Why People Choose QuickSolve Tools") {
        FeatureHighlightRow("100% Free & No Login", "Open any tool and calculate right away — zero accounts required.")
        FeatureHighlightRow("Accurate Formulas", "Standard financial, health, and SI unit conversion constants.")
        FeatureHighlightRow("US & Worldwide Standards", "Supports both US Customary (ft, lbs, gal, °F) and Metric (cm, kg, L, °C) units.")
        FeatureHighlightRow("Clean & Distraction-Free", "No intrusive ads or cluttered popups.")
    }

    ToolSectionCard(title = "SEO & Metadata Overview") {
        Text(
            text = "Page Title",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.seo_page_title),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Meta Description",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.seo_meta_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ContactUsContent() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val supportEmail = "support@quicksolvetools.com"

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var submittedNote by remember { mutableStateOf<String?>(null) }
    var copiedEmail by remember { mutableStateOf(false) }

    fun validateAndCompose() {
        val trimmedEmail = email.trim()
        val emailRegex = Regex("""^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
        when {
            name.isBlank() -> {
                errorMessage = "Please enter your name."
                submittedNote = null
            }
            !emailRegex.matches(trimmedEmail) -> {
                errorMessage = "Please enter a valid email address."
                submittedNote = null
            }
            subject.isBlank() -> {
                errorMessage = "Please enter a subject."
                submittedNote = null
            }
            message.trim().length < 10 -> {
                errorMessage = "Please enter a message of at least 10 characters."
                submittedNote = null
            }
            else -> {
                errorMessage = null
                val body = "From: ${name.trim()} (${trimmedEmail})\n\n${message.trim()}"
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$supportEmail")
                    putExtra(Intent.EXTRA_SUBJECT, "[QuickSolve Tools] ${subject.trim()}")
                    putExtra(Intent.EXTRA_TEXT, body)
                }
                val launched = runCatching {
                    context.startActivity(Intent.createChooser(intent, "Send message via Email"))
                    true
                }.getOrDefault(false)

                submittedNote = if (launched) {
                    "Message prepared for your email app ($supportEmail)."
                } else {
                    "Your message is validated and ready! Copy our email below to send from your preferred mail client."
                }
            }
        }
    }

    ToolSectionCard(title = "Contact QuickSolve Tools") {
        Text(
            text = "Have a suggestion for a new calculator, spotted an edge case, or want to reach our team? Send us a note anytime.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Surface(
            color = Sky50,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Sky100),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = supportEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(supportEmail))
                        copiedEmail = true
                    },
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy email",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copiedEmail) "Copied" else "Copy")
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Name") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("contact_name_input"),
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("contact_email_input"),
        )
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("contact_subject_input"),
        )
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("contact_message_input"),
        )

        ValidationBanner(message = errorMessage)

        submittedNote?.let { note ->
            Surface(
                color = Emerald100,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("contact_success_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Emerald600)
                    Text(note, style = MaterialTheme.typography.bodyMedium, color = Emerald600)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = ::validateAndCompose,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("contact_send_button"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.MailOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Message")
            }
            OutlinedButton(
                onClick = {
                    name = ""
                    email = ""
                    subject = ""
                    message = ""
                    errorMessage = null
                    submittedNote = null
                },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Reset")
            }
        }
    }
}

@Composable
private fun PrivacyPolicyContent() {
    ToolSectionCard(title = "Privacy Policy") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(
                text = "Last Updated: November 2026",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PolicySection(
            heading = "1. On-Device Processing Only",
            body = "All calculations, text analysis (Word Counter and Character Counter), date arithmetic, and unit conversions are performed strictly locally on your device. Your inputs are never uploaded to any external server.",
        )
        PolicySection(
            heading = "2. No Accounts or Personal Data Collection",
            body = "QuickSolve Tools does not require registration or login. We do not collect, store, sell, or share personal information, browsing histories, or calculation inputs.",
        )
        PolicySection(
            heading = "3. Zero Tracking & No Third-Party Ad Networks",
            body = "We do not include third-party advertising SDKs, behavioral trackers, or analytics profiles.",
        )
        PolicySection(
            heading = "4. Contact Messages",
            body = "If you choose to email us via the Contact Us page, your message is sent using your own email application directly to support@quicksolvetools.com solely to respond to your inquiry.",
        )
    }
}

@Composable
private fun TermsOfServiceContent() {
    ToolSectionCard(title = "Terms of Service") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(
                text = "Effective: November 2026",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PolicySection(
            heading = "1. Acceptance of Terms",
            body = "By using QuickSolve Tools, you agree to these Terms of Service. All 10 calculators and utilities are provided free of charge for personal, educational, and everyday informational use.",
        )
        PolicySection(
            heading = "2. Informational & Educational Disclaimer",
            body = "While QuickSolve Tools uses standard mathematical, financial, and health formulas, results are provided for informational purposes only and do not constitute medical, legal, tax, or financial advice. Consult qualified professionals before making major health or financial decisions.",
        )
        PolicySection(
            heading = "3. Accuracy & Availability",
            body = "We strive for precision across every calculator and unit conversion. However, tools are provided 'as is' without warranties of any kind regarding completeness or fitness for a specific regulated purpose.",
        )
        PolicySection(
            heading = "4. Fair Use",
            body = "You may freely use QuickSolve Tools for everyday calculations without restriction.",
        )
    }
}

@Composable
private fun FeatureHighlightRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp).padding(top = 2.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PolicySection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

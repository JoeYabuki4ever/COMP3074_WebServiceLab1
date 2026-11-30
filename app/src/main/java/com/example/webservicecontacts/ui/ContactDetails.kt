package com.example.webservicecontacts.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.webservicecontacts.model.User

@Composable
fun ContactDetails(user: User) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(user.name, style = MaterialTheme.typography.headlineMedium)
        Field("ID", user.id.toString())
        Field("Username", user.username)
        Field("Email", user.email)
        Column(Modifier.fillMaxWidth().clickable(
            role = Role.Button,
            onClickLabel = "Open phone dialer"
        ) { dialPhoneNumber(context, user.phone) }.heightIn(min = 48.dp)) {
            Text("Phone", style = MaterialTheme.typography.labelMedium)
            Text(user.phone, color = MaterialTheme.colorScheme.primary)
        }
        Field("Website", user.website)
        Section("Address")
        Field("Street", user.address.street)
        Field("Suite", user.address.suite)
        Field("City", user.address.city)
        Field("Zip code", user.address.zipcode)
        Field("Latitude", user.address.geo.lat)
        Field("Longitude", user.address.geo.lng)
        Section("Company")
        Field("Name", user.company.name)
        Field("Catch phrase", user.company.catchPhrase)
        Field("Business", user.company.bs)
    }
}

@Composable
private fun Field(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Section(title: String) {
    HorizontalDivider()
    Text(title, style = MaterialTheme.typography.titleLarge)
}

private fun dialPhoneNumber(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
    if (intent.resolveActivity(context.packageManager) != null) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // The dialer may have become unavailable since the lookup.
        }
    }
    Toast.makeText(context, "No phone dialer is available on this device.", Toast.LENGTH_LONG).show()
}

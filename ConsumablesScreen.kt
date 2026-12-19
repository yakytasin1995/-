package com.garagepro.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.garagepro.app.data.Consumable
import com.garagepro.app.ui.Vm
import com.garagepro.app.util.Format
import com.garagepro.app.util.OcrParser
import com.garagepro.app.vmFactory
import java.time.LocalDate

private const val SOON_DAYS = 60

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumablesScreen(
    onAddManual: () -> Unit,
    onScanLabel: () -> Unit,
    onEdit: (Long) -> Unit,
    vm: Vm = viewModel(factory = vmFactory)
) {
    val allItems by vm.consumables.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }

    val filtered = allItems.filter { item ->
        (selectedCategory == "Все" || item.category == selectedCategory) &&
            (searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.brand.contains(searchQuery, ignoreCase = true) ||
                item.location.contains(searchQuery, ignoreCase = true))
    }.sortedWith(
        compareByDescending<Consumable> { it.expiryDate() != null }
            .thenBy { it.expiryDate() ?: LocalDate.MAX }
    )

    val expiredCount = allItems.count {
        val exp = it.expiryDate()
        exp != null && !exp.isAfter(LocalDate.now())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Склад / расходники")
                        if (expiredCount > 0) {
                            Spacer(Modifier.width(8.dp))
                            Badge { Text(expiredCount.toString()) }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FloatingActionButton(onClick = onScanLabel) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = "Сфотографировать этикетку")
                }
                ExtendedFloatingActionButton(
                    onClick = onAddManual,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Добавить") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Поиск: название, бренд, гараж…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Все") .plus(OcrParser.CATEGORIES).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (allItems.isEmpty()) "Склад пуст. Добавьте первую позицию\nили сфотографируйте этикетку."
                            else "Ничего не найдено по этому фильтру.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        ConsumableCard(item, onClick = { onEdit(item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsumableCard(item: Consumable, onClick: () -> Unit) {
    val expiry = item.expiryDate()
    val today = LocalDate.now()
    val statusText: String
    val statusColor: Color
    val showWarning: Boolean
    when {
        expiry == null -> {
            statusText = "Бессрочно"
            statusColor = MaterialTheme.colorScheme.onSurfaceVariant
            showWarning = false
        }
        !expiry.isAfter(today) -> {
            val days = Format.daysUntil(expiry)
            statusText = "Просрочен (${Format.date(expiry)}, ${-days} дн. назад)"
            statusColor = MaterialTheme.colorScheme.error
            showWarning = true
        }
        Format.daysUntil(expiry) <= SOON_DAYS -> {
            statusText = "Годен до ${Format.date(expiry)} · осталось ${Format.daysUntil(expiry)} дн."
            statusColor = Color(0xFFF9A825)
            showWarning = true
        }
        else -> {
            statusText = "Годен до ${Format.date(expiry)}"
            statusColor = MaterialTheme.colorScheme.onSurfaceVariant
            showWarning = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val subtitle = listOfNotNull(
                        item.brand.ifBlank { null },
                        item.volume.ifBlank { null },
                        "кол-во: ${trimDouble(item.quantity)}",
                        item.location.ifBlank { null }
                    ).joinToString(" · ")
                    if (subtitle.isNotBlank()) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (showWarning) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = statusColor
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryChip(item.category)
                Spacer(Modifier.width(8.dp))
                Text(
                    statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(text: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun trimDouble(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

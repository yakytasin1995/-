package com.garagepro.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.garagepro.app.data.Consumable
import com.garagepro.app.ui.Vm
import com.garagepro.app.util.Format
import com.garagepro.app.util.OcrParser
import com.garagepro.app.vmFactory
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumableEditScreen(
    consumableId: Long?,
    ocrJson: String?,
    onBack: () -> Unit,
    vm: Vm = viewModel(factory = vmFactory)
) {
    var loaded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Другое") }
    var brand by remember { mutableStateOf("") }
    var volume by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("1") }
    var purchaseDateText by remember { mutableStateOf(Format.date(Format.today())) }
    var shelfLifeText by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var dateError by remember { mutableStateOf(false) }
    var existing: Consumable? by remember { mutableStateOf<Consumable?>(null) }

    LaunchedEffect(consumableId, ocrJson) {
        if (consumableId != null) {
            val item = vm.getConsumable(consumableId)
            existing = item
            item?.let {
                name = it.name
                category = it.category
                brand = it.brand
                volume = it.volume
                quantityText = trimNum(it.quantity)
                purchaseDateText = Format.date(it.purchaseDate)
                shelfLifeText = it.shelfLifeMonths?.toString() ?: ""
                location = it.location
                note = it.note
            }
        } else if (ocrJson != null) {
            // Предзаполнение из фото этикетки
            try {
                val j = JSONObject(ocrJson)
                name = j.optString("name")
                val cat = j.optString("category")
                if (cat.isNotBlank()) category = cat
                volume = j.optString("volume")
            } catch (_: Exception) {
            }
        }
        loaded = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (consumableId == null) "Новая позиция" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    existing?.let { item ->
                        IconButton(onClick = {
                            vm.deleteConsumable(item)
                            onBack()
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!loaded) {
                Text("Загрузка…")
                return@Column
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Категория", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OcrParser.CATEGORIES.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Бренд") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = volume,
                    onValueChange = { volume = it },
                    label = { Text("Объём (0,4 л)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Количество") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Гараж / место") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = purchaseDateText,
                    onValueChange = { purchaseDateText = it; dateError = false },
                    label = { Text("Дата покупки") },
                    singleLine = true,
                    isError = dateError,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = shelfLifeText,
                    onValueChange = { shelfLifeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Срок хранения, мес.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            if (shelfLifeText.isBlank()) {
                Text(
                    "Пусто — считается бессрочным хранением",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Заметка (колер, № партии…)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val date = Format.parseDate(purchaseDateText)
                    if (date == null) {
                        dateError = true
                        return@Button
                    }
                    val base = existing
                    vm.saveConsumable(
                        Consumable(
                            id = base?.id ?: 0,
                            name = name.trim(),
                            category = category,
                            brand = brand.trim(),
                            volume = volume.trim(),
                            quantity = Format.parseDouble(quantityText) ?: 1.0,
                            purchaseDate = date,
                            shelfLifeMonths = Format.parseInt(shelfLifeText),
                            location = location.trim(),
                            note = note.trim()
                        )
                    )
                    onBack()
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить")
            }
        }
    }
}

private fun trimNum(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

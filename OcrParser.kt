package com.garagepro.app.util

import org.json.JSONObject

/**
 * Разбор текста с этикетки, распознанного ML Kit.
 * Подставляет название, категорию и объём — пользователь подтверждает перед сохранением.
 */
object OcrParser {

    val CATEGORIES = listOf(
        "Краска", "Грунт", "Лак", "Растворитель", "Шпатлёвка", "Абразив",
        "Масло", "Смазка", "Топливо", "Антикор", "Клей/герметик", "Другое"
    )

    private val keywords: List<Pair<List<String>, String>> = listOf(
        listOf("грунт", "primer") to "Грунт",
        listOf("лак", "lacquer", "varnish", "clearcoat") to "Лак",
        listOf("краск", "эмаль", "paint", "enamel", "basecoat") to "Краска",
        listOf("растворит", "разбавит", "thinner", "solvent") to "Растворитель",
        listOf("шпатл", "fill") to "Шпатлёвка",
        listOf("наждач", "абразив", "шкурк", "abrasive", "sandpaper", "paper") to "Абразив",
        listOf("масло", "oil", "моторн") to "Масло",
        listOf("смазк", "grease", "lube") to "Смазка",
        listOf("бензин", "дизел", "топливо", "fuel", "petrol", "gasoil") to "Топливо",
        listOf("антикор", "корроз") to "Антикор",
        listOf("герметик", "клей", "sealant", "adhesive") to "Клей/герметик"
    )

    private val volumeRegex =
        Regex("""(\d+[.,]?\d*)\s*(мл|ml|л|литр\w*|кг|kg)""", RegexOption.IGNORE_CASE)

    /** Результат разбора в виде JSON-строки для передачи между экранами. */
    fun parseToJson(text: String): String {
        val lower = text.lowercase()

        var category = "Другое"
        for ((keys, cat) in keywords) {
            if (keys.any { lower.contains(it) }) {
                category = cat
                break
            }
        }

        val volume = volumeRegex.find(text)?.let { match ->
            val num = match.groupValues[1].replace(",", ".")
            val unitRaw = match.groupValues[2].lowercase()
            val unit = when {
                unitRaw.startsWith("л") -> "л"
                unitRaw == "мл" || unitRaw == "ml" -> "мл"
                else -> "кг"
            }
            "$num $unit"
        } ?: ""

        val name = text.lines()
            .map { it.trim() }
            .firstOrNull { line ->
                line.length >= 4 &&
                    !line.contains(volumeRegex) &&
                    !line.contains(Regex("""\d{2}[.,]\d{2}[.,]\d{2,4}""")) &&
                    !line.contains(Regex("""\d{3,}"""))
            }
            ?.take(50) ?: ""

        return JSONObject()
            .put("name", name)
            .put("category", category)
            .put("volume", volume)
            .toString()
    }
}

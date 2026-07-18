package de.mts.cardkeeper.ocr

import de.mts.cardkeeper.data.BusinessCard

object CardParser {
    private val emailRegex = Regex("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", RegexOption.IGNORE_CASE)
    private val webRegex = Regex("(?:https?://)?(?:www\\.)?[a-z0-9.-]+\\.[a-z]{2,}(?:/\\S*)?", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex("(?:\\+|00)?\\d[\\d ()/.-]{6,}\\d")
    private val postalRegex = Regex("\\b\\d{5}\\b")
    private val titleWords = listOf(
        "geschäftsführer", "director", "manager", "leiter", "head of", "sales", "vertrieb",
        "engineer", "ingenieur", "consultant", "beratung", "owner", "inhaber", "ceo", "cto"
    )

    fun parse(rawText: String, imagePath: String): BusinessCard {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        val email = emailRegex.find(rawText)?.value.orEmpty()
        val website = webRegex.findAll(rawText)
            .map { it.value.trimEnd('.', ',') }
            .firstOrNull { !it.contains("@") && !it.matches(Regex(".*\\d{5}.*")) }
            .orEmpty()

        val phones = phoneRegex.findAll(rawText)
            .map { normalizePhone(it.value) }
            .distinct()
            .toList()

        val title = lines.firstOrNull { line -> titleWords.any { line.contains(it, ignoreCase = true) } }.orEmpty()
        val name = guessName(lines, email, title)
        val company = guessCompany(lines, name, title, email, website)
        val address = guessAddress(lines)

        return BusinessCard(
            fullName = name,
            company = company,
            jobTitle = title,
            phone = phones.getOrNull(0).orEmpty(),
            mobile = phones.getOrNull(1).orEmpty(),
            email = email,
            website = website,
            address = address,
            rawText = rawText,
            imagePath = imagePath
        )
    }

    private fun normalizePhone(value: String): String = value
        .replace(Regex("\\s+"), " ")
        .trim()
        .removeSuffix(".")

    private fun guessName(lines: List<String>, email: String, title: String): String {
        val candidates = lines.take(6).filter { line ->
            line != title &&
                !line.contains("@") &&
                !webRegex.matches(line) &&
                !phoneRegex.containsMatchIn(line) &&
                !postalRegex.containsMatchIn(line) &&
                line.length in 4..45 &&
                line.split(Regex("\\s+")).size in 2..4 &&
                line.count { it.isDigit() } == 0
        }
        val emailPrefix = email.substringBefore('@').replace('.', ' ').replace('-', ' ')
        return candidates.maxByOrNull { candidate ->
            candidate.split(Regex("\\s+")).count { emailPrefix.contains(it, ignoreCase = true) } * 10 +
                candidate.count { it.isUpperCase() }
        }.orEmpty()
    }

    private fun guessCompany(
        lines: List<String>,
        name: String,
        title: String,
        email: String,
        website: String
    ): String {
        val legalForms = listOf("gmbh", "ag", "kg", "ug", "ltd", "inc", "group", "solutions", "services")
        return lines.firstOrNull { line -> legalForms.any { line.contains(it, ignoreCase = true) } }
            ?: lines.firstOrNull { line ->
                line != name && line != title && !line.contains(email) && !line.contains(website) &&
                    !phoneRegex.containsMatchIn(line) && !postalRegex.containsMatchIn(line) && line.length in 3..55
            }.orEmpty()
    }

    private fun guessAddress(lines: List<String>): String {
        val start = lines.indexOfFirst { postalRegex.containsMatchIn(it) }
        if (start < 0) return ""
        return lines.subList(maxOf(0, start - 1), minOf(lines.size, start + 2)).joinToString(", ")
    }
}

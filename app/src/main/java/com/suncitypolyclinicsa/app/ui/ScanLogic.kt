package com.suncitypolyclinicsa.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.suncitypolyclinicsa.app.data.ClinicData
import com.suncitypolyclinicsa.app.data.MedicineCatalogItem
import com.suncitypolyclinicsa.app.data.MedicineDose
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** v2.2: prescription scan — on-device OCR (ML Kit, bundled model, works
 *  offline) + matching against the medicine catalogue. Matching runs
 *  against the SAMPLE catalogue in demo until the clinic provides its
 *  real formulary — the UI always labels it as such. */

// ---- Photo storage (on-device demo; real cloud upload = Phase C) ----

fun scansDir(context: Context): File = File(context.filesDir, "scans").apply { mkdirs() }

/** Saves a camera bitmap as JPEG and returns the file name. */
fun saveScanPhoto(context: Context, bitmap: Bitmap, fileName: String): String {
    val file = File(scansDir(context), fileName)
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
    }
    return fileName
}

fun loadScanBitmap(context: Context, fileName: String): Bitmap? {
    val file = File(scansDir(context), fileName)
    return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
}

/** Downscale so OCR stays fast on big camera photos (max side 1600px). */
fun downscaleForOcr(bitmap: Bitmap, maxSide: Int = 1600): Bitmap {
    val longest = maxOf(bitmap.width, bitmap.height)
    if (longest <= maxSide) return bitmap
    val scale = maxSide.toFloat() / longest
    return Bitmap.createScaledBitmap(
        bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true
    )
}

// ---- On-device OCR (ML Kit Text Recognition, Latin script) ----

suspend fun recognizeText(bitmap: Bitmap): String =
    kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(downscaleForOcr(bitmap), 0))
            .addOnSuccessListener { visionText ->
                runCatching { recognizer.close() }
                if (cont.isActive) cont.resume(visionText.text)
            }
            .addOnFailureListener { e ->
                runCatching { recognizer.close() }
                if (cont.isActive) cont.resumeWithException(e)
            }
    }

// ---- Medicine matching ----

/** A matched medicine: the full structured dose when the name appears in
 *  a demo prescription (schedule known), otherwise the catalogue entry
 *  only (dose schedule unknown in demo — the UI says "ask the pharmacist"). */
data class MatchedMedicine(
    val displayName: String,
    val dose: MedicineDose?,          // null when only the catalogue knows it
    val catalogItem: MedicineCatalogItem
)

data class OcrMatchResult(
    val rawText: String,
    val matched: List<MatchedMedicine>,
    val unmatchedLines: List<String>
)

private fun normalize(text: String): String =
    text.lowercase()
        .replace(Regex("[^a-z0-9\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

/** "Paracetamol 500mg" -> "paracetamol"; "Iron tablet" -> "iron". */
private fun baseName(name: String): String {
    val lower = name.lowercase()
    return lower
        .replace(Regex("\\d+(\\.\\d+)?\\s*(mg|g|iu|ml|mcg|%)"), " ")
        .replace(Regex("\\b(tablet|tablets|capsule|capsules|syrup|sachet|drops|cream|ointment|injection|vial)\\b"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun containsWord(haystack: String, needle: String): Boolean {
    if (needle.isBlank()) return false
    // Single short words (ORS, iron) need word boundaries; longer names
    // match as a phrase anywhere in the text.
    return if (' ' in needle) needle in haystack
    else Regex("\\b${Regex.escape(needle)}\\b").containsMatchIn(haystack)
}

/** Matches the OCR text against the clinic's medicine data. Lines that
 *  match nothing are returned for manual review — never silently dropped. */
fun matchMedicines(ocrText: String): OcrMatchResult {
    val norm = normalize(ocrText)
    val matched = mutableListOf<MatchedMedicine>()
    val seen = mutableSetOf<String>()

    // 1) Full schedules first: medicines that appear in a demo prescription.
    for (rx in ClinicData.samplePrescriptions) {
        for (dose in rx.medicines) {
            val base = baseName(dose.name)
            if (base in seen) continue
            if (containsWord(norm, base)) {
                seen.add(base)
                matched.add(
                    MatchedMedicine(
                        displayName = dose.name,
                        dose = dose,
                        catalogItem = MedicineCatalogItem(dose.name, dose.form)
                    )
                )
            }
        }
    }
    // 2) Catalogue-only medicines (name/form known, no dose schedule).
    for (item in ClinicData.sampleMedicines) {
        val base = baseName(item.name)
        if (base in seen) continue
        if (containsWord(norm, base)) {
            seen.add(base)
            matched.add(MatchedMedicine(displayName = item.name, dose = null, catalogItem = item))
        }
    }

    // 3) Unmatched lines for manual review: non-empty OCR lines that do
    //    not contain any matched medicine name, capped at 12 lines.
    val matchedBases = seen.toList()
    val unmatched = ocrText.lines()
        .map { it.trim() }
        .filter { line ->
            line.length >= 3 &&
                matchedBases.none { base -> containsWord(normalize(line), base) }
        }
        .distinct()
        .take(12)

    return OcrMatchResult(rawText = ocrText, matched = matched, unmatchedLines = unmatched)
}

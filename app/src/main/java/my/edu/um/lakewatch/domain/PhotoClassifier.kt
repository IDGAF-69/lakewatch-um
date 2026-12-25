package my.edu.um.lakewatch.domain

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class SuggestedLabel(val label: String, val confidence: Float)

/** Result distinguishes "model ran, nothing found" from "model failed". */
data class ClassificationResult(
    val labels: List<SuggestedLabel>,
    val failed: Boolean = false
)

/**
 * AI photo screening (Module 3). On-device inference keeps the flow offline-capable (NFR2)
 * and needs no API key. The classifier only suggests; the observer confirms/corrects (FR3.2),
 * and confirmed labels are stored with status tracking (FR3.3). Suggestions are never
 * auto-confirmed: the observer must tick each label before it affects the score.
 */
interface PhotoClassifier {
    suspend fun classify(context: Context, photoUri: Uri): ClassificationResult
}

/**
 * ML Kit Image Labeling (bundled model) with a mapping from its generic labels to
 * LakeWatch litter/pollution categories. Threshold is 0.30: field testing showed the
 * generic model rarely reaches 0.50 on litter in cluttered bank scenes, so obvious
 * bottles/trash were missed. The observer confirmation step guards precision.
 * This is a screening aid, not a water-quality measurement.
 */
class MlKitPhotoClassifier : PhotoClassifier {

    companion object { const val CONFIDENCE_THRESHOLD = 0.30f }

    // ML Kit label text (lowercase, substring match) -> LakeWatch category.
    // Order matters: more specific keys first. Bare "water" is deliberately NOT
    // mapped: every lakeside photo contains water, so it would always fire.
    private val categoryMap = listOf(
        "water bottle" to "plastic_bottle",
        "plastic bottle" to "plastic_bottle",
        "bottle" to "plastic_bottle",
        "plastic bag" to "plastic_item",
        "plastic" to "plastic_item",
        "packaging" to "plastic_item",
        "container" to "plastic_item",
        "cup" to "litter",
        "tin can" to "metal_can",
        "can" to "metal_can",
        "metal" to "metal_can",
        "aluminium" to "metal_can",
        "aluminum" to "metal_can",
        "cardboard" to "litter",
        "paper" to "litter",
        "glass" to "litter",
        "tyre" to "litter",
        "tire" to "litter",
        "bucket" to "litter",
        "barrel" to "litter",
        "debris" to "litter",
        "junk" to "litter",
        "scrap" to "litter",
        "trash" to "litter",
        "garbage" to "litter",
        "litter" to "litter",
        "waste" to "litter",
        "foam" to "foam",
        "bubble" to "foam",
        "algae" to "algae",
        "pollution" to "pollution_sign",
        "oil" to "pollution_sign",
        "rust" to "pollution_sign"
    )

    private fun mapLabel(text: String): String? {
        val lower = text.lowercase()
        return categoryMap.firstOrNull { (key, _) ->
            if (key.length <= 3) Regex("\\b" + Regex.escape(key) + "\\b").containsMatchIn(lower)
            else key in lower
        }?.second
    }

    override suspend fun classify(context: Context, photoUri: Uri): ClassificationResult {
        val image = try {
            InputImage.fromFilePath(context, photoUri)
        } catch (e: Exception) {
            return ClassificationResult(emptyList(), failed = true)
        }
        val labeler = ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(CONFIDENCE_THRESHOLD).build()
        )
        return suspendCancellableCoroutine { cont ->
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    val mapped = labels.mapNotNull { label ->
                        mapLabel(label.text)?.let { category ->
                            SuggestedLabel(category, label.confidence)
                        }
                    }.groupBy { it.label }
                        .map { (_, group) -> group.maxByOrNull { it.confidence }!! }
                        .sortedByDescending { it.confidence }
                    if (cont.isActive) cont.resume(ClassificationResult(mapped))
                }
                .addOnFailureListener {
                    if (cont.isActive)
                        cont.resume(ClassificationResult(emptyList(), failed = true))
                }
                .addOnCompleteListener { labeler.close() }
        }
    }
}

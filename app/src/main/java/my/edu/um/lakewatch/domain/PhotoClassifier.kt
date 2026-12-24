package my.edu.um.lakewatch.domain

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class SuggestedLabel(val label: String, val confidence: Float)

/**
 * AI photo screening (Module 3). On-device inference keeps the flow offline-capable (NFR2)
 * and needs no API key. The classifier only suggests; the observer confirms/corrects (FR3.2),
 * and confirmed labels are stored with status tracking (FR3.3).
 */
interface PhotoClassifier {
    suspend fun classify(context: Context, photoUri: Uri): List<SuggestedLabel>
}

/**
 * ML Kit Image Labeling (bundled model) with a mapping from its generic labels to
 * LakeWatch litter/pollution categories. This is a screening aid, not a water-quality
 * measurement: accuracy must be evaluated on the team's labelled field photos and
 * reported honestly (precision/recall per category) in the Testing chapter.
 */
class MlKitPhotoClassifier : PhotoClassifier {

    // ML Kit label text (lowercase) -> LakeWatch category.
    private val categoryMap = mapOf(
        "plastic" to "plastic_item",
        "plastic bag" to "plastic_item",
        "bottle" to "plastic_bottle",
        "tin can" to "metal_can",
        "can" to "metal_can",
        "foam" to "foam",
        "algae" to "algae",
        "pollution" to "pollution_sign",
        "litter" to "litter",
        "waste" to "litter",
        "garbage" to "litter"
    )

    override suspend fun classify(context: Context, photoUri: Uri): List<SuggestedLabel> {
        val image = try {
            InputImage.fromFilePath(context, photoUri)
        } catch (e: Exception) {
            return emptyList()
        }
        val labeler = ImageLabeling.getClient(
            ImageLabelerOptions.Builder().setConfidenceThreshold(0.5f).build()
        )
        return suspendCancellableCoroutine { cont ->
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    val mapped = labels.mapNotNull { label ->
                        categoryMap[label.text.lowercase()]?.let { category ->
                            SuggestedLabel(category, label.confidence)
                        }
                    }.groupBy { it.label }
                        .map { (_, group) -> group.maxByOrNull { it.confidence }!! }
                        .sortedByDescending { it.confidence }
                    cont.resume(mapped)
                }
                .addOnFailureListener { cont.resume(emptyList()) }
                .addOnCompleteListener { labeler.close() }
        }
    }
}

package org.umn.projekutssemester5.feature.reports

import android.content.Context
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.umn.projekutssemester5.data.models.ReportEntity
import org.umn.projekutssemester5.data.models.ReportPayload
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.data.repositories.ImageRepository

data class SubmittedReport(
    val id: String,
    val statusLabel: String,
    val etaText: String,
    val locationShort: String,
    val priorityLabel: String,
    val volunteerName: String,
    val volunteerUnit: String,
    val volunteerDistance: String,
    val animalName: String = "Milo",
    val animalType: String = "Dog / Puppy",
    val conditionLabel: String = "Injured (Priority)",
    val notes: String = "Front paw limp",
    val imageUrl: String =
        "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=800&q=80",
    val reportedAt: String = "Today, 09:15 AM"
)

object ReportRepository {

    private val supabase = SupabaseConfig.client
    private val imageRepository = ImageRepository()

    val quickDescriptors = listOf(
        "Friendly",
        "Hiding",
        "Wears Collar",
        "Has Food",
        "Skittish"
    )

    val nearestUnit = RescueUnit(
        name = "Bogor Rescue Volunteer Unit",
        teamsNearby = "2 teams nearby",
        responseTime = "8–12 min"
    )

    private val submittedReports = linkedMapOf<String, SubmittedReport>()
    private var savedDraft: ReportUiState? = null

    /**
     * Menyimpan laporan baru ke database Supabase (tbl_reports)
     * dan meng-upload foto ke bucket report-images jika ada.
     */
    suspend fun submitReport( //fungsi asyncronus
        state: ReportUiState,
        context: Context? = null
    ): SubmittedReport {
        // 1. Upload foto ke Supabase Storage jika ada, sebelum insert data
        val uploadedImagePath: String? = if (context != null) { //karena butuh url foto untuk dimasukin ke payload
            imageRepository.uploadReportImage(
                context = context,
                bitmap = state.capturedBitmap,
                uri = state.pickedImageUri
            )
        } else null

        // 2. Siapkan DTO Payload untuk tabel tbl_reports, ari data form
        val payload = ReportPayload(
            animalType = state.animalLabel,
            condition = state.conditionLabel,
            locationTitle = state.locationTitle,
            locationSubtitle = state.locationSubtitle,
            latitude = state.latitude,
            longitude = state.longitude,
            locationAccuracy = state.locationAccuracy,
            notes = state.notes.ifBlank { null },
            contactPhone = state.contactPhone,
            contactEmail = state.contactEmail.ifBlank { null },
            image = uploadedImagePath,
            status = "In Progress"
        ) // untuk masukin ke tabel reports

        // 3. Insert ke database Supabase
        val inserted = supabase.from("tbl_reports")
            .insert(payload) { //kirim payload sebagai insert
                select() //setelah insert, balikin data row yg baru. default nya return null
            }
            .decodeSingle<ReportEntity>() //covert response json jadi satu objek reportentity

        // 4. Buat objek SubmittedReport untuk ditampilkan di halaman Report Sent & My Reports
        val publicImageUrl = uploadedImagePath?.let { imageRepository.getImageUrl(it) }
            ?: "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=800&q=80"

        val report = SubmittedReport(
            id = "PC-${inserted.reportId}",
            statusLabel = inserted.status,
            etaText = "Rescue unit is on the way",
            locationShort = state.locationTitle,
            priorityLabel = if (state.conditionLabel.contains("Injured", ignoreCase = true)) {
                "Urgent"
            } else {
                "Normal"
            },
            volunteerName = "Sarah Jenkins",
            volunteerUnit = "Northside Rapid Rescue Unit",
            volunteerDistance = "0.8 km away",
            animalName = if (state.animalLabel.contains("Dog", ignoreCase = true)) {
                "Milo"
            } else {
                "Rescue animal"
            },
            animalType = state.animalLabel,
            conditionLabel = state.conditionLabel,
            notes = state.notes.ifBlank { "No additional notes" },
            imageUrl = publicImageUrl,
            reportedAt = "Just now"
        )

        submittedReports[report.id] = report
        return report
    }

    /**
     * Membaca daftar laporan riil dari Supabase (tbl_reports)
     */
    suspend fun fetchReportsFromSupabase(): List<SubmittedReport> {
        return try { //
            val entities = supabase.from("tbl_reports")
                .select { //ambil semua row berdasarkan created_at yg terbaru
                    order(column = "created_at", order = Order.DESCENDING)
                }
                .decodeList<ReportEntity>() //decode di jadiin list

            entities.map { entity ->
                SubmittedReport(
                    id = "PC-${entity.reportId}",
                    statusLabel = entity.status,
                    etaText = "Rescue unit is on the way",
                    locationShort = entity.locationTitle,
                    priorityLabel = if (entity.condition.contains("Injured", true)) "Urgent" else "Normal",
                    volunteerName = "Sarah Jenkins",
                    volunteerUnit = "Northside Rapid Rescue Unit",
                    volunteerDistance = "0.8 km away",
                    animalName = if (entity.animalType.contains("Dog", true)) "Milo" else "Rescue animal",
                    animalType = entity.animalType,
                    conditionLabel = entity.condition,
                    notes = entity.notes ?: "No additional notes",
                    imageUrl = entity.image?.let { imageRepository.getImageUrl(it) }
                        ?: "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=800&q=80",
                    reportedAt = entity.createdAt ?: "Recently"
                )
            }.also { list ->
                list.forEach { submittedReports[it.id] = it }
            }
        } catch (e: Exception) {
            submittedReports.values.toList().asReversed()
        }
    }

    data class RescueUnit(
        val name: String,
        val teamsNearby: String,
        val responseTime: String
    )

    fun getReport(id: String): SubmittedReport =
        submittedReports[id] ?: SubmittedReport(
            id = id,
            statusLabel = "In Progress",
            etaText = "Rescue unit is on the way",
            locationShort = "Jl. Surya Kencana No. 42",
            priorityLabel = "Urgent",
            volunteerName = "Sarah Jenkins",
            volunteerUnit = "Northside Rapid Rescue Unit",
            volunteerDistance = "0.8 km away"
        )

    fun getReports(): List<SubmittedReport> =
        submittedReports.values.toList().asReversed()

    fun saveDraft(state: ReportUiState) {
        savedDraft = state
    }

    fun getDraft(): ReportUiState? =
        savedDraft
}

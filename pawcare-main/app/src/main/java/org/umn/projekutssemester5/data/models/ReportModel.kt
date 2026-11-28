package org.umn.projekutssemester5.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) untuk INSERT data laporan baru ke tabel tbl_reports di Supabase.
 */
@Serializable
data class ReportPayload(
    @SerialName("animal_type")
    val animalType: String,

    @SerialName("condition")
    val condition: String,

    @SerialName("location_title")
    val locationTitle: String,

    @SerialName("location_subtitle")
    val locationSubtitle: String? = null,

    @SerialName("latitude")
    val latitude: Double,

    @SerialName("longitude")
    val longitude: Double,

    @SerialName("location_accuracy")
    val locationAccuracy: String? = null,

    @SerialName("notes")
    val notes: String? = null,

    @SerialName("contact_phone")
    val contactPhone: String,

    @SerialName("contact_email")
    val contactEmail: String? = null,

    @SerialName("image")
    val image: String? = null,

    @SerialName("status")
    val status: String = "In Progress"
)

/**
 * Data model representasi baris data dari tbl_reports di Supabase (termasuk ID dan timestamp).
 */
@Serializable
data class ReportEntity(
    @SerialName("report_id")
    val reportId: Int,

    @SerialName("animal_type")
    val animalType: String,

    @SerialName("condition")
    val condition: String,

    @SerialName("location_title")
    val locationTitle: String,

    @SerialName("location_subtitle")
    val locationSubtitle: String? = null,

    @SerialName("latitude")
    val latitude: Double,

    @SerialName("longitude")
    val longitude: Double,

    @SerialName("location_accuracy")
    val locationAccuracy: String? = null,

    @SerialName("notes")
    val notes: String? = null,

    @SerialName("contact_phone")
    val contactPhone: String,

    @SerialName("contact_email")
    val contactEmail: String? = null,

    @SerialName("image")
    val image: String? = null,

    @SerialName("status")
    val status: String,

    @SerialName("created_at")
    val createdAt: String? = null
)

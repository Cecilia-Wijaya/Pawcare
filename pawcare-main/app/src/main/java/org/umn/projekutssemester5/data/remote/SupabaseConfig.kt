package org.umn.projekutssemester5.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.Json

object SupabaseConfig {
    //credential
    private const val SUPABASE_URL = "https://fznjfiuivovtgoamukgr.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_iefrAn9FMoPm_uMtpFtfQg_oxpFw62f"
    //satu instance client, semua fitur app pakai object client
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(plugin = Auth) //aktifin fitur login/regis
        defaultSerializer = KotlinXSerializer( //json hasil http di convert jdi kotlin
            Json {
                ignoreUnknownKeys = true //api balikin field yg gada di model ke kotlin, dan di skip
                explicitNulls = false
            }
        )
        install(plugin = Postgrest) //install query tabel
        install(plugin = Storage) //ini aktifin fitur upload/download
    }
}

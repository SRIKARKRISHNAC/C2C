package com.c2c.repository

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseModule {
    private const val SUPABASE_URL = "https://redntalzgaodmzltnjju.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_ARqoRLxV80BQeQ6su79uKQ_USiAj0oY"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth) {
            scheme = "c2c"
            host = "login-callback"
        }
        install(Postgrest)
        install(Realtime)
        install(Storage)
    }
}

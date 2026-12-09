package com.foxxy.lightcode.core.security

/**
 * Local-only developer demo account. It exists only in debug builds and is
 * explicitly labelled as unverified in the Developer Panel. Production builds
 * must verify the developer role through a backend.
 */
object DebugDemoAccount {
    const val USERNAME = "foxxy.dev"
    const val EMAIL = "dev@lightcode.local"
    const val PASSWORD = "LightCode#Demo2026"
    const val RECOVERY_CODE = "LC-DEMO-DEV1-LOCAL"
}

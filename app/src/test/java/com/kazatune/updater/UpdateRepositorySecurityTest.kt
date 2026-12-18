package com.kazatune.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateRepositorySecurityTest {

    @Test
    fun `trusted download url accepts official github hosts over https`() {
        assertTrue(UpdateRepository.isTrustedDownloadUrl("https://github.com/Roixal/Kazatune/releases/download/v1.1.6/Skim.apk"))
        assertTrue(UpdateRepository.isTrustedDownloadUrl("https://objects.githubusercontent.com/github-production-release-asset/123.apk"))
        assertTrue(UpdateRepository.isTrustedDownloadUrl("https://release-assets.githubusercontent.com/app.apk"))
    }

    @Test
    fun `trusted download url rejects spoofed hosts, userinfo, and cleartext http`() {
        assertFalse(UpdateRepository.isTrustedDownloadUrl("https://evil.com/github.com/Skim.apk"))
        assertFalse(UpdateRepository.isTrustedDownloadUrl("https://notgithub.com/Skim.apk"))
        assertFalse(UpdateRepository.isTrustedDownloadUrl("https://github.com@evil.com/Skim.apk"))
        assertFalse(UpdateRepository.isTrustedDownloadUrl("http://github.com/Roixal/Kazatune/releases/Skim.apk"))
        assertFalse(UpdateRepository.isTrustedDownloadUrl("not a url"))
    }

    @Test
    fun `sanitizeApkFileName strips path traversal and invalid extensions`() {
        assertEquals("Skim.apk", UpdateRepository.sanitizeApkFileName("../../evil/Skim.apk", "1.1.6"))
        assertEquals("SkimMusic-1.1.6.apk", UpdateRepository.sanitizeApkFileName("../..", "1.1.6"))
        assertEquals("SkimMusic-1.1.6.apk", UpdateRepository.sanitizeApkFileName("payload.exe", "1.1.6"))
    }
}

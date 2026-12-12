package com.quackify.app

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateCheckerTest {
    private val version = "nightly-20261212-c9cb4eb"
    private val apk = "Quackify-$version-standard.apk"

    @Test
    fun selectsTheCurrentReleasePairEvenWhenOlderAssetsRemain() {
        val update = UpdateChecker.nightlyUpdate(release(), installedCode = 2263)

        assertEquals(version, update?.version)
        assertEquals("https://github.com/8-six/spotify-android/releases/download/nightly/$apk", update?.url)
    }

    @Test
    fun ignoresEqualAndOlderBuilds() {
        assertNull(UpdateChecker.nightlyUpdate(release(), installedCode = 2264))
        assertNull(UpdateChecker.nightlyUpdate(release(), installedCode = 2265))
    }

    @Test
    fun ignoresUnpublishedOrInconsistentReleases() {
        val draft = release().put("draft", true)
        val wrongCommit = release().put("body", "Nightly build of `main` at 123abcd (version code 2264).")
        val apkWithoutChecksum = release().put("assets", JSONArray().put(asset(apk)))

        assertNull(UpdateChecker.nightlyUpdate(draft, installedCode = 0))
        assertNull(UpdateChecker.nightlyUpdate(wrongCommit, installedCode = 0))
        assertNull(UpdateChecker.nightlyUpdate(apkWithoutChecksum, installedCode = 0))
    }

    private fun release(): JSONObject = JSONObject()
        .put("tag_name", "nightly")
        .put("prerelease", true)
        .put("draft", false)
        .put("name", "Quackify Nightly · $version")
        .put("body", "Nightly build of `main` at c9cb4eb (version code 2264).\n\n### Changes")
        .put("assets", JSONArray()
            .put(asset("Quackify-nightly-20261211-123abcd-standard.apk"))
            .put(asset(apk))
            .put(asset("$apk.sha256")))

    private fun asset(name: String): JSONObject = JSONObject().put("name", name).put("state", "uploaded")
}

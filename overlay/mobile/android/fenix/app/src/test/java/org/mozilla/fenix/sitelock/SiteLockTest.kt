/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.sitelock

import mozilla.components.concept.engine.request.RequestInterceptor.InterceptionResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteLockTest {
    private val sites =
        AllowedSites(
            """
            # comment
            twinkl.co.uk
            bbc.co.uk/bitesize   # one section only
            cloud.microsoft
            !copilot.cloud.microsoft
            !m365.cloud.microsoft/chat
            """
        )

    private fun assertAllowed(vararg urls: String) = urls.forEach { assertTrue(it, sites.isPageAllowed(it)) }

    private fun assertBlocked(vararg urls: String) = urls.forEach { assertTrue(it, !sites.isPageAllowed(it)) }

    @Test
    fun `allows listed sites and their subdomains`() =
        assertAllowed(
            "https://twinkl.co.uk",
            "https://www.twinkl.co.uk/resources?q=a@b#c",
            "http://WWW.Twinkl.co.uk:443/",
            "https://twinkl.co.uk./",
            "https://www.twinkl.co.uk?q=1",
        )

    @Test
    fun `blocks everything else including search engines`() =
        assertBlocked(
            "https://www.google.com/search?q=twinkl.co.uk",
            "https://www.bing.com/",
            "https://nottwinkl.co.uk/",
            "https://twinkl.co.uk.evil.com/",
            "cats and dogs",
            "",
        )

    @Test
    fun `is not fooled by disguised addresses`() =
        assertBlocked(
            "https://twinkl.co.uk@evil.com/",
            "https://evil.com\\@twinkl.co.uk/",
            "https://evil.com\\.twinkl.co.uk/",
            "https:evil.com",
            "https:///evil.com",
            " https://evil.com/",
            "https://evil.com/\n.twinkl.co.uk",
            "https://evil.com#.twinkl.co.uk",
            "https://evil.com?.twinkl.co.uk",
        )

    @Test
    fun `limits a site to one section`() {
        assertAllowed("https://www.bbc.co.uk/bitesize", "https://www.bbc.co.uk/bitesize/ks2?a=/../")
        assertBlocked(
            "https://www.bbc.co.uk/",
            "https://www.bbc.co.uk/news",
            "https://www.bbc.co.uk/bitesizefake",
            "https://www.bbc.co.uk/bitesize/../news",
            "https://www.bbc.co.uk/bitesize/%2E%2e/news",
        )
    }

    @Test
    fun `exclusions win`() {
        assertAllowed("https://m365.cloud.microsoft/", "https://word.cloud.microsoft/open")
        assertBlocked("https://copilot.cloud.microsoft/", "https://m365.cloud.microsoft/chat/?a=b")
    }

    @Test
    fun `blocks other ways of opening content`() {
        assertAllowed("about:home", "about:blank", "mailto:a@b.c", "ms-word:ofe|u|https://x.sharepoint.com/a")
        // The Library app gets its Microsoft sign-in back through this link.
        assertAllowed("ghlibrary://oauth/callback?code=a&state=b")
        assertBlocked(
            "data:text/html,<iframe src=https://evil.com>",
            "view-source:https://evil.com",
            "intent://evil.com#Intent;scheme=https;end",
            "javascript:alert(1)",
            "file:///sdcard/a.html",
            "content://x/a.html",
        )
    }

    @Test
    fun `lock replaces blocked pages but not embedded frames`() {
        val lock = SiteLock(sites)
        assertNull(lock.intercept("https://www.twinkl.co.uk/", isSubframeRequest = false))
        assertNull(lock.intercept("https://www.youtube-nocookie.com/embed/x", isSubframeRequest = true))
        val response = lock.intercept("https://evil.com/", isSubframeRequest = false)
        assertNotNull(response)
        assertEquals("base64", (response as InterceptionResponse.Content).encoding)
        assertNull(lock.intercept(SiteLock.BLOCKED_PAGE_URL, isSubframeRequest = false))
        assertNotNull(lock.intercept(SiteLock.BLOCKED_PAGE_URL + "PGI+", isSubframeRequest = false))
    }
}

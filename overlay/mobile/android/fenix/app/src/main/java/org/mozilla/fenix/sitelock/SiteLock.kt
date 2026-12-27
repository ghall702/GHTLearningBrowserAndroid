/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.sitelock

import android.content.Context
import java.util.Base64
import mozilla.components.browser.state.action.BrowserAction
import mozilla.components.browser.state.action.ContentAction
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.state.BrowserState
import mozilla.components.concept.engine.request.RequestInterceptor.InterceptionResponse
import mozilla.components.lib.state.Middleware
import mozilla.components.lib.state.Store
import org.mozilla.fenix.R

/** The page opened by new tabs and the home button. */
const val STUDENT_ZONE_URL = "https://georgehalltuition.com/studentzone"

/** Keeps the browser on the sites in [AllowedSites]. */
class SiteLock(private val sites: AllowedSites) {
    constructor(
        context: Context
    ) : this(
        AllowedSites(context.resources.openRawResource(R.raw.allowed_sites).bufferedReader().use { it.readText() })
    )

    /** Whether [url] may be shown in a tab. */
    fun isAllowed(url: String) = isBlockedPage(url) || sites.isPageAllowed(url)

    /**
     * Decides on a page load before it starts. Returns `null` to let it continue. Frames embedded in an allowed page are
     * not checked, so that videos, sign-in checks and activities hosted elsewhere keep working.
     */
    fun intercept(url: String, isSubframeRequest: Boolean): InterceptionResponse? =
        if (isSubframeRequest || isAllowed(url)) {
            null
        } else {
            InterceptionResponse.Content(BLOCKED_PAGE, MIME_TYPE, ENCODING)
        }

    /**
     * Second line of defence: replaces the page if a tab ends up on a blocked address by a route that [intercept] did
     * not see, such as a pop-up window or an address changed by a script.
     */
    fun middleware(): Middleware<BrowserState, BrowserAction> =
        { store: Store<BrowserState, BrowserAction>, next: (BrowserAction) -> Unit, action: BrowserAction ->
            next(action)
            if (action is ContentAction.UpdateUrlAction && !isAllowed(action.url) && !isLocalErrorPage(action.url)) {
                store.state
                    .findTabOrCustomTab(action.sessionId)
                    ?.engineState
                    ?.engineSession
                    ?.loadData(BLOCKED_PAGE, MIME_TYPE, ENCODING)
            }
        }

    private fun isLocalErrorPage(url: String) = url.startsWith("resource://android/assets/")

    companion object {
        private const val MIME_TYPE = "text/html"
        private const val ENCODING = "base64"

        private val BLOCKED_PAGE =
            """
            <!DOCTYPE html><html lang="en"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1"><title>Site not available</title>
            <style>
            body{font-family:sans-serif;background:#FAF6EF;color:#12213A;margin:0;min-height:100vh;display:flex;
            align-items:center;justify-content:center;text-align:center}
            main{padding:24px;max-width:26rem}h1{font-size:1.6rem}p{line-height:1.5}
            a{display:inline-block;margin-top:12px;padding:14px 24px;border-radius:12px;background:#B24A29;color:#fff;
            text-decoration:none;font-weight:bold}
            </style></head><body><main><h1>This site isn’t available</h1>
            <p>GHT Learning Browser only opens learning sites, and can’t search the web.
            If you need this site, ask your tutor.</p>
            <a href="$STUDENT_ZONE_URL">Go to Student Zone</a></main></body></html>
            """
                .trimIndent()

        /** The address the engine gives [BLOCKED_PAGE]. */
        internal val BLOCKED_PAGE_URL =
            "data:$MIME_TYPE;base64," + Base64.getEncoder().encodeToString(BLOCKED_PAGE.toByteArray())

        /** Whether [url] is exactly our own "not available" page. No other `data:` page is allowed. */
        fun isBlockedPage(url: String) = url == BLOCKED_PAGE_URL
    }
}

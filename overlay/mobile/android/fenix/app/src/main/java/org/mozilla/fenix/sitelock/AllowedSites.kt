/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.sitelock

import java.util.Locale

/**
 * The list of sites that may be opened, parsed from `allowed_sites.txt` (config/allowed-sites.txt in the fork's
 * repository, which documents the format). Anything that isn't clearly allowed is refused.
 */
class AllowedSites(text: String) {
    private data class Rule(val host: String, val path: String) {
        fun matches(otherHost: String, otherPath: String) =
            (otherHost == host || otherHost.endsWith(".$host")) &&
                (path.isEmpty() || otherPath == path || otherPath.startsWith("$path/"))
    }

    private val allowed: List<Rule>
    private val denied: List<Rule>

    init {
        val lines = text.lines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }
        val (deny, allow) = lines.partition { it.startsWith("!") }
        allowed = allow.map(::parseRule)
        denied = deny.map { parseRule(it.drop(1).trim()) }
    }

    /** Whether [url] may be opened as a page. */
    fun isPageAllowed(url: String): Boolean {
        val scheme = url.substringBefore(':', "").lowercase(Locale.ROOT)
        return when (scheme) {
            "http",
            "https" -> isWebPageAllowed(url)
            // Built-in pages, the reader view, and files made by a page that is itself allowed.
            "about",
            "moz-extension",
            "blob" -> true
            // Hand-offs to mail, phone, the George Hall Library app (which signs in through this browser) and
            // Microsoft's own apps.
            "mailto",
            "tel",
            "ghlibrary" -> true
            else -> scheme.startsWith("ms-") || scheme == "msteams"
        }
    }

    private fun isWebPageAllowed(url: String): Boolean {
        val match = WEB_URL.matchEntire(url) ?: return false
        val host = match.groupValues[1].lowercase(Locale.ROOT).removeSuffix(".")
        val path = match.groupValues[2].substringBefore('?').substringBefore('#').lowercase(Locale.ROOT)
        // Gecko resolves these before loading; unresolved they could disguise which section is being opened.
        if (path.contains("/..") || path.contains("%2e")) return false
        return allowed.any { it.matches(host, path) } && denied.none { it.matches(host, path) }
    }

    private fun parseRule(line: String): Rule {
        val rule = line.lowercase(Locale.ROOT).trimEnd('/')
        val host = rule.substringBefore('/')
        return Rule(host = host, path = rule.removePrefix(host))
    }

    private companion object {
        /** Deliberately strict: user info, backslashes, spaces and control characters never match. */
        val WEB_URL = Regex("""https?://([a-z0-9._-]+)(?::\d+)?((?:[/?#][^\\\s\p{Cntrl}]*)?)""", RegexOption.IGNORE_CASE)
    }
}

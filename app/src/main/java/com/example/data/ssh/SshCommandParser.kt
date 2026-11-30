package com.example.data.ssh

data class ParsedSshCommand(
    val host: String,
    val username: String? = null,
    val port: Int? = null,
    val suggestedName: String = host,
)

/**
 * Parses common SSH connection strings pasted by developers into structured server fields:
 * - `ssh root@203.0.113.10`
 * - `ssh -p 2222 ubuntu@my-vps.dev`
 * - `ssh ubuntu@my-vps.dev -p 2222 -i ~/.ssh/id_ed25519`
 * - `ssh -l deploy -p 2200 198.51.100.7`
 * - `ssh://ubuntu@my-vps.dev:2222`
 * - `root@203.0.113.10:2222`
 */
object SshCommandParser {

    private val SAFE_HOST_REGEX = Regex("""^[a-zA-Z0-9._:\-\[\]]{1,253}$""")
    private val SAFE_USER_REGEX = Regex("""^[a-zA-Z0-9._\-]{1,64}$""")

    fun parse(rawInput: String): ParsedSshCommand? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        // Handle ssh:// URI format first
        if (trimmed.startsWith("ssh://", ignoreCase = true)) {
            return parseSshUri(trimmed)
        }

        val tokens = trimmed.split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null

        var index = if (tokens.first().equals("ssh", ignoreCase = true)) 1 else 0
        var port: Int? = null
        var loginFlagUser: String? = null
        var targetToken: String? = null

        // Options that consume the following argument
        val optionsWithArg = setOf(
            "-p", "-l", "-i", "-o", "-F", "-J", "-L", "-R", "-D", "-b", "-c", "-E", "-m", "-S", "-W",
        )

        while (index < tokens.size) {
            val token = tokens[index]
            when {
                token == "-p" -> {
                    val portArg = tokens.getOrNull(index + 1)
                    port = portArg?.toIntOrNull()?.takeIf { it in 1..65535 }
                    index += 2
                }

                token.startsWith("-p") && token.length > 2 -> {
                    port = token.substring(2).toIntOrNull()?.takeIf { it in 1..65535 }
                    index++
                }

                token == "-l" -> {
                    loginFlagUser = tokens.getOrNull(index + 1)?.trim()?.takeIf { SAFE_USER_REGEX.matches(it) }
                    index += 2
                }

                token in optionsWithArg -> {
                    index += 2
                }

                token.startsWith("-") -> {
                    index++
                }

                targetToken == null -> {
                    targetToken = token
                    index++
                }

                else -> {
                    // Remaining tokens could be remote commands; stop parsing host
                    break
                }
            }
        }

        val rawTarget = targetToken ?: return null
        if (rawTarget.startsWith("ssh://", ignoreCase = true)) {
            val uriParsed = parseSshUri(rawTarget) ?: return null
            return uriParsed.copy(
                username = uriParsed.username ?: loginFlagUser,
                port = uriParsed.port ?: port,
            )
        }

        val (parsedUser, hostPortPart) = if ('@' in rawTarget) {
            val userPart = rawTarget.substringBefore('@').trim()
            val rest = rawTarget.substringAfter('@').trim()
            userPart.takeIf { SAFE_USER_REGEX.matches(it) } to rest
        } else {
            null to rawTarget
        }

        val (cleanHost, inlinePort) = splitHostAndPort(hostPortPart) ?: return null
        val finalUser = parsedUser ?: loginFlagUser
        val finalPort = port ?: inlinePort

        return ParsedSshCommand(
            host = cleanHost,
            username = finalUser,
            port = finalPort,
            suggestedName = buildSuggestedName(cleanHost),
        )
    }

    private fun parseSshUri(uri: String): ParsedSshCommand? {
        val withoutScheme = uri.substringAfter("://").substringBefore('/').trim()
        if (withoutScheme.isEmpty()) return null
        val (userPart, hostPortPart) = if ('@' in withoutScheme) {
            val user = withoutScheme.substringBefore('@').trim()
            val rest = withoutScheme.substringAfter('@').trim()
            user.takeIf { SAFE_USER_REGEX.matches(it) } to rest
        } else {
            null to withoutScheme
        }
        val (cleanHost, port) = splitHostAndPort(hostPortPart) ?: return null
        return ParsedSshCommand(
            host = cleanHost,
            username = userPart,
            port = port,
            suggestedName = buildSuggestedName(cleanHost),
        )
    }

    private fun splitHostAndPort(raw: String): Pair<String, Int?>? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return null

        // Bracketed IPv6 e.g. [2001:db8::1]:2222 or [2001:db8::1]
        if (trimmed.startsWith("[")) {
            val closing = trimmed.indexOf(']')
            if (closing <= 1) return null
            val ipv6Host = trimmed.substring(1, closing)
            val remainder = trimmed.substring(closing + 1)
            val port = if (remainder.startsWith(":")) {
                remainder.substring(1).toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
            } else if (remainder.isEmpty()) {
                null
            } else {
                return null
            }
            return ipv6Host.takeIf { SAFE_HOST_REGEX.matches(it) }?.let { it to port }
        }

        val colonCount = trimmed.count { it == ':' }
        if (colonCount == 1) {
            val hostPart = trimmed.substringBefore(':')
            val portPart = trimmed.substringAfter(':')
            val port = portPart.toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
            if (!isValidHost(hostPart)) return null
            return hostPart to port
        }

        if (!isValidHost(trimmed)) return null
        return trimmed to null
    }

    private fun isValidHost(host: String): Boolean {
        if (host.isEmpty() || !SAFE_HOST_REGEX.matches(host)) return false
        // Require either a dot (domain/IPv4), colon (IPv6), or "localhost"
        return '.' in host || ':' in host || host.equals("localhost", ignoreCase = true)
    }

    private fun buildSuggestedName(host: String): String {
        val cleaned = host.trim()
        if (cleaned.matches(Regex("""^\d{1,3}(\.\d{1,3}){3}$"""))) {
            return "VPS $cleaned"
        }
        val firstLabel = cleaned.substringBefore('.').trim()
        return firstLabel.takeIf { it.length >= 2 }
            ?.replaceFirstChar { it.uppercaseChar() }
            ?: cleaned
    }
}

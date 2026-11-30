package com.example

import com.example.data.ssh.SshCommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LaunchPolishTest {

    @Test
    fun `parses basic ssh user at ip command`() {
        val parsed = SshCommandParser.parse("ssh root@203.0.113.10")
        assertEquals("203.0.113.10", parsed?.host)
        assertEquals("root", parsed?.username)
        assertNull(parsed?.port)
        assertEquals("VPS 203.0.113.10", parsed?.suggestedName)
    }

    @Test
    fun `parses ssh command with port flag before and after host`() {
        val before = SshCommandParser.parse("ssh -p 2222 ubuntu@my-vps.dev")
        assertEquals("my-vps.dev", before?.host)
        assertEquals("ubuntu", before?.username)
        assertEquals(2222, before?.port)
        assertEquals("My-vps", before?.suggestedName)

        val after = SshCommandParser.parse("ssh -i ~/.ssh/id_ed25519 deploy@prod.example.com -p 2200")
        assertEquals("prod.example.com", after?.host)
        assertEquals("deploy", after?.username)
        assertEquals(2200, after?.port)
        assertEquals("Prod", after?.suggestedName)
    }

    @Test
    fun `parses login flag -l and compact -p port flag`() {
        val parsed = SshCommandParser.parse("ssh -l admin -p2299 198.51.100.7")
        assertEquals("198.51.100.7", parsed?.host)
        assertEquals("admin", parsed?.username)
        assertEquals(2299, parsed?.port)
    }

    @Test
    fun `parses ssh URI and bare user@host colon port format`() {
        val uri = SshCommandParser.parse("ssh://ubuntu@dev.server.io:2222")
        assertEquals("dev.server.io", uri?.host)
        assertEquals("ubuntu", uri?.username)
        assertEquals(2222, uri?.port)

        val bare = SshCommandParser.parse("root@10.0.0.5:22022")
        assertEquals("10.0.0.5", bare?.host)
        assertEquals("root", bare?.username)
        assertEquals(22022, bare?.port)
    }

    @Test
    fun `parses bracketed IPv6 host with port`() {
        val parsed = SshCommandParser.parse("ssh root@[2001:db8::1]:2222")
        assertEquals("2001:db8::1", parsed?.host)
        assertEquals("root", parsed?.username)
        assertEquals(2222, parsed?.port)
    }

    @Test
    fun `rejects empty or invalid ssh strings and shell injection attempts`() {
        assertNull(SshCommandParser.parse(""))
        assertNull(SshCommandParser.parse("   "))
        assertNull(SshCommandParser.parse("ssh"))
        assertNull(SshCommandParser.parse("hello world"))
        assertNull(SshCommandParser.parse("ssh root@host;rm -rf /"))
        assertNull(SshCommandParser.parse("ssh root@203.0.113.10:99999"))
    }
}

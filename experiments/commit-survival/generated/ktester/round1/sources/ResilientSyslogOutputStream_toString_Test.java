package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_toString_Test {

    /**
     * Instance under test – created before each test method.
     */
    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * The constructor of ResilientSyslogOutputStream creates a real
         * SyslogOutputStream which attempts to open a socket.  Using
         * “localhost” and the standard syslog port (514) works on most
         * development machines without requiring an external syslog server.
         * If the socket cannot be opened the constructor would throw,
         * causing the test to fail – which is acceptable because the
         * toString() contract does not depend on network connectivity.
         */
        try {
            resilientSyslogOutputStream = new ResilientSyslogOutputStream("localhost", 514);
        } catch (UnknownHostException | SocketException e) {
            // Wrap checked exceptions into an unchecked one so the test framework
            // can handle it cleanly.
            throw new RuntimeException("Failed to construct ResilientSyslogOutputStream for test", e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // The base class implements Closeable; close the stream if possible.
        if (resilientSyslogOutputStream != null) {
            try {
                resilientSyslogOutputStream.close();
            } catch (IOException ignored) {
                // Ignored – cleanup failure does not affect the test outcome.
            }
        }
    }

    @Test
    void toString_returnsClassNameAndIdentityHashCode() {
        // Act
        String actual = resilientSyslogOutputStream.toString();
        // Expected prefix (the abbreviated package ResilientSyslogOutputStream_toString_Testused in the implementation)
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        // Verify the prefix is present
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        // Extract the hash code part from the returned string
        String hashPart = actual.substring(expectedPrefix.length());
        // Parse the hash part as an integer (hexadecimal is not used – it's decimal)
        int reportedHash;
        try {
            reportedHash = Integer.parseInt(hashPart);
        } catch (NumberFormatException e) {
            fail("The hash code part of toString() is not a valid integer: " + hashPart);
            // unreachable, but keeps the compiler happy
            return;
        }
        // Compute the expected identity hash code
        int expectedHash = System.identityHashCode(resilientSyslogOutputStream);
        // Assert that both hash codes are identical
        assertEquals(expectedHash, reportedHash, "The hash code reported by toString() must match System.identityHashCode(this)");
    }

    @Test
    @DisplayName("Different instances must have different identity hash codes")
    void differentInstances_haveDifferentHashCodes() throws IOException {
        // Create a second instance (use a different host/port to avoid re‑using the same socket)
        ResilientSyslogOutputStream other = null;
        try {
            other = new ResilientSyslogOutputStream("127.0.0.1", 514);
            String first = resilientSyslogOutputStream.toString();
            String second = other.toString();
            // Extract hash codes
            int hash1 = Integer.parseInt(first.substring(first.indexOf('@') + 1));
            int hash2 = Integer.parseInt(second.substring(second.indexOf('@') + 1));
            // The hash codes must differ because they refer to distinct objects
            assertNotEquals(hash1, hash2, "Two distinct ResilientSyslogOutputStream instances should have different identity hash codes");
        } finally {
            if (other != null) {
                other.close();
            }
        }
    }

    @Test
    @DisplayName("Hash code remains unchanged after mutating mutable fields")
    void hashUnchangedAfterFieldMutation() {
        // Capture original toString representation
        String original = resilientSyslogOutputStream.toString();
        // Mutate the mutable fields (they have package‑private visibility, so we can access them directly)
        resilientSyslogOutputStream.syslogHost = "newhost.example.com";
        resilientSyslogOutputStream.port = 9999;
        // Obtain the representation again
        String afterMutation = resilientSyslogOutputStream.toString();
        // The two strings must be identical (including the hash part)
        assertEquals(original, afterMutation, "toString() must still report the original identity hash code after field mutation");
    }

    @Test
    @DisplayName("toString() conforms to the expected regular‑expression pattern")
    void toString_matchesRegexPattern() {
        String actual = resilientSyslogOutputStream.toString();
        // Pattern: fully‑qualified class name, '@', one or more digits
        Pattern pattern = Pattern.compile("^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$");
        assertTrue(pattern.matcher(actual).matches(), "toString() should match the pattern ^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$");
    }

    @Test
    @DisplayName("toString() never returns null or an empty string")
    void toString_isNeverNullOrEmpty() {
        String actual = resilientSyslogOutputStream.toString();
        assertNotNull(actual, "toString() must not return null");
        assertFalse(actual.isEmpty(), "toString() must not return an empty string");
    }

    @Test
    @DisplayName("Repeated calls to toString() return identical content")
    void toString_sameContentOnRepeatedCalls() {
        String first = resilientSyslogOutputStream.toString();
        String second = resilientSyslogOutputStream.toString();
        assertEquals(first, second, "Multiple invocations of toString() on the same instance should yield identical content");
    }

    @Test
    @DisplayName("Each call to toString() returns a new String object")
    void toString_returnsNewStringObjectEachCall() {
        String first = resilientSyslogOutputStream.toString();
        String second = resilientSyslogOutputStream.toString();
        // Content equality is already verified in another test; here we check reference inequality.
        assertNotSame(first, second, "Each call to toString() should produce a distinct String instance (different reference)");
    }
}

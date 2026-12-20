package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.regex.Pattern;

class ResilientSyslogOutputStream_toString_Test {

    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Use a host that is guaranteed to resolve locally; the underlying
        // SyslogOutputStream opens a UDP socket which does not require the
        // remote endpoint to be reachable.
        resilientSyslogOutputStream = new ResilientSyslogOutputStream("127.0.0.1", 514);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the underlying stream to release the socket.
        if (resilientSyslogOutputStream != null) {
            resilientSyslogOutputStream.close();
        }
    }

    @Test
    void toString_returnsClassNameAndIdentityHashCode() {
        String actual = resilientSyslogOutputStream.toString();
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        // Extract the hash code part and compare it with System.identityHashCode(this)
        String hashPart = actual.substring(expectedPrefix.length());
        int reportedHash = Integer.parseInt(hashPart);
        int actualHash = System.identityHashCode(resilientSyslogOutputStream);
        assertEquals(actualHash, reportedHash, "The hash code reported by toString() must match System.identityHashCode(this)");
    }

    /**
     * The string representation must match the exact regular‑expression pattern.
     */
    @Test
    void toString_matchesExpectedPattern() {
        String result = resilientSyslogOutputStream.toString();
        // Pattern: fully‑qualified class name, '@', one or more decimal digits
        Pattern pattern = Pattern.compile("^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$");
        assertTrue(pattern.matcher(result).matches(), "toString() should match the pattern \"c.q.l.c.recovery.ResilientSyslogOutputStream@<decimal>\"");
    }

    /**
     * Repeated invocations must return the same string (idempotent behaviour).
     */
    @Test
    void toString_isIdempotent() {
        String first = resilientSyslogOutputStream.toString();
        String second = resilientSyslogOutputStream.toString();
        assertEquals(first, second, "Multiple calls to toString() should return the same value");
    }

    /**
     * Two distinct instances must have different identity hash codes, therefore
     * different {@code toString()} results.
     */
    @Test
    void toString_differentInstancesHaveDifferentHashCodes() throws UnknownHostException, SocketException, IOException {
        ResilientSyslogOutputStream other = new ResilientSyslogOutputStream("127.0.0.1", 515);
        try {
            String first = resilientSyslogOutputStream.toString();
            String second = other.toString();
            assertNotEquals(first, second, "Different instances should produce different toString() values (different hash codes)");
        } finally {
            other.close();
        }
    }

    /**
     * Parameterized test that creates the stream with various host/port combinations
     * and verifies the format and hash code correctness.
     *
     * @param host the syslog host
     * @param port the syslog port
     */
    @ParameterizedTest(name = "toString format with host={0}, port={1}")
    @CsvSource({ // localhost IPv4
    "'127.0.0.1', 514", // localhost IPv6 (Java accepts the literal form)
    "'::1', 514", // Arbitrary non‑standard port
    "'127.0.0.1', 9999" })
    void toString_parameterizedHostPort(String host, int port) throws UnknownHostException, SocketException, IOException {
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(host, port);
        try {
            String result = stream.toString();
            // Verify prefix
            String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
            assertTrue(result.startsWith(expectedPrefix), "Result should start with the expected prefix for host=" + host + ", port=" + port);
            // Verify hash code part
            String hashPart = result.substring(expectedPrefix.length());
            int reportedHash = Integer.parseInt(hashPart);
            int actualHash = System.identityHashCode(stream);
            assertEquals(actualHash, reportedHash, "Reported hash must match System.identityHashCode for host=" + host + ", port=" + port);
        } finally {
            stream.close();
        }
    }
}

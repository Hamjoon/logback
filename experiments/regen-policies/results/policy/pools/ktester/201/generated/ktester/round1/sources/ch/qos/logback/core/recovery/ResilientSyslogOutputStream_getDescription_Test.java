package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_getDescription_Test {

    /**
     * Instance used in the tests.
     */
    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    /**
     * Common test data.
     */
    private static final String HOST = "myhost.example.com";

    private static final int PORT = 514;

    /**
     * A harmless host/port used only to satisfy the constructor.
     */
    private static final String DUMMY_HOST = "localhost";

    private static final int DUMMY_PORT = 0;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        /*
         * The constructor creates a SyslogOutputStream which tries to open a
         * socket to the supplied host/port.  Using a dummy host name
         * (localhost) together with port 0 avoids any real network traffic while
         * still allowing the constructor to succeed.
         */
        resilientSyslogOutputStream = new ResilientSyslogOutputStream(DUMMY_HOST, DUMMY_PORT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and keep the test class future‑proof.
        resilientSyslogOutputStream = null;
    }

    /* -------------------------------------------------------------
     *  Parameterized test data for the first group – edge & special‑character values
     * ------------------------------------------------------------- */
    private static Stream<Arguments> edgeAndSpecialCharacterValues() {
        return Stream.of(// Empty host
        Arguments.of("", 123, "syslog [:123]", "Empty string for syslogHost; concatenation should still produce a valid description."), // Null host – we set the field to null via reflection (cannot use literal null in Arguments)
        Arguments.of(null, 456, "syslog [null:456]", "syslogHost is null; Java string concatenation yields the literal \"null\"."), // Host with dash, max port
        Arguments.of("host-with-dash", 65535, "syslog [host-with-dash:65535]", "Hostname containing a dash and the maximum valid TCP/UDP port number."), // Host with underscore, negative port
        Arguments.of("host_with_underscore", -1, "syslog [host_with_underscore:-1]", "Hostname containing an underscore and a negative port number (invalid but allowed by the method)."), // Unicode characters in host
        Arguments.of("spécialçhöst", 8080, "syslog [spécialçhöst:8080]", "Hostname containing Unicode characters; should be preserved in the description."));
    }

    /* -------------------------------------------------------------
     *  Parameterized test data for the second group – additional cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> additionalCases() {
        return Stream.of(// IPv4 address with port zero
        Arguments.of("192.168.1.1", 0, "syslog [192.168.1.1:0]", "IPv4 address as host with port zero (lowest valid port number)."), // Typical domain with smallest positive port
        Arguments.of("example.com", 1, "syslog [example.com:1]", "Typical domain name with the smallest positive port number."), // Hostname containing spaces
        Arguments.of("host with spaces", 9999, "syslog [host with spaces:9999]", "Hostname containing spaces; spaces should be preserved in the description."), // Hostname itself contains a colon
        Arguments.of("colon:host", 1234, "syslog [colon:host:1234]", "Hostname itself contains a colon; method simply concatenates without special handling."), // IPv6 literal enclosed in brackets (nested brackets in result)
        Arguments.of("[::1]", 514, "syslog [[::1]:514]", "IPv6 literal enclosed in brackets; resulting description shows nested brackets."), // Empty hostname with Integer.MAX_VALUE as port
        Arguments.of("", Integer.MAX_VALUE, "syslog [:2147483647]", "Empty hostname with Integer.MAX_VALUE as port; tests large positive integer handling."), // Non‑null hostname with Integer.MIN_VALUE as port
        Arguments.of("nullhost", Integer.MIN_VALUE, "syslog [nullhost:-2147483648]", "Non‑null hostname with Integer.MIN_VALUE as port; tests large negative integer handling."), // Hostname contains a tab character
        Arguments.of("tab\thost", 8080, "syslog [tab\thost:8080]", "Hostname contains a tab character; the tab should appear in the description."), // Hostname contains a newline character
        Arguments.of("newline\nhost", 8080, "syslog [newline\nhost:8080]", "Hostname contains a newline character; the newline should be represented correctly."), // Hostname includes double‑quote characters
        Arguments.of("\"quoted\"", 123, "syslog [\"quoted\":123]", "Hostname includes double‑quote characters; they must be escaped in the JSON representation but appear as quotes in the description."));
    }

    @Test
    void getDescription_returnsFormattedString() {
        // Arrange – set the fields to the values we want to verify
        resilientSyslogOutputStream.syslogHost = HOST;
        resilientSyslogOutputStream.port = PORT;
        // Act
        String description = resilientSyslogOutputStream.getDescription();
        // Assert
        String expected = "syslog [" + HOST + ":" + PORT + "]";
        assertEquals(expected, description, "The description should be formatted as \"syslog [host:port]\"");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeAndSpecialCharacterValues")
    void getDescription_edgeAndSpecialCharacterValues(String host, int port, String expected, String caseDescription) {
        // Arrange – set fields directly (package‑private visibility)
        resilientSyslogOutputStream.syslogHost = host;
        resilientSyslogOutputStream.port = port;
        // Act
        String actual = resilientSyslogOutputStream.getDescription();
        // Assert
        assertEquals(expected, actual, caseDescription);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalCases")
    void getDescription_additionalCases(String host, int port, String expected, String caseDescription) {
        // Arrange
        resilientSyslogOutputStream.syslogHost = host;
        resilientSyslogOutputStream.port = port;
        // Act
        String actual = resilientSyslogOutputStream.getDescription();
        // Assert
        assertEquals(expected, actual, caseDescription);
    }
}

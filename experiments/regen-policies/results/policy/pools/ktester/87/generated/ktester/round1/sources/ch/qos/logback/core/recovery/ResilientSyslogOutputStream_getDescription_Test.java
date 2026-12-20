package ch.qos.logback.core.recovery;

import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 *
 * The test class does not need to extend {@link OutputStream}; it only
 * creates instances of {@link ResilientSyslogOutputStream} and verifies the
 * description string.
 */
@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_getDescription_Test {

    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Use a deterministic host/port pair that does not require a real syslog server.
        resilientSyslogOutputStream = new ResilientSyslogOutputStream("localhost", 5140);
    }

    @AfterEach
    void teardownAfterEach() {
        resilientSyslogOutputStream = null;
    }

    /* --------------------------------------------------------------------- */
    private ResilientSyslogOutputStream create(String host, int port) {
        try {
            return new ResilientSyslogOutputStream(host, port);
        } catch (Exception e) {
            // Convert to unchecked to keep test signatures clean.
            throw new RuntimeException(e);
        }
    }

    static Stream<Arguments> standardHostAndPortProvider() {
        return Stream.of(
                Arguments.of("example.com", 514, "syslog [example.com:514]"),
                Arguments.of("localhost", 0, "syslog [localhost:0]")
        );
    }

    static Stream<Arguments> nullHostProvider() {
        return Stream.of(Arguments.of(null, 123, "syslog [null:123]"));
    }

    static Stream<Arguments> emptyHostProvider() {
        return Stream.of(Arguments.of("", 80, "syslog [:80]"));
    }

    static Stream<Arguments> specialCharsHostProvider() {
        return Stream.of(Arguments.of("host!@#$", 9999, "syslog [host!@#$:9999]"));
    }

    static Stream<Arguments> unicodeHostProvider() {
        return Stream.of(Arguments.of("测试.example", 514, "syslog [测试.example:514]"));
    }

    static Stream<Arguments> whitespaceHostProvider() {
        return Stream.of(Arguments.of(" myhost ", 1234, "syslog [ myhost :1234]"));
    }

    static Stream<Arguments> negativePortProvider() {
        return Stream.of(Arguments.of("example.com", -1, "syslog [example.com:-1]"));
    }

    static Stream<Arguments> maxIntPortProvider() {
        return Stream.of(Arguments.of("maxporthost", Integer.MAX_VALUE, "syslog [maxporthost:2147483647]"));
    }

    static Stream<Arguments> ipv6HostProvider() {
        return Stream.of(Arguments.of("[2001:db8::1]", 514, "syslog [[2001:db8::1]:514]"));
    }

    static Stream<Arguments> colonInHostProvider() {
        return Stream.of(Arguments.of("host:extra", 123, "syslog [host:extra:123]"));
    }

    @Test
    void getDescription_returnsCorrectString_forDefaultValues() {
        // given – the instance is created in @BeforeEach with host "localhost" and port 5140
        // when
        String description = resilientSyslogOutputStream.getDescription();
        // then
        assertEquals("syslog [localhost:5140]", description,
                "The description should match the format \"syslog [host:port]\"");
    }

    @Test
    void getDescription_returnsCorrectString_forCustomValues() throws UnknownHostException, SocketException {
        // given
        ResilientSyslogOutputStream custom = new ResilientSyslogOutputStream("example.com", 12345);
        // when
        String description = custom.getDescription();
        // then
        assertEquals("syslog [example.com:12345]", description);
    }

    @Test
    void getDescription_handlesEmptyHost() throws UnknownHostException, SocketException {
        // given
        ResilientSyslogOutputStream emptyHost = new ResilientSyslogOutputStream("", 0);
        // when
        String description = emptyHost.getDescription();
        // then
        assertEquals("syslog [:0]", description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("standardHostAndPortProvider")
    void getDescription_standardHostAndPort(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Description should follow the format \"syslog [host:port]\"");
    }

    @ParameterizedTest(name = "[{index}] host=null, port={1} → {2}")
    @MethodSource("nullHostProvider")
    void getDescription_nullHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "When host is null the string \"null\" should appear in the description.");
    }

    @ParameterizedTest(name = "[{index}] host='', port={1} → {2}")
    @MethodSource("emptyHostProvider")
    void getDescription_emptyHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "An empty host should result in nothing before the colon.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("specialCharsHostProvider")
    void getDescription_specialCharsHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Special characters must be preserved unchanged.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("unicodeHostProvider")
    void getDescription_unicodeHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Unicode characters should be concatenated without alteration.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("whitespaceHostProvider")
    void getDescription_whitespaceHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Leading/trailing spaces are part of the description.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("negativePortProvider")
    void getDescription_negativePort(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Port validation is not performed; negative values appear verbatim.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("maxIntPortProvider")
    void getDescription_maxIntPort(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Integer.MAX_VALUE must be concatenated correctly.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("ipv6HostProvider")
    void getDescription_ipv6Host(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "The method does not attempt to de‑duplicate brackets.");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → {2}")
    @MethodSource("colonInHostProvider")
    void getDescription_colonInHost(String host, int port, String expected) {
        ResilientSyslogOutputStream stream = create(host, port);
        assertEquals(expected, stream.getDescription(),
                "Colon inside the host is not escaped, resulting in two colons.");
    }

    @Test
    void getDescription_defaultInstanceFromSetup() {
        // The @BeforeEach creates an instance with host "localhost" and port 5140.
        // This test simply confirms that the setup works as expected.
//         ResilientSyslogOutputStream defaultStream = new ResilientSyslogOutputStream("localhost", 5140);
        assertEquals("syslog [localhost:5140]", defaultStream.getDescription(),
                "Default instance should produce the expected description.");
    }
}
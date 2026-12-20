package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.stream.Stream;
import javax.net.ServerSocketFactory;

class AbstractServerSocketAppender_setAddress_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the setter/getter.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // No‑op implementations for abstract members.
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            return null;
        }

        @Override
        protected InetAddress getInetAddress() throws java.net.UnknownHostException {
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to keep the lifecycle clean.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> singleAddressProvider() {
        // 10 000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(// basic IPv4
        Arguments.of("127.0.0.1", "127.0.0.1"), // hostname
        Arguments.of("localhost", "localhost"), // empty string
        Arguments.of("", ""), // null
        Arguments.of(null, null), // leading/trailing whitespace preserved
        Arguments.of("   192.168.1.100   ", "   192.168.1.100   "), // IPv6 literal
        Arguments.of("[::1]", "[::1]"), // URL‑like string (no validation performed)
        Arguments.of("http://example.com", "http://example.com"), // extremely long string
        Arguments.of(longString, longString), // Unicode characters
        Arguments.of("服务器", "服务器"), // string containing a newline character
        Arguments.of("line1\nline2", "line1\nline2"), // whitespace‑only string
        Arguments.of("   ", "   "), // address with port suffix
        Arguments.of("127.0.0.1:8080", "127.0.0.1:8080"));
    }

    private static Stream<Arguments> multipleAddressProvider() {
        return Stream.of(// overwrite with a different non‑null value
        Arguments.of(new String[] { "first", "second" }, "second"), // overwrite with null after a non‑null value
        Arguments.of(new String[] { "initial", null }, null));
    }

    @Test
    void testSetAddressStoresValue() {
        // given
        String address = "127.0.0.1";
        // when
        appender.setAddress(address);
        // then
        assertEquals(address, appender.getAddress(), "The address set via setAddress(String) should be returned by getAddress()");
    }

    @Test
    void testSetAddressAcceptsNull() {
        // given
        String address = null;
        // when
        appender.setAddress(address);
        // then
        assertNull(appender.getAddress(), "getAddress() should return null when setAddress(null) is called");
    }

    @Test
    void testSetAddressCanBeChangedMultipleTimes() {
        // given
        String first = "localhost";
        String second = "192.168.1.100";
        // when
        appender.setAddress(first);
        assertEquals(first, appender.getAddress(), "First address should be stored");
        appender.setAddress(second);
        // then
        assertEquals(second, appender.getAddress(), "Second address should replace the first one");
    }

    /**
     * Verifies that a single call to {@code setAddress} stores the exact
     * value that is later returned by {@code getAddress}. The test data
     * covers normal IPv4 strings, host names, empty strings, whitespace,
     * Unicode, very long strings, IPv6 literals, URL‑like strings, etc.
     */
    @ParameterizedTest(name = "[{index}] address=''{0}''")
    @MethodSource("singleAddressProvider")
    void testSetAddressSingleAssignments(String input, String expected) {
        // when
        appender.setAddress(input);
        // then
        assertEquals(expected, appender.getAddress(), () -> "Expected getAddress() to return the value assigned via setAddress()");
    }

    /**
     * Checks that subsequent calls to {@code setAddress} overwrite the
     * previously stored value. Each argument consists of an array of
     * addresses that are applied in order, and the expected final value.
     */
    @ParameterizedTest(name = "[{index}] addresses={0}")
    @MethodSource("multipleAddressProvider")
    void testSetAddressMultipleAssignments(String[] addresses, String expected) {
        // apply each address sequentially
        for (String addr : addresses) {
            appender.setAddress(addr);
        }
        // verify the final stored value
        assertEquals(expected, appender.getAddress(), () -> "After multiple setAddress calls the final value should match the expected one");
    }
}
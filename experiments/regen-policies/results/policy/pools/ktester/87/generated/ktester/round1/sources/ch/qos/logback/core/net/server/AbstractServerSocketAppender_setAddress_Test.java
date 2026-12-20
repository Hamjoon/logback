package ch.qos.logback.core.net.server;

import java.util.concurrent.Executor;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.net.ServerSocket;

class AbstractServerSocketAppender_setAddress_Test {

    private MinimalAppender appender;

    /**
     * Minimal concrete subclass required to instantiate {@link AbstractServerSocketAppender}.
     */
    private static class MinimalAppender extends AbstractServerSocketAppender<Object> {

        // ---------------------------------------------------------------------
        // Abstract method implementations – they are not used by the tests.
        // ---------------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No transformation needed for the test.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing needed for the test.
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Not required for the address test.
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // Not required for the address test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for every test method.
        appender = new MinimalAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // The appender does not hold external resources, but we stop it
        // to keep the lifecycle consistent with other tests.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments: the address to set and the expected
     * value returned by {@link AbstractServerSocketAppender#getAddress()}.
     */
    private static Stream<Arguments> addressProvider() {
        return Stream.of(// Typical IPv4 host:port string – unchanged storage.
        Arguments.of("127.0.0.1:5000", "127.0.0.1:5000"), // Empty string – should be stored as‑is.
        Arguments.of("", ""), // Null argument – getter must return null.
        Arguments.of(null, null), // Whitespace only – whitespace must be preserved.
        Arguments.of("   ", "   "), // IPv6 address with port – accepted verbatim.
        Arguments.of("[2001:db8::1]:8080", "[2001:db8::1]:8080"), // Very long address string – no hidden length limits.
        Arguments.of("very-long-address-string-.................................................................................", "very-long-address-string-................................................................................."));
    }

    @Test
    void setAddressShouldStoreTheProvidedValue() {
        // Given – the appender has just been created; address is initially null.
        assertNull(appender.getAddress(), "Address should be null before being set");
        // When – we set a new address.
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        // Then – the getter must return the same value.
        assertEquals(expected, appender.getAddress(), "Getter should return the address that was set via setAddress()");
    }

    @Test
    void setAddressShouldAcceptNullValue() {
        // When – we explicitly set a null address.
        appender.setAddress(null);
        // Then – the getter returns null without throwing.
        assertNull(appender.getAddress(), "Getter should return null after setAddress(null) is called");
    }

    @ParameterizedTest(name = "[{index}] setAddress(''{0}'') → getAddress() = ''{1}''")
    @MethodSource("addressProvider")
    void setAddress_ShouldStoreVariousInputsCorrectly(String input, String expected) {
        // When – the address is set (input may be null, empty, whitespace, etc.).
        appender.setAddress(input);
        // Then – the getter must return exactly what was supplied.
        assertEquals(expected, appender.getAddress(), () -> "Expected getAddress() to return the same value that was passed to setAddress()");
    }
}
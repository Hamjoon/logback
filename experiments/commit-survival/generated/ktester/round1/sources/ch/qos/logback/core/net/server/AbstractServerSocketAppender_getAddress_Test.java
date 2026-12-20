package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getAddress_Test {

    private TestAppender appender;

    /**
     * Concrete implementation of the abstract class used for testing.
     * It provides no‑op implementations for the socket‑related lifecycle
     * methods so that the tests focus solely on the address handling logic.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the tests.
        }

        /**
         * Override the socket‑creation hook.  The production implementation
         * would open a {@code ServerSocket}, but for unit testing we simply
         * do nothing – the superclass will still set the started flag.
         */
//         @Override
//         protected void startServer() {
//             // No‑op: avoid real network operations during tests.
//         }

        /**
         * Corresponding no‑op for the stop phase.
         */
//         @Override
//         protected void stopServer() {
//             // No‑op: nothing to clean up.
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> addressProvider() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // colon/port syntax
        Arguments.of("localhost:8080"), // Unicode characters
        Arguments.of("服务器"));
    }

    @Test
    @DisplayName("getAddress() returns null when no address has been set")
    void getAddressReturnsNullByDefault() {
        assertNull(appender.getAddress(), "Expected address to be null before any call to setAddress()");
    }

    @Test
    @DisplayName("setAddress(String) followed by getAddress() returns the same value")
    void setAddressThenGetAddressReturnsSameValue() {
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals(expected, appender.getAddress(), "getAddress() should return the value previously supplied to setAddress()");
    }

    @Test
    @DisplayName("setAddress(null) resets the address to null")
    void setAddressToNullResetsValue() {
        // First set a non‑null value to ensure the field changes.
        appender.setAddress("example.com");
        assertNotNull(appender.getAddress(), "Pre‑condition failed: address should be non‑null");
        // Now reset to null.
        appender.setAddress(null);
        assertNull(appender.getAddress(), "After setting address to null, getAddress() should return null");
    }

    @ParameterizedTest(name = "[{index}] setAddress(\"{0}\") → getAddress() = \"{0}\"")
    @MethodSource("addressProvider")
    @DisplayName("Various address strings are preserved by the getter")
    void variousAddressValuesArePreserved(String address) {
        appender.setAddress(address);
        assertEquals(address, appender.getAddress(), "The getter should return exactly the string that was set");
    }

    @Test
    @DisplayName("Calling setAddress() twice stores the last supplied value")
    void setAddressMultipleTimesKeepsLast() {
        appender.setAddress("10.0.0.1");
        appender.setAddress("10.0.0.2");
        assertEquals("10.0.0.2", appender.getAddress(), "After two calls, the getter should return the most recent value");
    }

    @Test
    @DisplayName("Address value remains unchanged after start() and stop() lifecycle")
    void addressUnchangedAfterStartStop() {
        // Use an ephemeral port (0) to avoid binding conflicts.
        appender.setPort(0);
        appender.setAddress("127.0.0.1");
        // Starting the appender should now succeed because startServer() is a no‑op.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Verify the address is still the one we set.
        assertEquals("127.0.0.1", appender.getAddress(), "Address must survive the start lifecycle");
        // Stop and ensure the value is still retained.
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
        assertEquals("127.0.0.1", appender.getAddress(), "Address must survive the stop lifecycle");
    }
}
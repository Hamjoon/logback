package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getAddress_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private TestAppender appender;

    /* -------------------------------------------------------------
     *  Minimal concrete implementation required for testing.
     * ------------------------------------------------------------- */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the tests.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the tests.
        }

        /**
         * Override {@code start()} and {@code stop()} so that they do not attempt
         * any network operations.  This keeps the unit tests fast and deterministic.
         */
        @Override
        public void start() {
            // No‑op: we only need the lifecycle hook for the “after start” test.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    static Stream<Arguments> addressProvider() {
        return Stream.of(// empty string – should be stored unchanged
        Arguments.of("", ""), // null – should be stored as null
        Arguments.of(null, null), // a normal IPv4 address (already covered by a non‑parameterised test,
        // but kept here for completeness)
        Arguments.of("127.0.0.1", "127.0.0.1"));
    }

    @Test
    void addressIsNullByDefault() {
        // When the appender is newly created, address should be null.
        assertNull(appender.getAddress(), "Expected address to be null before it is set");
    }

    @Test
    void setAndGetAddressReturnsSameValue() {
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals(expected, appender.getAddress(), "getAddress() should return the value previously set via setAddress()");
    }

    @Test
    void setAddressToNullResetsValue() {
        appender.setAddress("some.host");
        assertNotNull(appender.getAddress(), "Pre‑condition failed – address should be non‑null");
        appender.setAddress(null);
        assertNull(appender.getAddress(), "After setting the address to null, getAddress() should return null");
    }

    @ParameterizedTest(name = "[{index}] setAddress({0}) → getAddress() == {1}")
    @MethodSource("addressProvider")
    void setAddressVariousValues(String addressToSet, String expected) {
        // Act
        appender.setAddress(addressToSet);
        // Assert
        assertEquals(expected, appender.getAddress(), () -> "Expected getAddress() to return " + expected);
    }

    @Test
    void setAddressWithWhitespaceIsPreserved() {
        String value = "  localhost  ";
        appender.setAddress(value);
        assertEquals(value, appender.getAddress(), "Whitespace should be preserved – no trimming performed");
    }

    @Test
    void setVeryLongAddressIsStoredUnchanged() {
        // 1000 'a' characters
        String longAddress = "a".repeat(1000);
        appender.setAddress(longAddress);
        assertEquals(longAddress, appender.getAddress(), "A very long address should be stored without truncation");
    }

    @Test
    void setUnicodeAddressIsHandledCorrectly() {
        // Chinese characters meaning "server"
        String unicode = "服务器";
        appender.setAddress(unicode);
        assertEquals(unicode, appender.getAddress(), "Unicode strings must be stored and returned unchanged");
    }

    @Test
    void setInvalidIpAddressIsStoredAsLiteral() {
        String invalidIp = "999.999.999.999";
        appender.setAddress(invalidIp);
        assertEquals(invalidIp, appender.getAddress(), "The setter stores the literal string even if it is not a valid IP");
    }

    @Test
    void secondSetAddressOverridesFirst() {
        appender.setAddress("first");
        appender.setAddress("second");
        assertEquals("second", appender.getAddress(), "The most recent call to setAddress should overwrite the previous value");
    }

    @Test
    void setAddressAfterStartIsNotAffectedByLifecycle() {
        // Start the appender – the overridden start() does nothing, avoiding side‑effects.
        appender.start();
        String afterStart = "afterStart";
        appender.setAddress(afterStart);
        assertEquals(afterStart, appender.getAddress(), "Setting address after start should be reflected by getAddress()");
    }

    @Test
    void nullThenValidAddressKeepsLatestNonNull() {
        appender.setAddress(null);
        assertNull(appender.getAddress(), "After setting null, address should be null");
        String later = "nullThenValid";
        appender.setAddress(later);
        assertEquals(later, appender.getAddress(), "A later non‑null value must replace a previous null");
    }
}

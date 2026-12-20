package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setAddress_Test {

    private TestServerSocketAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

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
        protected void append(Object event) {
            // Not used in these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestServerSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments: the address to set and the expected value
     * returned by {@link AbstractServerSocketAppender#getAddress()}.
     */
    private static Stream<Arguments> addressProvider() {
        // Very long string (10 000 'a' characters)
        String longString = "a".repeat(10_000);
        return Stream.of(// Standard non‑null address
        Arguments.of("localhost:8080", "localhost:8080"), // Empty string (already covered above, but kept for completeness)
        Arguments.of("", ""), // Null (already covered above, but kept for completeness)
        Arguments.of(null, null), // Leading/trailing whitespace
        Arguments.of("   leading-and-trailing-spaces   ", "   leading-and-trailing-spaces   "), // Host without explicit port
        Arguments.of("localhost", "localhost"), // IPv6 literal with port
        Arguments.of("[2001:db8::1]:9090", "[2001:db8::1]:9090"), // Unicode characters and emoji
        Arguments.of("特殊字符-ß-Ω-🚀", "特殊字符-ß-Ω-🚀"), // Very long address string
        Arguments.of(longString, longString), // Port zero (still just a string)
        Arguments.of("localhost:0", "localhost:0"), // Control characters (newline + tab)
        Arguments.of("\n\t", "\n\t"));
    }

    @Test
    void setAddress_withNull_shouldStoreNull() {
        // GIVEN
        String address = null;
        // WHEN
        appender.setAddress(address);
        // THEN
        assertNull(appender.getAddress(), "getAddress() should return null after setAddress(null)");
    }

    @Test
    void setAddress_withEmptyString_shouldStoreEmpty() {
        // GIVEN
        String address = "";
        // WHEN
        appender.setAddress(address);
        // THEN
        assertEquals(address, appender.getAddress(), "getAddress() should return the empty string that was set");
    }

    @Test
    void setAddress_withValidHost_shouldStoreExactValue() {
        // GIVEN
        String address = "localhost";
        // WHEN
        appender.setAddress(address);
        // THEN
        assertEquals(address, appender.getAddress(), "getAddress() should return the exact address that was set");
    }

    @Test
    void setAddress_multipleCalls_lastValueWins() {
        // GIVEN
        String first = "127.0.0.1";
        String second = "example.com";
        // WHEN
        appender.setAddress(first);
        appender.setAddress(second);
        // THEN
        assertEquals(second, appender.getAddress(), "The last call to setAddress should overwrite the previous value");
    }

    @ParameterizedTest(name = "setAddress(''{0}'') → getAddress() = ''{1}''")
    @MethodSource("addressProvider")
    void setAddress_parameterized(String address, String expected) {
        // WHEN
        appender.setAddress(address);
        // THEN
        if (expected == null) {
            assertNull(appender.getAddress(), "Expected getAddress() to return null for input null");
        } else {
            assertEquals(expected, appender.getAddress(), "getAddress() should return the exact string that was set");
            // Additional sanity check for the very‑long string case
            if (expected.length() == 10_000) {
                assertEquals(10_000, appender.getAddress().length(), "Length of stored address should be 10 000 characters");
            }
        }
    }
}

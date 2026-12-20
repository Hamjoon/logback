package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class OnPrintStreamStatusListenerBase_setPrefix_Test {

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            // For the purpose of these tests the actual stream is irrelevant.
            return System.out;
        }

        @Override
        public void addStatusEvent(Status status) {
            // No‑op for testing.
        }

        @Override
        public String getPrefix() {
            return this.prefix;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        listener = new TestListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the GC in long test suites.
        listener = null;
    }

    /**
     * Supplies the arguments for {@link #setPrefix_behaviour(String, String)}.
     */
    private static Stream<Arguments> providePrefixValues() {
        return Stream.of(// Normal non‑empty string
        Arguments.of("TestPrefix", "TestPrefix"), // Empty string – should be stored unchanged
        Arguments.of("", ""), // Null – the method does not guard against null
        Arguments.of(null, null));
    }

    @Test
    void setPrefix_assignsGivenValue() {
        // given
        String expected = "my-prefix";
        // when
        listener.setPrefix(expected);
        // then
        assertEquals(expected, listener.getPrefix(), "The prefix set via setPrefix should be returned by getPrefix");
    }

    @Test
    void setPrefix_allowsNullValue() {
        // given
        String expected = null;
        // when
        listener.setPrefix(expected);
        // then
        assertNull(listener.getPrefix(), "Setting a null prefix should result in getPrefix returning null");
    }

    @Test
    void setPrefix_overwritesPreviousValue() {
        // given
        listener.setPrefix("first");
        String expected = "second";
        // when
        listener.setPrefix(expected);
        // then
        assertEquals(expected, listener.getPrefix(), "A subsequent call to setPrefix should replace the previous value");
    }

    /**
     * Parameterized test covering the basic behaviours of {@code setPrefix}:
     * <ul>
     *   <li>setting a normal non‑empty string</li>
     *   <li>setting an empty string</li>
     *   <li>setting {@code null}</li>
     * </ul>
     *
     * The expected value is asserted via {@link #getPrefix()}.
     */
    @ParameterizedTest(name = "{index}: setPrefix({0}) → expect {1}")
    @MethodSource("providePrefixValues")
    void setPrefix_behaviour(String input, String expected) {
        // when
        listener.setPrefix(input);
        // then
        assertEquals(expected, listener.getPrefix(), () -> "After setPrefix(\"" + input + "\") getPrefix() should return " + expected);
    }
}

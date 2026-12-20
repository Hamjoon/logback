package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;

class FixedWindowRollingPolicy_setMinIndex_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    /**
     * Helper class to hold either a single int or an int array (for the two‑call scenario).
     * The {@code toString()} implementation returns the description, which allows the
     * {@code @ParameterizedTest(name = "...")} placeholder {@code {0}} to display a
     * readable name.
     */
    private static class ArgumentsHolder {

        // length 1 for single call, length 2 for two calls
        final int[] values;

        final String description;

        ArgumentsHolder(int value, String description) {
            this.values = new int[] { value };
            this.description = description;
        }

        ArgumentsHolder(int[] values, String description) {
            this.values = values;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor sets default values (minIndex = 1, maxIndex = 7) according to the library docs.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test.
        policy = null;
    }

    /**
     * Provides a stream of arguments for {@link #setMinIndex_parameterized(int, String)}.
     *
     * Each element contains the value to set and a human‑readable description.
     */
    private static Stream<ArgumentsHolder> minIndexProvider() {
        return Stream.of(new ArgumentsHolder(0, "zero"), new ArgumentsHolder(5, "typical positive value"), new ArgumentsHolder(-3, "negative value"), new ArgumentsHolder(Integer.MAX_VALUE, "maximum int value"), new ArgumentsHolder(Integer.MIN_VALUE, "minimum int value"), // The "multiple calls" case is expressed as two sequential values.
        new ArgumentsHolder(new int[] { 10, 20 }, "two successive calls, final should be 20"));
    }

    @Test
    @DisplayName("Default minIndex is 1")
    void defaultMinIndex_isOne() {
        assertEquals(1, policy.getMinIndex(), "The constructor should initialise minIndex to 1");
    }

    @Test
    @DisplayName("setMinIndex updates the internal minIndex field")
    void setMinIndex_updatesField() {
        int newMin = 5;
        policy.setMinIndex(newMin);
        assertEquals(newMin, policy.getMinIndex(), "setMinIndex should store the provided value");
    }

    @Test
    @DisplayName("setMinIndex can be called multiple times")
    void setMinIndex_multipleCalls() {
        int first = 3;
        int second = 8;
        policy.setMinIndex(first);
        assertEquals(first, policy.getMinIndex(), "First call to setMinIndex should be reflected");
        policy.setMinIndex(second);
        assertEquals(second, policy.getMinIndex(), "Second call to setMinIndex should overwrite the previous value");
    }

    @Test
    @DisplayName("setMinIndex accepts zero and negative values")
    void setMinIndex_acceptsZeroAndNegative() {
        policy.setMinIndex(0);
        assertEquals(0, policy.getMinIndex(), "Zero should be accepted as a valid minIndex");
        int negative = -4;
        policy.setMinIndex(negative);
        assertEquals(negative, policy.getMinIndex(), "Negative values should be stored as‑is (no validation in the setter)");
    }

    @ParameterizedTest(name = "setMinIndex with {0.description}")
    @MethodSource("minIndexProvider")
    void setMinIndex_parameterized(ArgumentsHolder holder) {
        // If two values are supplied we simulate two successive calls.
        if (holder.values.length == 2) {
            policy.setMinIndex(holder.values[0]);
            // Verify the intermediate state just for completeness.
            assertEquals(holder.values[0], policy.getMinIndex(), "First call should store " + holder.values[0]);
            policy.setMinIndex(holder.values[1]);
            assertEquals(holder.values[1], policy.getMinIndex(), "Second call should overwrite with " + holder.values[1]);
        } else {
            int value = holder.values[0];
            policy.setMinIndex(value);
            assertEquals(value, policy.getMinIndex(), "setMinIndex should store the value " + value);
        }
    }

    @Test
    @DisplayName("setMinIndex does not affect maxIndex when minIndex > maxIndex")
    void setMinIndex_doesNotChangeMaxIndex_whenGreater() {
        // Arrange: set maxIndex first
        policy.setMaxIndex(5);
        assertEquals(5, policy.getMaxIndex(), "Pre‑condition: maxIndex should be 5");
        // Act: set a larger minIndex
        policy.setMinIndex(10);
        // Assert: minIndex reflects the new value, maxIndex remains unchanged
        assertAll("verify independent fields", () -> assertEquals(10, policy.getMinIndex(), "minIndex should be updated to 10"), () -> assertEquals(5, policy.getMaxIndex(), "maxIndex should stay at 5"));
    }

    @Test
    @DisplayName("setMinIndex does not affect maxIndex when minIndex < maxIndex")
    void setMinIndex_doesNotChangeMaxIndex_whenSmaller() {
        // Arrange: set maxIndex first
        policy.setMaxIndex(10);
        assertEquals(10, policy.getMaxIndex(), "Pre‑condition: maxIndex should be 10");
        // Act: set a smaller minIndex
        policy.setMinIndex(5);
        // Assert: both fields retain their independently set values
        assertAll("verify independent fields", () -> assertEquals(5, policy.getMinIndex(), "minIndex should be updated to 5"), () -> assertEquals(10, policy.getMaxIndex(), "maxIndex should stay at 10"));
    }

    @Test
    @DisplayName("Calling start() after setting minIndex preserves the value")
    void start_doesNotResetMinIndex() {
        // The FixedWindowRollingPolicy requires a parent appender before start().
        FileAppender<Object> dummyAppender = new FileAppender<>();
        dummyAppender.setContext(new ContextBase());
        // The parent FileAppender also requires a file name to satisfy the
        // "File" option validation performed inside FixedWindowRollingPolicy.start().
        dummyAppender.setFile("dummy.log");
        policy.setParent(dummyAppender);
        // The FixedWindowRollingPolicy also requires a file name pattern before start().
        policy.setFileNamePattern("test-%i.log");
        policy.setMinIndex(7);
        // start() is part of the public API; we expect it not to alter minIndex
        policy.start();
        assertEquals(7, policy.getMinIndex(), "minIndex should remain unchanged after start()");
    }
}

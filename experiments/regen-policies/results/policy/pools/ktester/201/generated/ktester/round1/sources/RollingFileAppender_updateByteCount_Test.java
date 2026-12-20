package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class RollingFileAppender_updateByteCount_Test {

    private TestRollingFileAppender<Object> appender;

    /**
     * Test‑specific subclass that captures the argument passed to
     * {@code incrementByteCount}.  The superclass implementation is *not*
     * invoked to avoid NPEs caused by a missing {@code TriggeringPolicy}.
     */
    private static class TestRollingFileAppender<E> extends RollingFileAppender<E> {

        // sentinel value – indicates that incrementByteCount was never called
        private long lastIncrement = Long.MIN_VALUE;

        @Override
        void incrementByteCount(long increment) {
            // Record the value; do NOT delegate to super (which would need a TriggeringPolicy)
            this.lastIncrement = increment;
        }

        long getLastIncrement() {
            return lastIncrement;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestRollingFileAppender<>();
        // Starting the appender is harmless and mirrors typical usage.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a human‑readable description (useful for test naming),</li>
     *   <li>the byte array to pass to {@code updateByteCount},</li>
     *   <li>the expected length that should be forwarded.</li>
     * </ul>
     */
    private static Stream<Arguments> byteArrayProvider() {
        return Stream.of(// empty array → length 0
        Arguments.of("empty array", new byte[0], 0L), // single element array → length 1
        Arguments.of("single‑element array", new byte[] { 0 }, 1L), // typical 4‑element array
        Arguments.of("four‑element array (positive values)", new byte[] { 10, 20, 30, 40 }, 4L), // four‑element array with mixed sign values
        Arguments.of("four‑element array (mixed sign values)", new byte[] { -1, -128, 127, 0 }, 4L), // large array of length 1000
        Arguments.of("large array (length 1000)", generateByteArray(1000), 1000L));
    }

    /**
     * Helper that creates a {@code byte[]} of the requested size where each
     * element is set to its index modulo 256.  This produces deterministic,
     * non‑null data without caring about the actual values – only the length
     * matters for the method under test.
     */
    private static byte[] generateByteArray(int size) {
        byte[] arr = new byte[size];
        for (int i = 0; i < size; i++) {
            arr[i] = (byte) (i & 0xFF);
        }
        return arr;
    }

    @Test
    @DisplayName("updateByteCount(null) does not invoke incrementByteCount")
    void whenByteArrayIsNull_incrementNotCalled() {
        // Act
        appender.updateByteCount(null);
        // Assert – the sentinel value indicates that incrementByteCount was never called.
        assertEquals(Long.MIN_VALUE, appender.getLastIncrement(), "incrementByteCount should not be called for a null argument");
    }

    @Test
    @DisplayName("updateByteCount(non‑null array) forwards array length to incrementByteCount")
    void whenByteArrayIsNonNull_incrementCalledWithLength() {
        // Arrange
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        // Act
        appender.updateByteCount(data);
        // Assert
        assertEquals(data.length, appender.getLastIncrement(), "incrementByteCount should be called with the length of the supplied array");
    }

    @Test
    @DisplayName("updateByteCount(empty array) forwards zero length to incrementByteCount")
    void whenByteArrayIsEmpty_incrementCalledWithZero() {
        // Arrange
        byte[] empty = new byte[0];
        // Act
        appender.updateByteCount(empty);
        // Assert
        assertEquals(0, appender.getLastIncrement(), "incrementByteCount should be called with 0 for an empty array");
    }

    /**
     * Parameterized test that covers all non‑null scenarios described in the
     * supplied JSON test cases.  The test verifies that the length of the
     * provided array is forwarded unchanged to {@code incrementByteCount}.
     */
    @ParameterizedTest(name = "{index} ⇒ array length = {1} – {0}")
    @MethodSource("byteArrayProvider")
    @DisplayName("updateByteCount(non‑null array) forwards correct length")
    void whenByteArrayIsProvided_incrementCalledWithLength(String description, byte[] byteArray, long expectedLength) {
        // Act
        appender.updateByteCount(byteArray);
        // Assert
        assertEquals(expectedLength, appender.getLastIncrement(), () -> "incrementByteCount should be called with the length of the supplied array: " + description);
    }
}

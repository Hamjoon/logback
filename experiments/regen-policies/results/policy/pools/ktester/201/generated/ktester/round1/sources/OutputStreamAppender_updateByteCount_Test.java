package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_updateByteCount_Test {

    private TestableOutputStreamAppender appender;

    /**
     * Concrete subclass that makes the protected method accessible for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {

        /**
         * Delegates to the protected {@code updateByteCount} implementation.
         */
        void callUpdateByteCount(byte[] bytes) {
            super.updateByteCount(bytes);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        appender = new TestableOutputStreamAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test – this mirrors the
        // lifecycle used by the real framework but is harmless here.
        appender.stop();
    }

    /**
     * Provides a variety of byte arrays (including {@code null}) that should be
     * accepted by {@code updateByteCount} without throwing.
     */
    private static Stream<byte[]> byteArrayProvider() {
        return Stream.of(// null array
        null, // empty array
        new byte[0], // single‑byte array
        new byte[] { 0x01 }, // typical multi‑byte
        new byte[] { 0x00, 0x7F, (byte) 0xFF, 0x10, 0x20 }, // 1 MiB of zeros
        new byte[1024 * 1024]);
    }

    @Test
    @DisplayName("updateByteCount handles a null byte array without throwing")
    void updateByteCount_nullArray() {
        assertDoesNotThrow(() -> appender.callUpdateByteCount(null), "Calling updateByteCount with null should not throw any exception");
    }

    @Test
    @DisplayName("updateByteCount handles an empty byte array without throwing")
    void updateByteCount_emptyArray() {
        assertDoesNotThrow(() -> appender.callUpdateByteCount(new byte[0]), "Calling updateByteCount with an empty array should not throw any exception");
    }

    @Test
    @DisplayName("updateByteCount accepts a normal non‑empty byte array without throwing")
    void updateByteCount_normalArray() {
        byte[] data = "sample".getBytes();
        assertDoesNotThrow(() -> appender.callUpdateByteCount(data), "Calling updateByteCount with a non‑empty array should not throw any exception");
    }

    @ParameterizedTest(name = "[{index}] updateByteCount with array length={0}")
    @MethodSource("byteArrayProvider")
    @DisplayName("updateByteCount must not throw for various input arrays")
    void updateByteCount_behaviour(byte[] bytes) {
        assertDoesNotThrow(() -> appender.callUpdateByteCount(bytes), "Calling updateByteCount with array " + Arrays.toString(bytes) + " should not throw");
    }

    @Test
    @DisplayName("updateByteCount must not modify the supplied byte array")
    void updateByteCount_immutability() {
        byte[] original = new byte[] { (byte) 0xAA, (byte) 0x55, (byte) -128, (byte) 127 };
        byte[] copy = Arrays.copyOf(original, original.length);
        // Call the method – we only care that it does not alter the buffer.
        assertDoesNotThrow(() -> appender.callUpdateByteCount(original), "Method should not throw when processing a normal array");
        // Verify immutability.
        assertArrayEquals(copy, original, "The byte array must remain unchanged after updateByteCount execution");
    }
}

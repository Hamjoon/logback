package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DirectJson_writeBoolean_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // DirectJson creates its own direct ByteBuffer internally, so we just need a fresh instance.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} with the given capacity into the
     * private {@code buffer} field of {@link DirectJson}.
     */
    private void injectBuffer(int capacity) throws ReflectiveOperationException {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        // Use a non‑direct buffer for simplicity; the class only needs a ByteBuffer.
        ByteBuffer buf = ByteBuffer.allocate(capacity);
        bufferField.set(directJson, buf);
    }

    /**
     * Parameter source for normal (non‑exception) scenarios.
     *
     * Each {@code Object[]} contains:
     *   0 – boolean value to write,
     *   1 – buffer capacity,
     *   2 – expected byte array (as a primitive byte[]).
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// true with ample capacity
        Arguments.of(true, 10, new byte[] { 't', 'r', 'u', 'e', ',' }), // false with ample capacity
        Arguments.of(false, 10, new byte[] { 'f', 'a', 'l', 's', 'e', ',' }), // true with exact fit (4 + 1)
        Arguments.of(true, 5, new byte[] { 't', 'r', 'u', 'e', ',' }), // false with exact fit (5 + 1)
        Arguments.of(false, 6, new byte[] { 'f', 'a', 'l', 's', 'e', ',' }));
    }

    /**
     * Parameter source for overflow scenarios.
     *
     * Each {@code Object[]} contains:
     *   0 – boolean value to write,
     *   1 – buffer capacity that is too small,
     */
    private static Stream<Arguments> overflowCases() {
        return Stream.of(// true needs 5 bytes, capacity 4 -> overflow
        Arguments.of(true, 4), // false needs 6 bytes, capacity 5 -> overflow
        Arguments.of(false, 5));
    }

    @Test
    void writeBoolean_true_isWrittenCorrectly() {
        // given
        boolean value = true;
        // default DirectJson constructor likely creates a buffer with sufficient size;
        // we rely on the class's internal behaviour for this simple sanity check.
        // when
        directJson.writeBoolean(value);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { 't', 'r', 'u', 'e', ',' };
        assertArrayEquals(expected, actual, "The JSON representation of true should be \"true,\"");
    }

    @Test
    void writeBoolean_false_isWrittenCorrectly() {
        // given
        boolean value = false;
        // when
        directJson.writeBoolean(value);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { 'f', 'a', 'l', 's', 'e', ',' };
        assertArrayEquals(expected, actual, "The JSON representation of false should be \"false,\"");
    }

    @ParameterizedTest(name = "[{index}] writeBoolean({0}) with capacity {1}")
    @MethodSource("normalCases")
    @DisplayName("writeBoolean writes correct bytes when buffer has enough space")
    void writeBoolean_normalScenarios(boolean value, int capacity, byte[] expected) throws Exception {
        // given
        injectBuffer(capacity);
        // when
        directJson.writeBoolean(value);
        byte[] actual = directJson.flush();
        // then
        assertArrayEquals(expected, actual, () -> "Expected bytes " + java.util.Arrays.toString(expected) + " but got " + java.util.Arrays.toString(actual));
    }

    @ParameterizedTest(name = "[{index}] writeBoolean({0}) with insufficient capacity {1}")
    @MethodSource("overflowCases")
    @DisplayName("writeBoolean throws BufferOverflowException when buffer is too small")
    void writeBoolean_overflowScenarios(boolean value, int capacity) throws Exception {
        // given
        injectBuffer(capacity);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.writeBoolean(value), "Expected BufferOverflowException for value " + value + " with capacity " + capacity);
    }

    @Test
    @DisplayName("writeBoolean sequence: true then false concatenates correctly")
    void writeBoolean_sequenceTrueFalse() throws Exception {
        // given: capacity enough for "true,false," => 5 + 6 = 11 bytes
        injectBuffer(12);
        // when
        directJson.writeBoolean(true);
        directJson.writeBoolean(false);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = new byte[] { // true,
        't', // true,
        'r', // true,
        'u', // true,
        'e', // true,
        ',', // false,
        'f', // false,
        'a', // false,
        'l', // false,
        's', // false,
        'e', // false,
        ',' };
        assertArrayEquals(expected, actual, "The concatenated output should be \"true,false,\"");
    }
}
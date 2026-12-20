package ch.qos.logback.core.encoder;

import java.util.Random;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_readInt_Test {

    private static final int BA_SIZE = 16;

    private byte[] byteArray;

    private Random random;

    @BeforeEach
    void setupBeforeEach() {
        // fresh array for each test to avoid cross‑test contamination
        byteArray = new byte[BA_SIZE];
        // deterministic randomness – makes the test repeatable
        random = new Random(18532235L);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and make sure no lingering state leaks to the next test
        byteArray = null;
        random = null;
    }

    /**
     * Writes an int into {@code byteArray} using the public {@code writeInt}
     * method and then reads it back with the method under test.
     */
    private void verifyLoop(byte[] ba, int offset, int expected) {
        // Use the already‑tested writeInt as a reliable way to produce the byte pattern
        ByteArrayUtil.writeInt(ba, offset, expected);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("Failed at offset %d for value %d", offset, expected));
    }

    /**
     * Converts an {@code Integer[]} (or {@code int[]}) to a {@code byte[]}
     */
    private static byte[] toByteArray(int[] ints) {
        if (ints == null) {
            return null;
        }
        byte[] ba = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            ba[i] = (byte) ints[i];
        }
        return ba;
    }

    private static Stream<Arguments> standardReadProvider() {
        return Stream.of(// Read a simple positive integer (0x00000102) from the start of the array.
        Arguments.of("simple positive integer", new int[] { 0, 0, 1, 2 }, 0, 258), // All bytes are 0xFF, which should produce the signed int -1.
        Arguments.of("all bytes 0xFF → -1", new int[] { 255, 255, 255, 255 }, 0, -1), // Read 0x12345678 from a non‑zero offset (offset 4) within a larger array.
        Arguments.of("non‑zero offset read", new int[] { 0, 0, 0, 0, 0x12, 0x34, 0x56, 0x78 }, 4, 0x12345678), // Maximum positive int (0x7FFFFFFF) should be read correctly.
        Arguments.of("maximum positive int", new int[] { 127, 255, 255, 255 }, 0, Integer.MAX_VALUE), // Minimum (most negative) int (0x80000000) should be read correctly.
        Arguments.of("minimum negative int", new int[] { 128, 0, 0, 0 }, 0, Integer.MIN_VALUE));
    }

    private static Stream<Arguments> boundaryOffsetProvider() {
        return Stream.of(// Offset points to the last possible start (array length 6, offset 2). Reads bytes 3,4,5,6 → 0x03040506.
        Arguments.of("last possible start offset", new int[] { 1, 2, 3, 4, 5, 6 }, 2, 0x03040506));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Passing a null byte array should result in a NullPointerException.
        Arguments.of("null array", null, 0, NullPointerException.class), // Negative offset should cause an ArrayIndexOutOfBoundsException.
        Arguments.of("negative offset", new int[] { 0, 1, 2, 3 }, -1, ArrayIndexOutOfBoundsException.class), // Array shorter than 4 bytes cannot be read; expect ArrayIndexOutOfBoundsException.
        Arguments.of("array too short (3 bytes)", new int[] { 0, 1, 2 }, 0, ArrayIndexOutOfBoundsException.class), // Offset 2 on a 5‑byte array would require bytes at indices 2‑5, which exceeds the array bounds.
        Arguments.of("offset exceeds bounds", new int[] { 0, 1, 2, 3, 4 }, 2, ArrayIndexOutOfBoundsException.class));
    }

    /* -------------------------------------------------------------
     * Tests
     * ------------------------------------------------------------- */
    @Test
    void smoke() {
        // Fixed offsets and boundary integer values
        verifyLoop(byteArray, 0, 0);
        verifyLoop(byteArray, 0, 10);
        verifyLoop(byteArray, 0, Integer.MAX_VALUE);
        verifyLoop(byteArray, 0, Integer.MIN_VALUE);
    }

    @Test
    void random() {
        // 100 000 random values – mirrors the original test suite
        for (int i = 0; i < 100_000; i++) {
            // keep space for 4 bytes
            int offset = random.nextInt(BA_SIZE - 4);
            int value = random.nextInt();
            verifyLoop(byteArray, offset, value);
        }
    }

    @Test
    void specificBytePatterns() {
        // Directly construct byte arrays to verify the bit‑shifting logic
        // 0x01020304 => 16909060
        byteArray[0] = 0x01;
        byteArray[1] = 0x02;
        byteArray[2] = 0x03;
        byteArray[3] = 0x04;
        assertEquals(0x01020304, ByteArrayUtil.readInt(byteArray, 0));
        // Negative number: 0xFFFEFDFC => -16909060
        byteArray[0] = (byte) 0xFF;
        byteArray[1] = (byte) 0xFE;
        byteArray[2] = (byte) 0xFD;
        byteArray[3] = (byte) 0xFC;
        assertEquals(0xFFFEFDFC, ByteArrayUtil.readInt(byteArray, 0));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardReadProvider")
    void standardReads(String description, int[] baValues, int offset, int expected) {
        byte[] ba = toByteArray(baValues);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("%s – expected %d but got %d", description, expected, actual));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryOffsetProvider")
    void boundaryOffsets(String description, int[] baValues, int offset, int expected) {
        byte[] ba = toByteArray(baValues);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("%s – expected %d but got %d", description, expected, actual));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void errorHandling(String description, int[] baValues, int offset, Class<? extends Throwable> expectedException) {
        byte[] ba = toByteArray(baValues);
        assertThrows(expectedException, () -> ByteArrayUtil.readInt(ba, offset), () -> description + " – expected exception " + expectedException.getSimpleName());
    }
}
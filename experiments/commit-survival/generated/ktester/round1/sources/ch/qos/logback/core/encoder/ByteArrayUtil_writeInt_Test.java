package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_Test {

    private static final int BA_SIZE = 16;

    private byte[] byteArray;

    private Random random;

    @BeforeEach
    void setupBeforeEach() {
        byteArray = new byte[BA_SIZE];
        // Fixed seed makes the test deterministic.
        random = new Random(18532235L);
    }

    /**
     * Helper that writes an int into the supplied array at the given offset,
     * reads it back and asserts equality.
     *
     * @param ba       the byte array to operate on
     * @param offset   the start index where the int is written
     * @param expected the integer value to write and later verify
     */
    private void verifyLoop(byte[] ba, int offset, int expected) {
        ByteArrayUtil.writeInt(ba, offset, expected);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("Failed at offset %d for value %d (0x%08X)", offset, expected, expected));
    }

    /**
     * Supplies the normal (successful) test cases.
     */
    private static Stream<Arguments> normalWriteCases() {
        return Stream.of(// Normal operation - simple write at start
        arguments(new byte[] { 0, 0, 0, 0 }, 0, // 16909060
        0x01020304, new byte[] { 1, 2, 3, 4 }, "Writes a positive int in big‑endian order into an empty array starting at index 0."), // Normal operation - write negative int (all bits 1)
        arguments(new byte[] { 0, 0, 0, 0 }, 0, -1, new byte[] { -1, -1, -1, -1 }, "Writes -1 (0xFFFFFFFF) and verifies that each byte becomes 0xFF (signed -1)."), // Normal operation - write at non‑zero offset
        arguments(new byte[] { 0, 0, 0, 0, 0 }, 1, // 0x7FFFFFFF
        Integer.MAX_VALUE, new byte[] { 0, 127, -1, -1, -1 }, "Writes Integer.MAX_VALUE starting at index 1; first element stays unchanged."), // Normal operation - write Integer.MIN_VALUE at offset 2
        arguments(new byte[] { 0, 0, 0, 0, 0, 0 }, 2, // 0x80000000
        Integer.MIN_VALUE, new byte[] { 0, 0, -128, 0, 0, 0 }, "Writes Integer.MIN_VALUE (most‑significant byte 0x80 = -128) starting at index 2."), // Write mixed‑sign bytes (0x00FF00FF)
        arguments(new byte[] { 0, 0, 0, 0 }, 0, 0x00FF00FF, new byte[] { 0, -1, 0, -1 }, "0x00FF00FF should produce bytes [0x00, 0xFF, 0x00, 0xFF]; 0xFF is -1 in signed byte representation."), // Write int with MSB and LSB set (0x80000001)
        arguments(new byte[] { 0, 0, 0, 0 }, 0, // 0x80000001 as signed int
        -2147483647, new byte[] { -128, 0, 0, 1 }, "0x80000001 has most‑significant byte 0x80 (-128) and least‑significant byte 0x01 (1)."), // Exact fit on minimal array with Integer.MAX_VALUE
        arguments(new byte[] { 0, 0, 0, 0 }, 0, Integer.MAX_VALUE, new byte[] { 127, -1, -1, -1 }, "Array length 4, offset 0, write Integer.MAX_VALUE (0x7FFFFFFF)."), // Boundary write at end of array
        arguments(new byte[] { 0, 0, 0, 0, 0, 0, 0, 0 }, 4, // 2864434397 as unsigned, fits in signed int as negative value
        0xAABBCCDD, new byte[] { 0, 0, 0, 0, -85, -51, -68, -51 }, "Array length 8, write 0xAABBCCDD at offset 4 (the last four positions)."), // Write zero int does not affect other bytes
        arguments(new byte[] { 9, 9, 9, 9, 9, 9 }, 1, 0, new byte[] { 9, 0, 0, 0, 0, 9 }, "Write integer 0 at offset 1 in a pre‑filled array. Bytes 1‑4 become 0 while the first and last elements remain unchanged."));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Error handling - offset causes out‑of‑bounds
        arguments(new byte[] { 0, 0, 0 }, 1, 123456, ArrayIndexOutOfBoundsException.class, "Array length 3, writing 4 bytes starting at index 1 exceeds bounds."), // Error handling - negative offset
        arguments(new byte[] { 0, 0, 0, 0 }, -1, 0, ArrayIndexOutOfBoundsException.class, "Negative offset is illegal; should throw AIOOBE."), // Error handling - null byte array
        arguments(null, 0, 0, NullPointerException.class, "Passing a null byte array should result in NPE."), // Error handling - empty array
        arguments(new byte[] {}, 0, 12345, ArrayIndexOutOfBoundsException.class, "Writing to an empty array should throw AIOOBE regardless of offset."), // Error handling - offset too large for array length
        arguments(new byte[] { 0, 0, 0, 0, 0 }, 2, 65535, ArrayIndexOutOfBoundsException.class, "Array length 5, offset 2 would require indices 2‑5; index 5 is out of bounds."));
    }

    /**
     * Simple deterministic checks for a few corner‑case values.
     */
    @Test
    void smoke() {
        verifyLoop(byteArray, 0, 0);
        verifyLoop(byteArray, 0, 10);
        verifyLoop(byteArray, 0, Integer.MAX_VALUE);
        verifyLoop(byteArray, 0, Integer.MIN_VALUE);
    }

    /**
     * Randomised test that writes and reads back 100 000 integers at random offsets.
     */
    @Test
    void random() {
        for (int i = 0; i < 100_000; i++) {
            // ensure space for 4 bytes
            int offset = random.nextInt(BA_SIZE - 4);
            int value = random.nextInt();
            verifyLoop(byteArray, offset, value);
        }
    }

    /**
     * Tests normal (non‑exceptional) writes using a variety of inputs.
     *
     * The expected byte arrays are expressed with signed byte literals
     * because Java's {@code byte} type is signed.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("normalWriteCases")
    void writeInt_normalCases(byte[] initial, int offset, int value, byte[] expected, String description) {
        // make a defensive copy so the original array from the provider stays untouched
        byte[] actual = initial.clone();
        ByteArrayUtil.writeInt(actual, offset, value);
        assertArrayEquals(expected, actual, description);
    }

    /**
     * Tests overlapping writes as described in the JSON group.
     * The first write fills the first four bytes with zeros,
     * the second write (starting at offset 2) overwrites part of that area.
     */
    @Test
    void writeInt_overlappingWrites() {
        byte[] ba = new byte[] { 0, 0, 0, 0, 0, 0 };
        // first write zeros at offset 0
        ByteArrayUtil.writeInt(ba, 0, 0);
        assertArrayEquals(new byte[] { 0, 0, 0, 0, 0, 0 }, ba, "After first write of 0, the array should stay all zeros.");
        // second write 0x01020304 at offset 2
        ByteArrayUtil.writeInt(ba, 2, 0x01020304);
        assertArrayEquals(new byte[] { 0, 0, 1, 2, 3, 4 }, ba, "Overlapping write should produce [0,0,1,2,3,4].");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("exceptionCases")
    void writeInt_throwsExpectedException(byte[] initial, int offset, int value, Class<? extends Throwable> expectedException, String description) {
        Executable exec = () -> ByteArrayUtil.writeInt(initial, offset, value);
        Throwable thrown = assertThrows(expectedException, exec, () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
        // optional: verify message contains offset information (not required by spec)
        assertNotNull(thrown);
    }
}
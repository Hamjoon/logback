package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained from the template, though not used
@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_Test {

    /**
     * Size of the working byte array – must be at least 4 bytes.
     */
    private static final int BA_SIZE = 16;

    /**
     * Working array that is reused for each test case.
     */
    private byte[] byteArray;

    /**
     * Deterministic random source for the “random” test.
     */
    private Random random;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh array for each test to avoid cross‑test contamination.
        byteArray = new byte[BA_SIZE];
        // Use a fixed seed so the test is repeatable.
        random = new Random(18532235L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and guard against accidental reuse.
        byteArray = null;
        random = null;
    }

    /**
     * Writes {@code expected} into {@code byteArray} at {@code offset},
     * reads it back, and asserts that the round‑trip value matches.
     *
     * @param offset   the start index inside {@code byteArray}
     * @param expected the integer value to write and later verify
     */
    private void verifyWriteRead(int offset, int expected) {
        // GIVEN – the byte array is in a known state (all zeros by default)
        // WHEN – we write the integer
        ByteArrayUtil.writeInt(byteArray, offset, expected);
        // AND – we read it back
        int actual = ByteArrayUtil.readInt(byteArray, offset);
        // THEN – the value must be identical
        assertEquals(expected, actual, () -> String.format("Round‑trip failed at offset %d: wrote %d, read %d", offset, expected, actual));
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Write a positive int in big‑endian order starting at offset 0
        Arguments.of("Write 0x01020304 at offset 0", new byte[] { 0, 0, 0, 0 }, 0, 0x01020304, new byte[] { 1, 2, 3, 4 }), // Write -1 (0xFFFFFFFF) starting at offset 2
        Arguments.of("Write -1 at offset 2", new byte[] { 0, 0, 0, 0, 0, 0 }, 2, -1, new byte[] { 0, 0, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }), // Write an int that fits exactly at the end of the array
        Arguments.of("Write 0x0A0B0C0D at offset 4 (exact fit)", new byte[] { 0, 0, 0, 0, 0, 0, 0, 0 }, 4, 0x0A0B0C0D, new byte[] { 0, 0, 0, 0, 10, 11, 12, 13 }), // Write Integer.MIN_VALUE at the beginning
        Arguments.of("Write Integer.MIN_VALUE at offset 0", new byte[] { 9, 9, 9, 9, 9, 9, 9, 9 }, 0, Integer.MIN_VALUE, new byte[] { (byte) 0x80, 0, 0, 0, 9, 9, 9, 9 }), // Write Integer.MAX_VALUE at the beginning
        Arguments.of("Write Integer.MAX_VALUE at offset 0", new byte[] { 9, 9, 9, 9, 9, 9, 9, 9 }, 0, Integer.MAX_VALUE, new byte[] { 0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 9, 9, 9, 9 }));
    }

    private static Stream<Arguments> boundaryErrorProvider() {
        return Stream.of(// Negative offset
        Arguments.of("Negative offset", new byte[] { 0, 0, 0, 0 }, -1, 0, ArrayIndexOutOfBoundsException.class), // Offset that would overflow the array (1 + 3 > 3)
        Arguments.of("Offset 1 in 4‑byte array (overflow)", new byte[] { 0, 0, 0, 0 }, 1, 0, ArrayIndexOutOfBoundsException.class), // Null array
        Arguments.of("Null byte array", null, 0, 0, NullPointerException.class));
    }

    private static Stream<Arguments> additionalNormalProvider() {
        return Stream.of(// Write 0 at offset 0 in a 5‑byte array
        Arguments.of("Write 0 at offset 0 (5‑byte array)", new byte[] { 0, 0, 0, 0, 0 }, 0, 0, new byte[] { 0, 0, 0, 0, 0 }), // Write 0x80FF00FF starting at offset 1
        Arguments.of("Write 0x80FF00FF at offset 1", new byte[] { 9, 9, 9, 9, 9, 9, 9 }, 1, 0x80FF00FF, new byte[] { 9, (byte) 0x80, (byte) 0xFF, 0, (byte) 0xFF, 9, 9 }), // Write 0x12345678 at offset 3 in a 7‑byte array
        Arguments.of("Write 0x12345678 at offset 3 (7‑byte array)", new byte[] { 0, 0, 0, 0, 0, 0, 0 }, 3, 0x12345678, new byte[] { 0, 0, 0, 0x12, 0x34, 0x56, 0x78 }), // Write -1 at offset 0 in the smallest valid array
        Arguments.of("Write -1 at offset 0 (4‑byte array)", new byte[] { 0, 0, 0, 0 }, 0, -1, new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }), // Write 0x0A0B0C0D at offset 1 in a 5‑byte array (exact end)
        Arguments.of("Write 0x0A0B0C0D at offset 1 (5‑byte array)", new byte[] { 0, 0, 0, 0, 0 }, 1, 0x0A0B0C0D, new byte[] { 0, 10, 11, 12, 13 }));
    }

    private static Stream<Arguments> additionalBoundaryProvider() {
        return Stream.of(// Offset 3 in a 5‑byte array (needs indices 3‑6)
        Arguments.of("Offset 3 in 5‑byte array (out of bounds)", new byte[] { 0, 0, 0, 0, 0 }, 3, 0, ArrayIndexOutOfBoundsException.class), // Offset equal to array length
        Arguments.of("Offset equal to length (4‑byte array)", new byte[] { 0, 0, 0, 0 }, 4, 0, ArrayIndexOutOfBoundsException.class), // Empty array
        Arguments.of("Empty array", new byte[] {}, 0, 0, ArrayIndexOutOfBoundsException.class));
    }

    private static Stream<Arguments> insufficientSizeProvider() {
        return Stream.of(// Length 3, offset 0
        Arguments.of("Array length 3, offset 0", new byte[] { 0, 0, 0 }, 0, 0, ArrayIndexOutOfBoundsException.class), // Length 3, offset 1
        Arguments.of("Array length 3, offset 1", new byte[] { 0, 0, 0 }, 1, 0, ArrayIndexOutOfBoundsException.class), // Length 2, offset 0
        Arguments.of("Array length 2, offset 0", new byte[] { 0, 0 }, 0, 0, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    @DisplayName("Smoke test – verify a few hand‑picked values")
    void smoke() {
        // offset 0 is sufficient for a smoke test; the method itself is
        // exercised with edge‑case integer values.
        verifyWriteRead(0, 0);
        verifyWriteRead(0, 10);
        verifyWriteRead(0, Integer.MAX_VALUE);
        verifyWriteRead(0, Integer.MIN_VALUE);
    }

    @Test
    @DisplayName("Randomised test – write/read 100 000 random ints at random offsets")
    void random() {
        // Run a large number of iterations to increase confidence.
        for (int i = 0; i < 100_000; i++) {
            // ensure space for 4 bytes
            int offset = random.nextInt(BA_SIZE - 4);
            int value = random.nextInt();
            verifyWriteRead(offset, value);
        }
    }

    /* ---------- Normal operation ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalOperationProvider")
    void normalOperation(String description, byte[] source, int offset, int value, byte[] expected) {
        // Clone the source array because writeInt mutates it.
        byte[] actual = Arrays.copyOf(source, source.length);
        ByteArrayUtil.writeInt(actual, offset, value);
        assertArrayEquals(expected, actual, () -> "Array content mismatch for case: " + description);
    }

    /* ---------- Boundary and error conditions ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryErrorProvider")
    void boundaryAndErrorConditions(String description, byte[] source, int offset, int value, Class<? extends Throwable> expectedException) {
        byte[] actual = source == null ? null : Arrays.copyOf(source, source.length);
        assertThrows(expectedException, () -> ByteArrayUtil.writeInt(actual, offset, value), () -> "Expected exception not thrown for case: " + description);
    }

    /* ---------- Additional normal cases ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalNormalProvider")
    void additionalNormalCases(String description, byte[] source, int offset, int value, byte[] expected) {
        byte[] actual = Arrays.copyOf(source, source.length);
        ByteArrayUtil.writeInt(actual, offset, value);
        assertArrayEquals(expected, actual, () -> "Array content mismatch for case: " + description);
    }

    /* ---------- Additional boundary conditions ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalBoundaryProvider")
    void additionalBoundaryConditions(String description, byte[] source, int offset, int value, Class<? extends Throwable> expectedException) {
        byte[] actual = source == null ? null : Arrays.copyOf(source, source.length);
        assertThrows(expectedException, () -> ByteArrayUtil.writeInt(actual, offset, value), () -> "Expected exception not thrown for case: " + description);
    }

    /* ---------- Insufficient array size ---------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("insufficientSizeProvider")
    void insufficientArraySize(String description, byte[] source, int offset, int value, Class<? extends Throwable> expectedException) {
        byte[] actual = source == null ? null : Arrays.copyOf(source, source.length);
        assertThrows(expectedException, () -> ByteArrayUtil.writeInt(actual, offset, value), () -> "Expected exception not thrown for case: " + description);
    }
}
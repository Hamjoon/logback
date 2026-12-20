package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_readInt_Test {

    // enough space for several ints
    private static final int BA_SIZE = 16;

    // reused for each test
    private byte[] byteArray;

    // deterministic seed for reproducibility
    private Random random;

    @BeforeEach
    void setupBeforeEach() {
        byteArray = new byte[BA_SIZE];
        // Seed chosen to match the original test suite – ensures repeatable results.
        random = new Random(18532235L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        byteArray = null;
        random = null;
    }

    /**
     * Helper that writes an int at the given offset, reads it back and asserts equality.
     *
     * @param offset   the start index in {@code byteArray}
     * @param expected the integer value to write and later verify
     */
    private void verifyLoop(int offset, int expected) {
        // writeInt is package‑private static; we are in the same package, so we can call it directly.
        ByteArrayUtil.writeInt(byteArray, offset, expected);
        int actual = ByteArrayUtil.readInt(byteArray, offset);
        assertEquals(expected, actual, () -> String.format("Failed at offset %d: expected 0x%08X but got 0x%08X", offset, expected, actual));
    }

    /**
     * Supplies normal‑value test cases.
     */
    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(// All zero bytes should produce integer 0.
        arguments(toByteArray(0, 0, 0, 0), 0, 0, "All zero bytes should produce integer 0."), // Big‑endian conversion of bytes 0x01 0x02 0x03 0x04 yields 0x01020304 (16909060).
        arguments(toByteArray(1, 2, 3, 4), 0, 16909060, "Big‑endian conversion of bytes 0x01 0x02 0x03 0x04 yields 0x01020304."), // All 0xFF bytes represent the signed integer -1.
        arguments(toByteArray(-1, -1, -1, -1), 0, -1, "All 0xFF bytes represent the signed integer -1."), // Maximum positive int (0x7FFFFFFF) using bytes 0x7F 0xFF 0xFF 0xFF.
        arguments(toByteArray(127, -1, -1, -1), 0, Integer.MAX_VALUE, "Maximum positive int (0x7FFFFFFF) using bytes 0x7F 0xFF 0xFF 0xFF."), // Minimum int (0x80000000) using bytes 0x80 0x00 0x00 0x00.
        arguments(toByteArray(-128, 0, 0, 0), 0, Integer.MIN_VALUE, "Minimum int (0x80000000) using bytes 0x80 0x00 0x00 0x00."), // Reading from a non‑zero offset should correctly pick the four bytes starting at that offset.
        arguments(toByteArray(0, 0, 0, 0, 1, 2, 3, 4), 4, 16909060, "Reading from a non‑zero offset should correctly pick the four bytes starting at that offset."));
    }

    /**
     * Supplies exceptional‑condition test cases.
     */
    private static Stream<Arguments> exceptionalValuesProvider() {
        return Stream.of(// Offset 1 with a 4‑byte array requires index 4, which is out of bounds.
        arguments(toByteArray(0, 1, 2, 3), 1, ArrayIndexOutOfBoundsException.class, "Offset 1 with a 4‑byte array requires index 4, which is out of bounds."), // Empty array should cause an out‑of‑bounds access.
        arguments(toByteArray(), 0, ArrayIndexOutOfBoundsException.class, "Empty array should cause an out‑of‑bounds access."), // Passing a null byte array must result in a NullPointerException.
        arguments(null, 0, NullPointerException.class, "Passing a null byte array must result in a NullPointerException."), // Negative offset should cause an out‑of‑bounds access.
        arguments(toByteArray(0, 0, 0, 0), -1, ArrayIndexOutOfBoundsException.class, "Negative offset should cause an out‑of‑bounds access."), // Offset greater than array length‑4 triggers out‑of‑bounds access.
        arguments(toByteArray(0, 0, 0, 0), 5, ArrayIndexOutOfBoundsException.class, "Offset greater than array length‑4 triggers out‑of‑bounds access."), // Using Integer.MAX_VALUE as offset causes index overflow and results in an out‑of‑bounds exception.
        arguments(toByteArray(0, 0, 0, 0), Integer.MAX_VALUE, ArrayIndexOutOfBoundsException.class, "Using Integer.MAX_VALUE as offset causes index overflow and results in an out‑of‑bounds exception."), // Array shorter than 4 bytes cannot satisfy the 4‑byte read.
        arguments(toByteArray(1, 2), 0, ArrayIndexOutOfBoundsException.class, "Array shorter than 4 bytes cannot satisfy the 4‑byte read."));
    }

    /**
     * Utility method to convert a variable‑length list of {@code int}s (interpreted as signed bytes)
     * into a {@code byte[]} array.
     *
     * @param values signed byte values in the range -128..127
     * @return a new byte array containing the supplied values
     */
    private static byte[] toByteArray(int... values) {
        byte[] ba = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            ba[i] = (byte) values[i];
        }
        return ba;
    }

    /**
     * Smoke test covering typical, zero, max and min integer values at offset 0.
     */
    @Test
    void smoke() {
        verifyLoop(0, 0);
        verifyLoop(0, 10);
        verifyLoop(0, Integer.MAX_VALUE);
        verifyLoop(0, Integer.MIN_VALUE);
    }

    /**
     * Randomised test that writes and reads 100 000 integers at random offsets.
     * The offset is constrained so that a full 4‑byte integer fits inside the array.
     */
    @Test
    void random() {
        for (int i = 0; i < 100_000; i++) {
            int offset = random.nextInt(BA_SIZE - 4);
            int value = random.nextInt();
            verifyLoop(offset, value);
        }
    }

    /**
     * Parameterised test for normal (non‑exceptional) inputs.
     *
     * <p>The data originates from the JSON group “readInt - normal values”.</p>
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("normalValuesProvider")
    void readInt_normalValues(byte[] inputArray, int offset, int expected, String description) {
        // Ensure the test array is exactly the size required for the scenario.
        // If the supplied array is larger than our reusable buffer, allocate a new one.
        byte[] ba = (inputArray.length <= BA_SIZE) ? byteArray : new byte[inputArray.length];
        System.arraycopy(inputArray, 0, ba, 0, inputArray.length);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("%s – offset %d: expected 0x%08X but got 0x%08X", description, offset, expected, actual));
    }

    /**
     * Parameterised test for inputs that must trigger an exception.
     *
     * <p>The data originates from the JSON groups “readInt - exceptional conditions”
     * and “readInt - exceptional conditions additional”.</p>
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionalValuesProvider")
    void readInt_exceptionalConditions(byte[] inputArray, int offset, Class<? extends Throwable> expectedException, String description) {
        // Use the supplied array directly; if null we keep it null.
        byte[] ba = inputArray;
        assertThrows(expectedException, () -> ByteArrayUtil.readInt(ba, offset), () -> String.format("%s – offset %d should throw %s", description, offset, expectedException.getSimpleName()));
    }
}
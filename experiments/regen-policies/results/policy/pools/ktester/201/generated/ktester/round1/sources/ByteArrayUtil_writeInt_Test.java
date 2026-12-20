package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_Test {

    /**
     * Size of the reusable byte array – must be at least 4 bytes.
     */
    private static final int BA_SIZE = 16;

    /**
     * Shared byte array used by all tests.
     */
    private static byte[] byteArray;

    /**
     * Deterministic random source for the random test.
     */
    private static Random random;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise shared resources once for the whole test class.
        byteArray = new byte[BA_SIZE];
        random = new Random(18532235L);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean slate before each test execution.
        Arrays.fill(byteArray, (byte) 0);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references (helps GC in long test suites).
        byteArray = null;
        random = null;
    }

    /**
     * Writes {@code expected} into {@code ba} at {@code offset} using {@link ByteArrayUtil#writeInt},
     * then reads it back with {@link ByteArrayUtil#readInt} and asserts equality.
     *
     * @param ba       the byte array to operate on
     * @param offset   the start index (must allow 4 bytes)
     * @param expected the integer value to write and later verify
     */
    private void verifyLoop(byte[] ba, int offset, int expected) {
        ByteArrayUtil.writeInt(ba, offset, expected);
        int actual = ByteArrayUtil.readInt(ba, offset);
        assertEquals(expected, actual, () -> String.format("Failed at offset %d for value %d (0x%08X)", offset, expected, expected));
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Writes a positive int (0x01020304) at offset 0; verifies big‑endian order.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, 0, 0x01020304, new byte[] { 0x01, 0x02, 0x03, 0x04 }), // Writes an int (0xAABBCCDD) at a non‑zero offset; ensures only the targeted four bytes are modified.
        Arguments.of(new byte[] { 0, 0, 0, 0, 0, 0 }, 2, 0xAABBCCDD, new byte[] { 0, 0, (byte) 0xAA, (byte) 0xBB, (byte) 0xCC, (byte) 0xDD }), // Writes -1 (0xFFFFFFFF) and checks that all bytes become 0xFF.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, 0, -1, new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }), // Writes at the highest valid offset (array length‑4) and confirms the method does not affect preceding bytes.
        Arguments.of(new byte[] { 9, 9, 9, 9, 9, 9, 9, 9 }, 4, 0x12345678, new byte[] { 9, 9, 9, 9, 0x12, 0x34, 0x56, 0x78 }));
    }

    private static Stream<Arguments> additionalNormalCasesProvider() {
        return Stream.of(// Writes integer 0; all four bytes become 0x00, overwriting previous values.
        Arguments.of(new byte[] { 5, 5, 5, 5 }, 0, 0, new byte[] { 0, 0, 0, 0 }), // Writes a positive int (0x0A0B0C0D) at a non‑aligned offset 1; verifies that preceding byte stays unchanged.
        Arguments.of(new byte[] { 0, 0, 0, 0, 0 }, 1, 0x0A0B0C0D, new byte[] { 0, 0x0A, 0x0B, 0x0C, 0x0D }), // Writes Integer.MAX_VALUE (0x7FFFFFFF); checks correct big‑endian representation.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, 0, Integer.MAX_VALUE, new byte[] { 0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF }), // Writes Integer.MIN_VALUE (0x80000000); verifies that the sign bit is stored correctly.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, 0, Integer.MIN_VALUE, new byte[] { (byte) 0x80, 0, 0, 0 }));
    }

    private static Stream<Arguments> exceptionHandlingProvider() {
        return Stream.of(// Passing a null byte array should raise NullPointerException.
        Arguments.of(null, 0, "null byte array", NullPointerException.class), // Empty array cannot hold four bytes; method should throw ArrayIndexOutOfBoundsException.
        Arguments.of(new byte[] {}, 0, "empty array", ArrayIndexOutOfBoundsException.class), // Negative offset leads to illegal array access; expect ArrayIndexOutOfBoundsException.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, -1, "negative offset", ArrayIndexOutOfBoundsException.class), // Offset too large for a 4‑byte array (offset+3 exceeds length); should throw ArrayIndexOutOfBoundsException.
        Arguments.of(new byte[] { 0, 0, 0, 0 }, 2, "offset too large for array length 4", ArrayIndexOutOfBoundsException.class));
    }

    /**
     * Simple deterministic checks for a few representative integer values.
     */
    @Test
    void smoke() {
        verifyLoop(byteArray, 0, 0);
        verifyLoop(byteArray, 0, 10);
        verifyLoop(byteArray, 0, Integer.MAX_VALUE);
        verifyLoop(byteArray, 0, Integer.MIN_VALUE);
    }

    /**
     * Stress test with 100 000 random offsets and integer values.
     */
    @Test
    void random() {
        for (int i = 0; i < 100_000; i++) {
            // keep within bounds
            int offset = random.nextInt(BA_SIZE - 4);
            int value = random.nextInt();
            verifyLoop(byteArray, offset, value);
        }
    }

    @ParameterizedTest(name = "[{index}] offset={1}, value=0x{2}")
    @MethodSource("normalOperationProvider")
    void testNormalOperation(byte[] initialArray, int offset, int value, byte[] expectedArray) {
        // Clone the supplied initial array to avoid mutating the provider data.
        byte[] ba = Arrays.copyOf(initialArray, initialArray.length);
        ByteArrayUtil.writeInt(ba, offset, value);
        assertArrayEquals(expectedArray, ba, () -> String.format("Array mismatch after writeInt at offset %d with value 0x%08X", offset, value));
    }

    @ParameterizedTest(name = "[{index}] offset={1}, value={2}")
    @MethodSource("additionalNormalCasesProvider")
    void testAdditionalNormalCases(byte[] initialArray, int offset, int value, byte[] expectedArray) {
        byte[] ba = Arrays.copyOf(initialArray, initialArray.length);
        ByteArrayUtil.writeInt(ba, offset, value);
        assertArrayEquals(expectedArray, ba, () -> String.format("Array mismatch after writeInt at offset %d with value %d", offset, value));
    }

    @ParameterizedTest(name = "[{index}] description={2}")
    @MethodSource("exceptionHandlingProvider")
    void testExceptionHandling(byte[] array, int offset, String description, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ByteArrayUtil.writeInt(array, offset, 123), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}

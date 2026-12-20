package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_readInt_Test {

    /**
     * Size of the reusable byte array used in the tests.
     */
    private static final int BA_SIZE = 16;

    /**
     * Shared byte array – it is cleared before each test.
     */
    private byte[] byteArray;

    /**
     * Deterministic random source for the “random” test case.
     */
    private Random random;

    @BeforeEach
    void setupBeforeEach() {
        byteArray = new byte[BA_SIZE];
        // same seed as the original test for reproducibility
        random = new Random(18532235);
    }

    /**
     * Provides the combinations that should trigger an exception when invoking {@code readInt}.
     *
     * <ul>
     *   <li>Null byte array → {@link NullPointerException}</li>
     *   <li>Negative offset → {@link ArrayIndexOutOfBoundsException}</li>
     *   <li>Offset that would read beyond the array length → {@link ArrayIndexOutOfBoundsException}</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// null array, any offset (0 chosen arbitrarily)
        Arguments.of(null, 0, NullPointerException.class, "Calling readInt with a null byte array should throw NullPointerException."), // negative offset
        Arguments.of(new byte[] { 1, 2, 3, 4 }, -1, ArrayIndexOutOfBoundsException.class, "Negative offset leads to array index calculation outside bounds."), // offset + 3 exceeds length (length 4, offset 1)
        Arguments.of(new byte[] { 10, 20, 30, 40 }, 1, ArrayIndexOutOfBoundsException.class, "Offset such that offset+3 exceeds array length should throw ArrayIndexOutOfBoundsException."));
    }

    @Test
    void readInt_zeroValue_atZeroOffset() {
        // Arrange: write a known pattern (all zeros) at offset 0
        // No need to call writeInt – the array is already zero‑filled.
        // Act
        int actual = ByteArrayUtil.readInt(byteArray, 0);
        // Assert
        assertEquals(0, actual, "Reading zeros should yield 0");
    }

    @Test
    void readInt_positiveValue_atZeroOffset() {
        // a positive int with a clear byte pattern
        int expected = 0x7F_12_34_56;
        ByteArrayUtil.writeInt(byteArray, 0, expected);
        int actual = ByteArrayUtil.readInt(byteArray, 0);
        assertEquals(expected, actual, "Positive int should be read back unchanged");
    }

    @Test
    void readInt_negativeValue_atZeroOffset() {
        // a negative int (most‑significant bit set)
        int expected = 0x80_AB_CD_EF;
        ByteArrayUtil.writeInt(byteArray, 0, expected);
        int actual = ByteArrayUtil.readInt(byteArray, 0);
        assertEquals(expected, actual, "Negative int should be read back unchanged");
    }

    @Test
    void readInt_atVariousOffsets() {
        // Verify that the method respects the supplied offset.
        int[] values = { 0x01020304, 0xA1B2C3D4, 0xFFFFFFFF, 0x00000000 };
        for (int i = 0; i < values.length; i++) {
            // 0,4,8,12 – all within the 16‑byte array
            int offset = i * 4;
            ByteArrayUtil.writeInt(byteArray, offset, values[i]);
            int read = ByteArrayUtil.readInt(byteArray, offset);
            assertEquals(values[i], read, String.format("Value 0x%08X should be correctly read at offset %d", values[i], offset));
        }
    }

    @Test
    void readInt_randomized() {
        // Perform a large number of random round‑trips (write → read) to gain confidence.
        for (int i = 0; i < 100_000; i++) {
            // ensure space for 4 bytes
            int offset = random.nextInt(BA_SIZE - 4);
            int expected = random.nextInt();
            ByteArrayUtil.writeInt(byteArray, offset, expected);
            int actual = ByteArrayUtil.readInt(byteArray, offset);
            // capture loop variables in final locals for the lambda
            final int iteration = i;
            final int off = offset;
            assertEquals(expected, actual, () -> String.format("Round‑trip failed at iteration %d, offset %d", iteration, off));
        }
    }

    @Test
    void readInt_withoutWriteInt_manualPattern() {
        // Manually fill the array with a known byte pattern and verify readInt interprets it correctly.
        // Pattern: 0xDE, 0xAD, 0xBE, 0xEF  => 0xDEADBEEF
        byteArray[3] = (byte) 0xDE;
        byteArray[4] = (byte) 0xAD;
        byteArray[5] = (byte) 0xBE;
        byteArray[6] = (byte) 0xEF;
        int actual = ByteArrayUtil.readInt(byteArray, 3);
        assertEquals(0xDEADBEEF, actual, "Manual pattern should be interpreted as 0xDEADBEEF");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    void testReadInt_ExceptionScenarios(byte[] inputArray, int offset, Class<? extends Throwable> expectedException, String description) {
        // The test name already includes the description; the body simply asserts the exception.
        assertThrows(expectedException, () -> ByteArrayUtil.readInt(inputArray, offset), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}

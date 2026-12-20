package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_2_Test {

    /**
     * Size of the buffer used for the random test – we need at least 4 bytes.
     */
    private static final int BUFFER_SIZE = 4;

    /**
     * Random generator with a fixed seed for reproducible results.
     */
    private static final Random RANDOM = new Random(18532235L);

    /**
     * The stream that will receive the bytes written by {@code ByteArrayUtil.writeInt}.
     */
    private ByteArrayOutputStream baos;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh stream for each test case.
        baos = new ByteArrayOutputStream(BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the stream reference – helps the GC and makes accidental reuse impossible.
        baos = null;
    }

    /**
     * Helper that writes {@code value} into {@code baos} using the package‑private method
     * {@code ByteArrayUtil.writeInt(ByteArrayOutputStream, int)} and then verifies that the
     * resulting byte array matches the big‑endian representation of {@code value}.
     */
    private void verifyWriteInt(int value) {
        // Act
        ByteArrayUtil.writeInt(baos, value);
        // Expected bytes – big‑endian order (most‑significant first)
        byte[] expected = new byte[] { (byte) (value >>> 24), (byte) (value >>> 16), (byte) (value >>> 8), (byte) value };
        // Assert
        byte[] actual = baos.toByteArray();
        assertArrayEquals(expected, actual, () -> "Byte representation mismatch for value " + value + ". Expected: " + ByteArrayUtil.toHexString(expected) + ", actual: " + ByteArrayUtil.toHexString(actual));
    }

    /**
     * -----------------------------------------------------------------
     *  Varied integer values – covers positive, negative and edge cases.
     * -----------------------------------------------------------------
     */
    private static Stream<Arguments> variedIntegersProvider() {
        return Stream.of(Arguments.of(1, new byte[] { 0, 0, 0, 1 }), Arguments.of(-1, new byte[] { -1, -1, -1, -1 }), Arguments.of(Integer.MAX_VALUE, new byte[] { 127, -1, -1, -1 }), Arguments.of(Integer.MIN_VALUE, new byte[] { -128, 0, 0, 0 }), Arguments.of(0x01020304, new byte[] { 1, 2, 3, 4 }));
    }

    @Test
    void smoke() {
        // A few deterministic values covering edge cases.
        verifyWriteInt(0);
        verifyWriteInt(10);
        verifyWriteInt(Integer.MAX_VALUE);
        verifyWriteInt(Integer.MIN_VALUE);
        // a value with distinct bytes
        verifyWriteInt(0x01020304);
    }

    @Test
    void random() {
        // Perform a large number of random checks – this mirrors the original test style.
        for (int i = 0; i < 100_000; i++) {
            int randomInt = RANDOM.nextInt();
            // Re‑initialise the stream for each iteration to avoid accumulation of bytes.
            baos.reset();
            verifyWriteInt(randomInt);
        }
    }

    @Test
    void multipleWritesAppendCorrectly() {
        // Write two ints sequentially and verify the combined byte array.
        int first = 0x11223344;
        int second = 0xAABBCCDD;
        ByteArrayUtil.writeInt(baos, first);
        ByteArrayUtil.writeInt(baos, second);
        byte[] expected = new byte[] { (byte) (first >>> 24), (byte) (first >>> 16), (byte) (first >>> 8), (byte) first, (byte) (second >>> 24), (byte) (second >>> 16), (byte) (second >>> 8), (byte) second };
        assertArrayEquals(expected, baos.toByteArray(), () -> "Combined byte array after two writes is incorrect. Expected: " + ByteArrayUtil.toHexString(expected) + ", actual: " + ByteArrayUtil.toHexString(baos.toByteArray()));
    }

    /**
     * -----------------------------------------------------------------
     *  Basic functionality – integer 0.
     *  The JSON contains many duplicate expectations; we verify the
     *  essential properties once.
     * -----------------------------------------------------------------
     */
    @Test
    void writeZeroProducesFourZeroBytes() {
        ByteArrayUtil.writeInt(baos, 0);
        byte[] actual = baos.toByteArray();
        // 1) size must be exactly 4
        assertEquals(4, actual.length, "Stream should contain exactly four bytes");
        // 2) every byte must be zero
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, actual, "All four bytes must be zero for integer value 0");
        // 3) string representation using ISO‑8859‑1 must be four NUL characters
        assertEquals("\u0000\u0000\u0000\u0000", baos.toString(java.nio.charset.StandardCharsets.ISO_8859_1), "ISO‑8859‑1 string should consist of four NUL characters");
    }

    @ParameterizedTest(name = "writeInt({0}) should produce {1}")
    @MethodSource("variedIntegersProvider")
    void writeVariedIntegers(int value, byte[] expectedBytes) {
        ByteArrayUtil.writeInt(baos, value);
        assertArrayEquals(expectedBytes, baos.toByteArray(), () -> "Unexpected byte array for value " + value);
    }

    /**
     * -----------------------------------------------------------------
     *  Stream already contains data – verify that new bytes are appended.
     * -----------------------------------------------------------------
     */
    @Test
    void writeIntAppendsToPrepopulatedStream() {
        // Pre‑populate with two arbitrary bytes 0xAA and 0xBB.
        baos = new ByteArrayOutputStream() {

            {
                write(0xAA);
                write(0xBB);
            }
        };
        int value = 0x11223344;
        ByteArrayUtil.writeInt(baos, value);
        byte[] expected = new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) (value >>> 24), (byte) (value >>> 16), (byte) (value >>> 8), (byte) value };
        assertArrayEquals(expected, baos.toByteArray(), "Bytes written after pre‑populated data are incorrect");
    }

    @Test
    void sizeAfterWritingIntToNonEmptyStream() {
        // Stream contains 0x00 and 0xFF before the call.
        baos = new ByteArrayOutputStream() {

            {
                write(0x00);
                write(0xFF);
            }
        };
        ByteArrayUtil.writeInt(baos, 0);
        // 2 existing bytes + 4 newly written bytes = 6
        assertEquals(6, baos.size(), "Stream size should be 6 after writing an int to a 2‑byte stream");
    }

    /**
     * -----------------------------------------------------------------
     *  Null stream handling – the method should throw NPE.
     * -----------------------------------------------------------------
     */
    @Test
    void writeIntWithNullStreamThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.writeInt(null, 12345), "Passing a null ByteArrayOutputStream must result in NullPointerException");
    }
}
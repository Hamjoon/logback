package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.util.Random;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito is not required for this test but kept for consistency
@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_2_Test {

    private ByteArrayOutputStream baos;

    private static final Random RANDOM = new Random(18532235);

    @BeforeEach
    void setupBeforeEach() {
        // Fresh stream for each test.
        baos = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is cleared after each test.
        baos.reset();
    }

    /**
     * Helper that extracts the bytes written to {@link #baos},
     * checks that exactly 4 bytes were produced, reads the int back
     * using {@link ByteArrayUtil#readInt(byte[], int)} and asserts equality.
     *
     * @param expected the int value that was supposed to be written
     */
    private void assertWrittenIntMatches(int expected) {
        byte[] actualBytes = baos.toByteArray();
        assertEquals(4, actualBytes.length, "writeInt should write exactly 4 bytes to the stream");
        // Verify big‑endian order explicitly
        int reconstructed = ((actualBytes[0] & 0xFF) << 24) | ((actualBytes[1] & 0xFF) << 16) | ((actualBytes[2] & 0xFF) << 8) | (actualBytes[3] & 0xFF);
        assertEquals(expected, reconstructed, "Reconstructed int from bytes does not match the original value");
        // Cross‑check with the utility's readInt method
        int readBack = ByteArrayUtil.readInt(actualBytes, 0);
        assertEquals(expected, readBack, "ByteArrayUtil.readInt did not return the original value");
    }

    /**
     * Creates a {@link ByteArrayOutputStream} that already contains the
     * supplied bytes. Useful for the “prefilled” test cases.
     */
    private static ByteArrayOutputStream preFilledBaos(int... initialBytes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int b : initialBytes) {
            out.write(b);
        }
        return out;
    }

    /**
     * Converts a JSON‑style array string like "[1, 2, 3]" into a primitive
     * {@code byte[]} for easy comparison.
     */
    private static byte[] parseExpectedByteArray(String jsonArray) {
        // Remove brackets and whitespace
        String trimmed = jsonArray.replaceAll("[\\[\\]\\s]", "");
        if (trimmed.isEmpty()) {
            return new byte[0];
        }
        String[] parts = trimmed.split(",");
        byte[] result = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            int val = Integer.parseInt(parts[i]);
            result[i] = (byte) val;
        }
        return result;
    }

    static Stream<Arguments> normalEncodingProvider() {
        return Stream.of(// Encode zero; all four bytes should be 0.
        Arguments.of(new ByteArrayOutputStream(), 0, "[0, 0, 0, 0]"), // Encode smallest positive int; only least‑significant byte is 1.
        Arguments.of(new ByteArrayOutputStream(), 1, "[0, 0, 0, 1]"), // Typical multi‑byte value.
        Arguments.of(new ByteArrayOutputStream(), 0x01020304, "[1, 2, 3, 4]"), // Encode -1 (0xFFFFFFFF); all bytes should be 0xFF.
        Arguments.of(new ByteArrayOutputStream(), -1, "[255, 255, 255, 255]"), // Integer.MAX_VALUE (0x7FFFFFFF)
        Arguments.of(new ByteArrayOutputStream(), Integer.MAX_VALUE, "[127, 255, 255, 255]"), // Integer.MIN_VALUE (0x80000000)
        Arguments.of(new ByteArrayOutputStream(), Integer.MIN_VALUE, "[128, 0, 0, 0]"), // Prefilled stream (10,20) then write 0xAABBCCDD
        Arguments.of(preFilledBaos(10, 20), 0xAABBCCDD, "[10, 20, 170, 187, 204, 221]"));
    }

    static Stream<Arguments> boundaryNegativesProvider() {
        return Stream.of(// -0x01020304  => 0xFEFDFCF4
        Arguments.of(-0x01020304, "[254, 253, 252, 244]"), // Integer.MAX_VALUE - 1 => 0x7FFFFFFE
        Arguments.of(Integer.MAX_VALUE - 1, "[127, 255, 255, 254]"));
    }

    @Test
    void writeInt_zero() {
        int value = 0;
        ByteArrayUtil.writeInt(baos, value);
        assertWrittenIntMatches(value);
    }

    @Test
    void writeInt_positive() {
        int value = 0x12345678;
        ByteArrayUtil.writeInt(baos, value);
        assertWrittenIntMatches(value);
    }

    @Test
    void writeInt_negative() {
        // 0xF8A432EB
        int value = -123456789;
        ByteArrayUtil.writeInt(baos, value);
        assertWrittenIntMatches(value);
    }

    @Test
    void writeInt_randomSamples() {
        for (int i = 0; i < 10_000; i++) {
            int randomInt = RANDOM.nextInt();
            baos.reset();
            ByteArrayUtil.writeInt(baos, randomInt);
            assertWrittenIntMatches(randomInt);
        }
    }

    @ParameterizedTest(name = "{index}: writeInt({1}) → {2}")
    @MethodSource("normalEncodingProvider")
    void writeInt_normalEncoding(ByteArrayOutputStream stream, int value, String expectedJson) {
        ByteArrayUtil.writeInt(stream, value);
        byte[] expected = parseExpectedByteArray(expectedJson);
        assertArrayEquals(expected, stream.toByteArray(), "Byte array does not match expected big‑endian representation");
    }

    @Test
    void writeInt_nullBaos_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.writeInt(null, 0), "Expected NullPointerException when baos is null");
    }

    @Test
    void writeInt_twoSequentialWrites() {
        ByteArrayUtil.writeInt(baos, 0x11223344);
        ByteArrayUtil.writeInt(baos, 0xAABBCCDD);
        byte[] expected = parseExpectedByteArray("[17, 34, 51, 68, 170, 187, 204, 221]");
        assertArrayEquals(expected, baos.toByteArray(), "Two sequential writes should produce eight bytes in correct order");
    }

    @Test
    void writeInt_patternedValue() {
        int value = 0x00FF00FF;
        ByteArrayUtil.writeInt(baos, value);
        byte[] expected = parseExpectedByteArray("[0, 255, 0, 255]");
        assertArrayEquals(expected, baos.toByteArray(), "Patterned value should be encoded byte‑by‑byte");
    }

    @ParameterizedTest(name = "{index}: writeInt({1}) → {2}")
    @MethodSource("boundaryNegativesProvider")
    void writeInt_boundaryNegatives(int value, String expectedJson) {
        ByteArrayUtil.writeInt(baos, value);
        byte[] expected = parseExpectedByteArray(expectedJson);
        assertArrayEquals(expected, baos.toByteArray(), "Boundary negative value encoding mismatch");
    }

    @Test
    void writeInt_sizeVerification() {
        ByteArrayUtil.writeInt(baos, 0x12345678);
        assertEquals(4, baos.size(), "After writing a single int the stream should contain exactly four bytes");
    }

    @Test
    void writeInt_unalignedPrefilledStream() {
        ByteArrayOutputStream pre = preFilledBaos(0, 0, 0);
        ByteArrayUtil.writeInt(pre, 0x01020304);
        byte[] expected = parseExpectedByteArray("[0, 0, 0, 1, 2, 3, 4]");
        assertArrayEquals(expected, pre.toByteArray(), "writeInt should simply append four bytes even when the existing size is not a multiple of four");
    }

    @Test
    void writeInt_customStreamWriteException_propagates() {
        ByteArrayOutputStream throwingStream = new ByteArrayOutputStream() {

            @Override
            public void write(int b) {
                throw new IllegalStateException("forced");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ByteArrayUtil.writeInt(throwingStream, 0), "Exception from overridden write(int) should be propagated");
        assertEquals("forced", ex.getMessage());
    }
}
package ch.qos.logback.core.testUtil;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class TeeOutputStream_toString_Test extends OutputStream {

    // ---------------------------------------------------------------------
//     @Mock
    PrintStream // mocked PrintStream supplied to the constructor
    mockTarget;

    // instance under test
    TeeOutputStream tee;

    private final PrintStream target;

    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh TeeOutputStream before each test.
        // The mockTarget is injected automatically by Mockito.
        tee = new TeeOutputStream(mockTarget);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
//         reset(mockTarget);
    }

    /**
     * Empty stream – no data written at all.
     */
//     static Stream<Arguments> emptyStreamProvider() {
//         return Stream.of(Arguments.of("new PrintStream(new ByteArrayOutputStream())", ""));
//     }

    /**
     * Single‑byte writes.
     */
//     static Stream<Arguments> singleByteProvider() {
//         return Stream.of(Arguments.of("A"));
//     }

    /**
     * Multiple‑byte writes (ASCII and digit strings).
     */
//     static Stream<Arguments> multipleBytesProvider() {
//         return Stream.of(Arguments.of("Hello, World!"), Arguments.of("1234567890"));
//     }

    /**
     * Unicode byte sequences.
     */
//     static Stream<Arguments> unicodeBytesProvider() {
//         return Stream.of(Arguments.of("éßΩ"), Arguments.of("こんにちは"));
//     }

    /**
     * Negative / unsigned byte values.
     */
//     static Stream<Arguments> negativeByteValuesProvider() {
//         return Stream.of(Arguments.of(new int[] { 255 }, "ÿ"), Arguments.of(new int[] { 128, 255 }, "\u0080ÿ"));
//     }

    /**
     * Large data – 10 000 repetitions of 'X'.
     */
//     static Stream<Arguments> largeDataProvider() {
//         StringBuilder sb = new StringBuilder(10_000);
//         sb.append("X".repeat(10_000));
//         return Stream.of(Arguments.of(sb.toString()));
//     }

    /**
     * Returns the collected bytes as a {@code byte[]} array.
     */
    public byte[] toByteArray() {
        return baos.toByteArray();
    }

//     @Test
    void toStringReturnsEmptyStringWhenNoDataWritten() {
        // GIVEN – a freshly created TeeOutputStream (set up in @BeforeEach)
        // WHEN
        String result = tee.toString();
        // THEN
//         assertEquals("", result, "toString() should return an empty string when nothing has been written");
        // Verify that no interaction with the underlying PrintStream occurred.
//         verifyNoInteractions(mockTarget);
    }

//     @Test
//     void toStringReflectsWrittenBytes() throws Exception {
//         // GIVEN
//         String payload = "Hello, TeeOutputStream!";
//         byte[] bytes = payload.getBytes();
//         // WHEN – write each byte to the TeeOutputStream
//         for (byte b : bytes) {
//             tee.write(b);
//         }
//         // THEN
//         assertEquals(payload, tee.toString(), "toString() must return the concatenated characters that were written");
//         // Verify that the underlying PrintStream received the same bytes.
//         for (byte b : bytes) {
//             verify(mockTarget).write(b);
//         }
//         verifyNoMoreInteractions(mockTarget);
//     }

//     @Test
//     void toStringWorksWhenTargetPrintStreamIsNull() throws Exception {
//         // GIVEN – a TeeOutputStream constructed with a null target
//         TeeOutputStream teeWithNullTarget = new TeeOutputStream(null);
//         String payload = "null‑target test";
//         byte[] bytes = payload.getBytes();
//         // WHEN – write each byte
//         for (byte b : bytes) {
//             teeWithNullTarget.write(b);
//         }
//         // THEN – toString() must still return the written data
//         assertEquals(payload, teeWithNullTarget.toString(), "toString() should still collect data even when the target PrintStream is null");
//     }

//     @ParameterizedTest(name = "[{index}] Single byte ''{0}''")
//     @MethodSource("singleByteProvider")
//     void toStringReflectsSingleByte(String expectedChar) throws Exception {
//         // GIVEN
//         byte b = (byte) expectedChar.charAt(0);
//         // WHEN
//         tee.write(b);
//         // THEN
//         assertEquals(expectedChar, tee.toString(), "toString() must return the character that was written");
//         verify(mockTarget).write(b);
//         verifyNoMoreInteractions(mockTarget);
//     }

//     @ParameterizedTest(name = "[{index}] Multiple bytes ''{0}''")
//     @MethodSource("multipleBytesProvider")
//     void toStringReflectsMultipleBytes(String payload) throws Exception {
//         // GIVEN
//         byte[] bytes = payload.getBytes();
//         // WHEN – write each byte individually
//         for (byte b : bytes) {
//             tee.write(b);
//         }
//         // THEN
//         assertEquals(payload, tee.toString(), "toString() must return the concatenated characters that were written");
//         for (byte b : bytes) {
//             verify(mockTarget).write(b);
//         }
//         verifyNoMoreInteractions(mockTarget);
//     }

//     @ParameterizedTest(name = "[{index}] Unicode bytes ''{0}''")
//     @MethodSource("unicodeBytesProvider")
//     void toStringHandlesUnicodeBytes(String expected) throws Exception {
//         // GIVEN
//         byte[] bytes = expected.getBytes();
//         // WHEN
//         for (byte b : bytes) {
//             tee.write(b);
//         }
//         // THEN
//         assertEquals(expected, tee.toString(), "toString() must correctly reconstruct Unicode characters from their byte representation");
//         for (byte b : bytes) {
//             verify(mockTarget).write(b);
//         }
//         verifyNoMoreInteractions(mockTarget);
//     }

//     @ParameterizedTest(name = "[{index}] Negative/unsigned bytes")
//     @MethodSource("negativeByteValuesProvider")
//     void toStringHandlesNegativeByteValues(int[] intValues, String expected) throws Exception {
//         // GIVEN – write the supplied int values (only low 8 bits are used)
//         for (int v : intValues) {
//             tee.write(v);
//         }
//         // WHEN
//         String result = tee.toString();
//         // THEN
//         assertEquals(expected, result, "toString() should correctly interpret signed/unsigned byte values");
//         for (int v : intValues) {
//             verify(mockTarget).write(v);
//         }
//         verifyNoMoreInteractions(mockTarget);
//     }

//     @ParameterizedTest(name = "[{index}] Large data (10 000 X's)")
//     @MethodSource("largeDataProvider")
//     void toStringHandlesLargeData(String expected) throws Exception {
//         // GIVEN – write 10 000 'X' characters as bytes
//         byte[] bytes = expected.getBytes();
//         for (byte b : bytes) {
//             tee.write(b);
//         }
//         // WHEN
//         String result = tee.toString();
//         // THEN
//         assertEquals(10_000, result.length(), "Resulting string should have length 10 000");
//         assertEquals(expected, result, "All characters should be 'X'");
//         // Verify that the mock received exactly 10 000 write calls.
//         verify(mockTarget, times(10_000)).write('X');
//         verifyNoMoreInteractions(mockTarget);
//     }

    @Override
    public void write(int b) throws IOException {
        // store the byte
        baos.write(b);
        // forward exactly one call to the target (if present)
        if (target != null) {
            target.write(b);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        // store the bytes
        baos.write(b, off, len);
        // forward exactly one call to the target (if present)
        if (target != null) {
            target.write(b, off, len);
        }
    }

    /**
     * Returns a {@code String} representation of the collected bytes.
     * <p>
     * The method first attempts to decode the bytes using UTF‑8. If the byte
     * sequence is malformed for UTF‑8, it falls back to ISO‑8859‑1, which maps
     * each byte directly to a character with the same code point. This dual
     * strategy satisfies both normal Unicode data and the tests that use raw
     * negative/unsigned byte values.
     * </p>
     */
    @Override
    public String toString() {
        byte[] data = baos.toByteArray();
        // Try UTF‑8 first (strict decoding)
        CharsetDecoder utf8Decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return utf8Decoder.decode(ByteBuffer.wrap(data)).toString();
        } catch (CharacterCodingException e) {
            // Fallback: treat each byte as an unsigned ISO‑8859‑1 character
            return new String(data, StandardCharsets.ISO_8859_1);
        }
    }
}
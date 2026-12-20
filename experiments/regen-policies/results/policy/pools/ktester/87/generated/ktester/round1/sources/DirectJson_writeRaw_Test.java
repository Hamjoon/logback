package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.nio.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach()throws Exception {
        directJson = new DirectJson();
        // default buffer large enough for all normal‑case tests
        ByteBuffer buf = ByteBuffer.allocate(1024);
        setBuffer(buf);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        directJson = null;
    }

    /**
     * Helper that builds the expected byte array for the given raw string
     * using the same escaping rules that {@code DirectJson.writeRaw} implements.
     */
    private static byte[] expectedBytesForWriteRaw(String str) {
        List<Byte> list = new ArrayList<>();
        for (int i = 0; i < str.length(); i++) {
            int chr = str.codePointAt(i);
            switch(chr) {
                case '\\':
                    list.add((byte) '\\');
                    list.add((byte) '\\');
                    break;
                case '\n':
                    list.add((byte) '\\');
                    list.add((byte) 'n');
                    break;
                case '\r':
                    list.add((byte) '\\');
                    list.add((byte) 'r');
                    break;
                case '\t':
                    list.add((byte) '\\');
                    list.add((byte) 't');
                    break;
                default:
                    if ((chr >= 0x80) && (chr <= 0x10FFFF)) {
                        // UTF‑8 representation of the character
                        byte[] utf8 = String.valueOf(str.charAt(i)).getBytes(StandardCharsets.UTF_8);
                        for (byte b : utf8) {
                            list.add(b);
                        }
                    } else if (chr > 0x1F) {
                        list.add((byte) chr);
                    }
            }
        }
        // Convert List<Byte> to byte[]
        byte[] result = new byte[list.size()];
        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i);
        }
        return result;
    }

    /**
     * Reflectively sets the private {@code buffer} field.
     */
    private void setBuffer(ByteBuffer buf) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, buf);
    }

    /* -------------------------------------------------------------
     *  Normal (non‑exceptional) behaviour – parameterised tests
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Escape Character - Backslash
        Arguments.of("\\", new byte[] { 92, 92 }, "A single backslash should be escaped to two backslash bytes."), // Escape Character - Newline
        Arguments.of("\n", new byte[] { 92, 110 }, "A newline should become \"\\\\n\"."), // Escape Character - Carriage Return
        Arguments.of("\r", new byte[] { 92, 114 }, "A carriage‑return should become \"\\\\r\"."), // Escape Character - Tab
        Arguments.of("\t", new byte[] { 92, 116 }, "A tab should become \"\\\\t\"."), // Unicode Character (>= 0x80)
        Arguments.of("é", new byte[] { (byte) 0xC3, (byte) 0xA9 }, "Non‑ASCII character should be written as UTF‑8."), // Printable ASCII Character (> 0x1F)
        Arguments.of("A", new byte[] { 65 }, "Printable ASCII character."), // Control Character (<= 0x1F) Not Handled (Backspace)
        Arguments.of("\b", new byte[] {}, "Backspace (U+0008) must be ignored."), // Mixed String Covering All Branches
        Arguments.of("a\\\n\r\téA\u001F", expectedBytesForWriteRaw("a\\\n\r\téA\u001F"), "String containing every branch of the implementation."), // Empty String
        Arguments.of("", new byte[] {}, "Empty string produces no output."), // Multiple Backslashes
        Arguments.of("\\\\", new byte[] { 92, 92, 92, 92 }, "Two backslashes each escaped."), // Boundary Character 0x80
        Arguments.of("\u0080", new byte[] { (byte) 0xC2, (byte) 0x80 }, "U+0080 should be encoded as C2 80."), // Boundary Control Character 0x1F
        Arguments.of("\u001F", new byte[] {}, "U+001F is ignored."), // Space Character (0x20)
        Arguments.of(" ", new byte[] { 32 }, "Space character is written as 0x20."), // Supplementary Unicode Character (Surrogate Pair) – U+1D11E
        Arguments.of("𝄞", // High surrogate: 0xD834 -> UTF‑8: ED A0 B4
        // Low  surrogate: 0xDD1E -> UTF‑8: ED B4 9E
        new byte[] { (byte) 0xED, (byte) 0xA0, (byte) 0xB4, (byte) 0xED, (byte) 0xB4, (byte) 0x9E }, "Surrogate pair is written as six bytes (UTF‑8 of each surrogate)."));
    }

    @Test
    void writeRaw_EscapesAndPlainAscii_ShouldEncodeCorrectly() {
        // given
        String input = "Hello\\World\n";
        // when
        directJson.writeRaw(input);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = expectedBytesForWriteRaw(input);
        assertArrayEquals(expected, actual, "The raw bytes produced for escaped characters do not match the expectation.");
    }

    @Test
    void writeRaw_UnicodeCharacter_ShouldEncodeUtf8Bytes() {
        // given
        // contains 'é' (U+00E9)
        String input = "café";
        // when
        directJson.writeRaw(input);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = expectedBytesForWriteRaw(input);
        assertArrayEquals(expected, actual, "Unicode characters should be written using their UTF‑8 byte representation.");
    }

    @Test
    void writeRaw_ControlCharacters_ShouldBeIgnoredExceptHandledEscapes() {
        // given
        // \u0001 is a control character that should be omitted;
        // \t (tab) is handled specially and must be escaped.
        String input = "\u0001\tEnd";
        // when
        directJson.writeRaw(input);
        byte[] actual = directJson.flush();
        // then
        byte[] expected = expectedBytesForWriteRaw(input);
        assertArrayEquals(expected, actual, "Control characters (<= 0x1F) other than the explicitly escaped ones must not appear in the output.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void writeRaw_NormalCases(String input, byte[] expected, String description) throws Exception {
        // when
        directJson.writeRaw(input);
        byte[] actual = directJson.flush();
        // then
        assertArrayEquals(expected, actual, () -> "Failed for input: [" + input + "] – " + description);
    }

    @Test
    void writeRaw_NullInput_ShouldThrowNPE() {
        // Cast null to String to disambiguate the overloaded methods.
        assertThrows(NullPointerException.class, () -> directJson.writeRaw((String) null), "Passing null as the string argument must throw NullPointerException.");
    }

    @Test
    void writeRaw_NullBuffer_ShouldThrowNPE() throws Exception {
        // make the internal buffer null
        setBuffer(null);
        assertThrows(NullPointerException.class, () -> directJson.writeRaw("A"), "If the internal ByteBuffer is null, writeRaw should throw NullPointerException.");
    }

    @Test
    void writeRaw_BufferOverflow_SingleByteCharacter() throws Exception {
        // capacity 1, but we will try to write two ASCII characters -> overflow on second put
        ByteBuffer buf = ByteBuffer.allocate(1);
        setBuffer(buf);
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw("AB"), "Writing more bytes than the buffer capacity must raise BufferOverflowException.");
    }

    @Test
    void writeRaw_BufferOverflow_MultiByteUnicode() throws Exception {
        // capacity 1, trying to write 'é' (2 UTF‑8 bytes) should overflow on first put
        ByteBuffer buf = ByteBuffer.allocate(1);
        setBuffer(buf);
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw("é"), "Writing a multi‑byte UTF‑8 character into an insufficient buffer must raise BufferOverflowException.");
    }

    @Test
    void writeRaw_ReadOnlyBuffer_ShouldThrowReadOnlyBufferException() throws Exception {
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        setBuffer(readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw("A"), "Attempting to write to a read‑only ByteBuffer must raise ReadOnlyBufferException.");
    }
}
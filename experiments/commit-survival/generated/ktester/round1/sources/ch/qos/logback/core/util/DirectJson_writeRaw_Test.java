package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.nio.ByteBuffer;
import java.nio.BufferOverflowException;
import java.nio.ReadOnlyBufferException;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_Test {

    private DirectJson directJson;

    @Mock
    private ByteBuffer mockBuffer;

    private ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // allocate a generous buffer for most tests
        buffer = ByteBuffer.allocate(1024);
        directJson = new DirectJson();
        injectBuffer(directJson, buffer);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the buffer for the next test
        buffer.clear();
    }

    /**
     * Helper that injects the mocked {@link ByteBuffer} into the {@link DirectJson}
     * instance via reflection. The {@code buffer} field is private and has no
     * setter, so reflection is the only safe way to replace it for testing.
     */
    private static void injectBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(target, buffer);
    }

    // ---------- Control characters that should be ignored ----------
    private static Stream<Arguments> controlCharsProvider() {
        return Stream.of(Arguments.of("\u0001"), Arguments.of("\u001F"));
    }

    // ---------- Unicode characters (>= 0x80) ----------
    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("\u0080"), Arguments.of("é"), Arguments.of("𝄞"), Arguments.of("😀"));
    }

    // ---------- Mixed content ----------
    private static Stream<Arguments> mixedContentProvider() {
        return Stream.of(Arguments.of("Line1\\nLine2\\tEnd"), Arguments.of("Hello\nWorld\r!\t\\"));
    }

    private static byte[] readWrittenBytes(ByteBuffer buf) {
        buf.flip();
        byte[] result = new byte[buf.remaining()];
        buf.get(result);
        buf.clear();
        return result;
    }

    @Test
    void writeRaw_escapesBackslash() {
        directJson.writeRaw("\\");
        assertArrayEquals(new byte[] { '\\', '\\' }, readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_escapesNewline() {
        directJson.writeRaw("\n");
        assertArrayEquals(new byte[] { '\\', 'n' }, readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_escapesCarriageReturn() {
        directJson.writeRaw("\r");
        assertArrayEquals(new byte[] { '\\', 'r' }, readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_escapesTab() {
        directJson.writeRaw("\t");
        assertArrayEquals(new byte[] { '\\', 't' }, readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_writesAsciiAboveControl() {
        // 'A' = 0x41 > 0x1F
        directJson.writeRaw("A");
        assertArrayEquals(new byte[] { 'A' }, readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_writesUnicodeAbove0x80() {
        // © (U+00A9) is 0xA9 which is >= 0x80
        String unicodeChar = "\u00A9";
        directJson.writeRaw(unicodeChar);
        assertArrayEquals(unicodeChar.getBytes(StandardCharsets.UTF_8), readWrittenBytes(buffer));
    }

    @Test
    void writeRaw_mixedString() {
        // Mix of normal, escaped, and unicode characters
        String mixed = "A\\\n\r\t\u00A9";
        directJson.writeRaw(mixed);
        byte[] expected = new byte[] { 'A', '\\', '\\', '\\', 'n', '\\', 'r', '\\', 't', // © in UTF‑8
        (byte) 0xC2, (byte) 0xA9 };
        assertArrayEquals(expected, readWrittenBytes(buffer));
    }

    @ParameterizedTest(name = "Control char ''{0}'' should produce no output")
    @MethodSource("controlCharsProvider")
    void writeRaw_controlCharactersIgnored(String input, byte[] expected) {
        directJson.writeRaw(input);
        assertEquals(0, buffer.position(), "Buffer should remain untouched for control chars");
    }

    @ParameterizedTest(name = "Unicode ''{0}'' should be written as UTF‑8 bytes")
    @MethodSource("unicodeProvider")
    void writeRaw_unicodeCharacters(String input, byte[] expectedBytes) {
        directJson.writeRaw(input);
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), readWrittenBytes(buffer));
    }

    @ParameterizedTest(name = "Mixed content ''{0}''")
    @MethodSource("mixedContentProvider")
    void writeRaw_mixedContent(String input, byte[] expectedSequence) {
        directJson.writeRaw(input);
        // Build expected byte array manually
        ByteBuffer expected = ByteBuffer.allocate(1024);
        for (char c : input.toCharArray()) {
            switch(c) {
                case '\\':
                    expected.put((byte) '\\').put((byte) '\\');
                    break;
                case '\n':
                    expected.put((byte) '\\').put((byte) 'n');
                    break;
                case '\r':
                    expected.put((byte) '\\').put((byte) 'r');
                    break;
                case '\t':
                    expected.put((byte) '\\').put((byte) 't');
                    break;
                default:
                    if (c < 0x20) {
                        // control chars are ignored
                    } else if (c < 0x80) {
                        expected.put((byte) c);
                    } else {
                        expected.put(StandardCharsets.UTF_8.encode(Character.toString(c)));
                    }
                    break;
            }
        }
        expected.flip();
        byte[] expectedBytes = new byte[expected.remaining()];
        expected.get(expectedBytes);
        assertArrayEquals(expectedBytes, readWrittenBytes(buffer));
    }

    // ---------- Null input ----------
    @Test
    void writeRaw_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> directJson.writeRaw((String) null));
    }

    // ---------- Uninitialized buffer ----------
    @Test
    void writeRaw_uninitializedBuffer_throwsNPE() throws Exception {
        // buffer stays null
        DirectJson dj = new DirectJson();
        assertThrows(NullPointerException.class, () -> dj.writeRaw("any"));
    }

    // ---------- Insufficient buffer capacity ----------
    @Test
    void writeRaw_insufficientCapacity_twoAsciiChars() throws Exception {
        DirectJson dj = new DirectJson();
        ByteBuffer tiny = ByteBuffer.allocate(1);
        injectBuffer(dj, tiny);
        assertThrows(BufferOverflowException.class, () -> dj.writeRaw("AB"));
    }

    @Test
    void writeRaw_insufficientCapacity_unicodeChar() throws Exception {
        DirectJson dj = new DirectJson();
        // capacity 2, but 'é' needs 2 bytes – the first byte will be written, the second will overflow.
        ByteBuffer tiny = ByteBuffer.allocate(2);
        injectBuffer(dj, tiny);
        assertThrows(BufferOverflowException.class, () -> dj.writeRaw("é"));
    }

    // ---------- Read‑only buffer ----------
    @Test
    void writeRaw_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
        DirectJson dj = new DirectJson();
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        injectBuffer(dj, readOnly);
        assertThrows(ReadOnlyBufferException.class, () -> dj.writeRaw("X"));
    }
}

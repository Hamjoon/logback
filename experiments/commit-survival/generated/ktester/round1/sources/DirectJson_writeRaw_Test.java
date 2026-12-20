package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_Test {

    private DirectJson directJson;

    @Mock
    private ByteBuffer mockBuffer;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real DirectJson instance and replace its internal buffer with a mock.
        directJson = new DirectJson();
        // Configure the mock to behave like a real ByteBuffer for chaining calls.
        when(mockBuffer.put(any(byte[].class))).thenReturn(mockBuffer);
        when(mockBuffer.put(anyByte())).thenReturn(mockBuffer);
        injectBuffer(directJson, mockBuffer);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated.
        reset(mockBuffer);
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
        return Stream.of(Arguments.of("\u0001", new byte[0]), Arguments.of("\u001F", new byte[0]));
    }

    // ---------- Unicode characters (>= 0x80) ----------
    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("\u0080", new byte[] { (byte) 0xC2, (byte) 0x80 }), Arguments.of("é", "é".getBytes(StandardCharsets.UTF_8)), Arguments.of("𝄞", "𝄞".getBytes(StandardCharsets.UTF_8)), Arguments.of("😀", "😀".getBytes(StandardCharsets.UTF_8)));
    }

    // ---------- Mixed content ----------
    private static Stream<Arguments> mixedContentProvider() {
        return Stream.of(Arguments.of("Line1\\nLine2\\tEnd", new byte[] { 76, 105, 110, 101, 49, '\\', '\\', 'n', 76, 105, 110, 101, 50, '\\', '\\', 't', 't', 69, 110, 100 }), Arguments.of("Hello\nWorld\r!\t\\", new byte[] { 72, 101, 108, 108, 111, '\\', 'n', 87, 111, 114, 108, 100, '\\', 'r', 33, '\\', 't', '\\', '\\' }));
    }

    @Test
    void writeRaw_escapesBackslash() {
        directJson.writeRaw("\\");
        byte[] expected = new byte[] { '\\', '\\' };
        verify(mockBuffer, times(1)).put(eq(expected));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_escapesNewline() {
        directJson.writeRaw("\n");
        byte[] expected = new byte[] { '\\', 'n' };
        verify(mockBuffer, times(1)).put(eq(expected));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_escapesCarriageReturn() {
        directJson.writeRaw("\r");
        byte[] expected = new byte[] { '\\', 'r' };
        verify(mockBuffer, times(1)).put(eq(expected));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_escapesTab() {
        directJson.writeRaw("\t");
        byte[] expected = new byte[] { '\\', 't' };
        verify(mockBuffer, times(1)).put(eq(expected));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_writesAsciiAboveControl() {
        // 'A' = 0x41 > 0x1f
        directJson.writeRaw("A");
        verify(mockBuffer, times(1)).put(eq((byte) 'A'));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_writesUnicodeAbove0x80() {
        // © (U+00A9) is 0xA9 which is >= 0x80
        String unicodeChar = "\u00A9";
        directJson.writeRaw(unicodeChar);
        // uses platform default charset (UTF‑8 in CI)
        byte[] expected = unicodeChar.getBytes();
        verify(mockBuffer, times(1)).put(eq(expected));
        verifyNoMoreInteractions(mockBuffer);
    }

    @Test
    void writeRaw_mixedString() {
        // Mix of normal, escaped, and unicode characters
        String mixed = "A\\\n\r\t\u00A9";
        directJson.writeRaw(mixed);
        // Expected sequence of calls:
        // 'A' -> put(byte)
        // '\\' -> put(byte[]{'\\','\\'})
        // '\n' -> put(byte[]{'\\','n'})
        // '\r' -> put(byte[]{'\\','r'})
        // '\t' -> put(byte[]{'\\','t'})
        // '\u00A9' -> put(byte[])
        InOrder inOrder = inOrder(mockBuffer);
        inOrder.verify(mockBuffer).put(eq((byte) 'A'));
        inOrder.verify(mockBuffer).put(eq(new byte[] { '\\', '\\' }));
        inOrder.verify(mockBuffer).put(eq(new byte[] { '\\', 'n' }));
        inOrder.verify(mockBuffer).put(eq(new byte[] { '\\', 'r' }));
        inOrder.verify(mockBuffer).put(eq(new byte[] { '\\', 't' }));
        inOrder.verify(mockBuffer).put(eq("\u00A9".getBytes(StandardCharsets.UTF_8)));
        verifyNoMoreInteractions(mockBuffer);
    }

    @ParameterizedTest(name = "Control char ''{0}'' should produce no output")
    @MethodSource("controlCharsProvider")
    void writeRaw_controlCharactersIgnored(String input, byte[] expected) {
        directJson.writeRaw(input);
        // No interaction with the buffer because the method skips these chars.
        verifyNoInteractions(mockBuffer);
    }

    @ParameterizedTest(name = "Unicode ''{0}'' should be written as UTF‑8 bytes")
    @MethodSource("unicodeProvider")
    void writeRaw_unicodeCharacters(String input, byte[] expectedBytes) {
        directJson.writeRaw(input);
        verify(mockBuffer, times(1)).put(eq(expectedBytes));
        verifyNoMoreInteractions(mockBuffer);
    }

    @ParameterizedTest(name = "Mixed content ''{0}''")
    @MethodSource("mixedContentProvider")
    void writeRaw_mixedContent(String input, byte[] expectedSequence) {
        directJson.writeRaw(input);
        // Verify the exact order of put calls.
        InOrder inOrder = inOrder(mockBuffer);
        int idx = 0;
        while (idx < expectedSequence.length) {
            // If the next two bytes form an escape sequence, they will be passed as a byte[]
            if (idx + 1 < expectedSequence.length && expectedSequence[idx] == '\\' && (expectedSequence[idx + 1] == 'n' || expectedSequence[idx + 1] == 'r' || expectedSequence[idx + 1] == 't' || expectedSequence[idx + 1] == '\\')) {
                byte[] esc = new byte[] { expectedSequence[idx], expectedSequence[idx + 1] };
                inOrder.verify(mockBuffer).put(eq(esc));
                idx += 2;
            } else {
                inOrder.verify(mockBuffer).put(eq(expectedSequence[idx]));
                idx += 1;
            }
        }
        verifyNoMoreInteractions(mockBuffer);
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
        // capacity 1
        ByteBuffer tiny = ByteBuffer.allocate(1);
        injectBuffer(dj, tiny);
        assertThrows(BufferOverflowException.class, () -> dj.writeRaw("AB"));
    }

    @Test
    void writeRaw_insufficientCapacity_unicodeChar() throws Exception {
        DirectJson dj = new DirectJson();
        // capacity 2, but 'é' needs 2 bytes
        ByteBuffer tiny = ByteBuffer.allocate(2);
        injectBuffer(dj, tiny);
        // The first byte will be written, the second will overflow.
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

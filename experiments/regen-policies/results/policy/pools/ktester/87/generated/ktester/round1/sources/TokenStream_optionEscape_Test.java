package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TokenStream_optionEscape_Test {

    private TokenStream tokenStream;

    @Mock
    private IEscapeUtil // mock for the optionEscapeUtil field
    mockEscapeUtil;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String pattern;

        final int startPointer;

        final String escapeChars;

        final StringBuffer buf;

        final String expectedEscapeChars;

        final String expectedBufContent;

        final char nextChar;

        final int expectedPointer;

        ArgumentsHolder(String pattern, int startPointer, String escapeChars, StringBuffer buf, String expectedEscapeChars, String expectedBufContent, char nextChar, int expectedPointer) {
            this.pattern = pattern;
            this.startPointer = startPointer;
            this.escapeChars = escapeChars;
            this.buf = buf;
            this.expectedEscapeChars = expectedEscapeChars;
            this.expectedBufContent = expectedBufContent;
            this.nextChar = nextChar;
            this.expectedPointer = expectedPointer;
        }
    }

    /**
     * Creates a TokenStream with a single‑character pattern and injects the
     * {@code mockEscapeUtil} into the {@code optionEscapeUtil} field via reflection.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // use the constructor that also receives an escape util – the value passed
        // here is irrelevant for the optionEscape tests.
        tokenStream = new TokenStream("x", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        // replace the package‑private final field {@code optionEscapeUtil}
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
    }

    private static void setPointer(TokenStream ts, int value) throws Exception {
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(ts, value);
    }

    private static int getPointer(TokenStream ts) throws Exception {
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        return pointerField.getInt(ts);
    }

    /**
     * Data for the group: "Pointer within pattern bounds – escape should be invoked".
     */
    static Stream<ArgumentsHolder> withinBoundsProvider() {
        return Stream.of(// case 1: pattern "xy", pointer 1, next char 'y'
        new ArgumentsHolder("xy", 1, "abc", new StringBuffer("initial"), "abc", "initial", 'y', 2), // case 2: pattern "A", pointer 0, empty escapeChars
        new ArgumentsHolder("A", 0, "", new StringBuffer(), "", "", 'A', 1), // case 3: pattern "*", pointer 0, null escapeChars
        new ArgumentsHolder("*", 0, null, new StringBuffer("buf"), null, "buf", '*', 1));
    }

    /**
     * Data for the group: "Pointer at or beyond pattern length – no escape should be invoked".
     */
    static Stream<ArgumentsHolder> noEscapeProvider() {
        return Stream.of(// pattern "test", pointer = 4 (equal to length)
        new ArgumentsHolder("test", 4, "xyz", new StringBuffer("unchanged"), "xyz", "unchanged", '\0', 4), // empty pattern, pointer = 0
        new ArgumentsHolder("", 0, "any", new StringBuffer(""), "any", "", '\0', 0));
    }

    /**
     * Data for the group: "Pointer just before end of pattern – escape should be invoked for the last character".
     */
    static Stream<ArgumentsHolder> lastCharProvider() {
        return Stream.of(new ArgumentsHolder("abcdez", 5, "lastCharEscape", new StringBuffer("bufBefore"), "lastCharEscape", "bufBefore", 'z', 6));
    }

    /**
     * Data for Unicode handling group.
     */
    static Stream<ArgumentsHolder> unicodeProvider() {
        return Stream.of(// é (U+00E9)
        new ArgumentsHolder("\u00E9", 0, "unicodeEscape", new StringBuffer(), "unicodeEscape", "", '\u00E9', 1), // 😀 (U+1F600) – Java stores as surrogate pair, charAt(0) yields high surrogate
        new ArgumentsHolder("\uD83D\uDE00", 0, "emojiEscape", new StringBuffer(), "emojiEscape", "", '\uD83D', // high surrogate char
        1));
    }

    @Test
    void optionEscapeWhenPointerAtEndDoesNothing() throws Exception {
        // move the pointer to the end of the pattern (pattern length == 1)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        // patternLength is 1
        pointerField.setInt(tokenStream, 1);
        StringBuffer buf = new StringBuffer("unchanged");
        tokenStream.optionEscape("\\", buf);
        // the buffer must stay unchanged because no character was processed
        assertEquals("unchanged", buf.toString());
        // verify that the mock escape util was never invoked
        verifyNoInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeConsumesCharacterAndDelegatesToEscapeUtil() throws Exception {
        // pointer starts at 0 (default). The pattern is the single character "x".
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape("ESC", buf);
        // Verify that the mock escape util received the correct arguments:
        //   escapeChars = "ESC"
        //   buf        = the same StringBuffer instance
        //   next       = 'x' (the only character of the pattern)
        //   pointer    = 1 (already incremented before the call)
        verify(mockEscapeUtil, times(1)).escape(eq("ESC"), eq(buf), eq('x'), eq(1));
        // The internal pointer must have been incremented to 1
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int pointerValue = pointerField.getInt(tokenStream);
        assertEquals(1, pointerValue);
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}, escapeChars={2}")
    @MethodSource("withinBoundsProvider")
    void optionEscapeInvokesEscapeUtilWhenPointerInBounds(ArgumentsHolder args) throws Exception {
        // recreate tokenStream with the required pattern
        tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
        // inject the mock again (setup does it, but we recreated tokenStream)
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, args.startPointer);
        tokenStream.optionEscape(args.escapeChars, args.buf);
        // verify interaction
        verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq(args.nextChar), eq(args.expectedPointer));
        // pointer must have been advanced
        assertEquals(args.expectedPointer, getPointer(tokenStream));
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}")
    @MethodSource("noEscapeProvider")
    void optionEscapeDoesNothingWhenPointerAtOrBeyondLength(ArgumentsHolder args) throws Exception {
        tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, args.startPointer);
        StringBuffer originalBuf = new StringBuffer(args.buf.toString());
        tokenStream.optionEscape(args.escapeChars, args.buf);
        // buffer must stay unchanged
        assertEquals(originalBuf.toString(), args.buf.toString());
        // pointer must stay unchanged
        assertEquals(args.startPointer, getPointer(tokenStream));
        // no interaction with escape util
        verifyNoInteractions(mockEscapeUtil);
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}")
    @MethodSource("lastCharProvider")
    void optionEscapeEscapesLastCharacter(ArgumentsHolder args) throws Exception {
        tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, args.startPointer);
        tokenStream.optionEscape(args.escapeChars, args.buf);
        verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq('z'), eq(6));
        assertEquals(6, getPointer(tokenStream));
    }

    @ParameterizedTest(name = "[{index}] pattern=\"{0}\", escapeChars={1}")
    @MethodSource("unicodeProvider")
    void optionEscapeHandlesUnicodeCharacters(ArgumentsHolder args) throws Exception {
        tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, args.startPointer);
        tokenStream.optionEscape(args.escapeChars, args.buf);
        verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq(args.nextChar), eq(1));
        assertEquals(1, getPointer(tokenStream));
    }

    /**
     * Null StringBuffer should result in NPE
     */
    @Test
    void optionEscapeWithNullStringBufferThrowsNPE() throws Exception {
        tokenStream = new TokenStream("X", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape("any", null));
    }

    /**
     * Escape characters string containing the escape character itself
     */
    @Test
    void optionEscapeForwardsEscapeCharInEscapeChars() throws Exception {
        tokenStream = new TokenStream("%", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        StringBuffer buf = new StringBuffer("buf");
        tokenStream.optionEscape("\\", buf);
        verify(mockEscapeUtil, times(1)).escape(eq("\\"), eq(buf), eq('%'), eq(1));
        assertEquals(1, getPointer(tokenStream));
    }

    /**
     * Large escapeChars string – unchanged forwarding
     */
    @Test
    void optionEscapeWithLargeEscapeCharsString() throws Exception {
        String largeEscapeChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:',.<>/?`~";
        tokenStream = new TokenStream("L", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        StringBuffer buf = new StringBuffer("largeBuf");
        tokenStream.optionEscape(largeEscapeChars, buf);
        verify(mockEscapeUtil, times(1)).escape(eq(largeEscapeChars), eq(buf), eq('L'), eq(1));
        assertEquals(1, getPointer(tokenStream));
    }

    /**
     * Multiple sequential calls – pointer advances correctly
     */
    @Test
    void optionEscapeMultipleSequentialCalls() throws Exception {
        tokenStream = new TokenStream("ab", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        // first call – should process 'a'
        StringBuffer first = new StringBuffer("first");
        tokenStream.optionEscape("seq", first);
        verify(mockEscapeUtil, times(1)).escape(eq("seq"), eq(first), eq('a'), eq(1));
        assertEquals(1, getPointer(tokenStream));
        // reset mock to verify only the second call
        reset(mockEscapeUtil);
        // second call – should process 'b'
        StringBuffer second = new StringBuffer("second");
        tokenStream.optionEscape("seq", second);
        verify(mockEscapeUtil, times(1)).escape(eq("seq"), eq(second), eq('b'), eq(2));
        assertEquals(2, getPointer(tokenStream));
        // reset mock again for the third call
        reset(mockEscapeUtil);
        // third call – pointer == length, nothing should happen
        StringBuffer third = new StringBuffer("third");
        tokenStream.optionEscape("seq", third);
        verifyNoInteractions(mockEscapeUtil);
        assertEquals(2, getPointer(tokenStream));
        assertEquals("third", third.toString());
    }

    /**
     * Invalid pointer values – expect StringIndexOutOfBoundsException
     */
    @Test
    void optionEscapeWithNegativePointerThrowsException() throws Exception {
        tokenStream = new TokenStream("abc", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, -1);
        assertThrows(StringIndexOutOfBoundsException.class, () -> tokenStream.optionEscape("any", new StringBuffer("buffer")));
    }

    @Test
    void optionEscapeWithVeryNegativePointerThrowsException() throws Exception {
        tokenStream = new TokenStream("xyz", new RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
        setPointer(tokenStream, -5);
        assertThrows(StringIndexOutOfBoundsException.class, () -> tokenStream.optionEscape("", new StringBuffer("buf")));
    }
}

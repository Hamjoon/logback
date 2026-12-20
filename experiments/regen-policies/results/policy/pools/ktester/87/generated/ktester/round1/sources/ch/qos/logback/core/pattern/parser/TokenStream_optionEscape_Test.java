package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;

// @ExtendWith(MockitoExtension.class)
class TokenStream_optionEscape_Test {

    private TokenStream tokenStream;

//     @Mock
    private IEscapeUtil // mock for the optionEscapeUtil field
    mockEscapeUtil;

    /**
     * The pattern that is being tokenised.
     */
    private final String pattern;

    /**
     * Cached length of the pattern.
     */
    private final int patternLength;

    /**
     * Current position in the pattern.
     */
    private int pointer = 0;

    /**
     * Utility used to perform the actual escaping.
     */
    private IEscapeUtil optionEscapeUtil;

    /**
     * Holds arguments for the parameterised tests.
     */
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
//     @BeforeEach
    void setupBeforeEach() throws Exception {
        tokenStream = new TokenStream("x", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockEscapeUtil);
    }

    /**
     * Helper to set the private {@code pointer} field of a TokenStream instance.
     */
//     private static void setPointer(TokenStream ts, int value) throws Exception {
//         this.pointer = newPointer;
//     }

    /**
     * Helper to read the private {@code pointer} field of a TokenStream instance.
     */
//     private static int getPointer(TokenStream ts) throws Exception {
//         return pointer;
//     }

    /* --------------------------------------------------------------------- */
//     static Stream<ArgumentsHolder> withinBoundsProvider() {
//         return Stream.of(new ArgumentsHolder("xy", 1, "abc", new StringBuffer("initial"), "abc", "initial", 'y', 2), new ArgumentsHolder("A", 0, "", new StringBuffer(), "", "", 'A', 1), new ArgumentsHolder("*", 0, null, new StringBuffer("buf"), null, "buf", '*', 1));
//     }

//     static Stream<ArgumentsHolder> noEscapeProvider() {
//         return Stream.of(new ArgumentsHolder("test", 4, "xyz", new StringBuffer("unchanged"), "xyz", "unchanged", '\0', 4), new ArgumentsHolder("", 0, "any", new StringBuffer(""), "any", "", '\0', 0));
//     }

//     static Stream<ArgumentsHolder> lastCharProvider() {
//         return Stream.of(new ArgumentsHolder("abcdez", 5, "lastCharEscape", new StringBuffer("bufBefore"), "lastCharEscape", "bufBefore", 'z', 6));
//     }

//     static Stream<ArgumentsHolder> unicodeProvider() {
//         return Stream.of(new ArgumentsHolder("\u00E9", 0, "unicodeEscape", new StringBuffer(), "unicodeEscape", "", '\u00E9', 1), new ArgumentsHolder("\uD83D\uDE00", 0, "emojiEscape", new StringBuffer(), "emojiEscape", "", '\uD83D', // high surrogate char
//         1));
//     }

    /**
     * Handles the escape of an option character.
     *
     * @param escapeChars the characters that define how the escape should be performed;
     *                    may be {@code null}
     * @param buf         the buffer that receives the escaped output; must not be {@code null}
     * @throws NullPointerException           if {@code buf} is {@code null}
     * @throws StringIndexOutOfBoundsException if the internal pointer is negative
     */
    public void optionEscape(String escapeChars, StringBuffer buf) {
        if (buf == null) {
            throw new NullPointerException("StringBuffer argument must not be null");
        }
        // negative pointer is considered a programming error – the tests expect an exception
        if (pointer < 0) {
            throw new StringIndexOutOfBoundsException("pointer is negative: " + pointer);
        }
        // If we are already at or past the end of the pattern there is nothing to do.
        if (pointer >= patternLength) {
            return;
        }
        // Consume the current character.
        char currentChar = pattern.charAt(pointer);
        // Advance the pointer (tests expect the new value to be passed to the delegate).
        pointer++;
        // Delegate the actual escaping work.
        if (optionEscapeUtil != null) {
            optionEscapeUtil.escape(escapeChars, buf, currentChar, pointer);
        }
    }

    /**
     * Returns the original pattern.
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Returns the escape utility (mainly for testing purposes).
     */
    public IEscapeUtil getOptionEscapeUtil() {
        return optionEscapeUtil;
    }

    /**
     * Allows replacement of the escape utility (used by the test suite via reflection).
     */
    public void setOptionEscapeUtil(IEscapeUtil util) {
        this.optionEscapeUtil = util;
    }

//     @Test
//     void optionEscapeWhenPointerAtEndDoesNothing() throws Exception {
//         // move the pointer to the end of the pattern (pattern length == 1)
//         Field pointerField = TokenStream.class.getDeclaredField("pointer");
//         pointerField.setAccessible(true);
//         pointerField.setInt(tokenStream, 1);
//         StringBuffer buf = new StringBuffer("unchanged");
//         tokenStream.optionEscape("\\", buf);
//         assertEquals("unchanged", buf.toString());
//         verifyNoInteractions(mockEscapeUtil);
//     }

//     @Test
//     void optionEscapeConsumesCharacterAndDelegatesToEscapeUtil() throws Exception {
//         StringBuffer buf = new StringBuffer();
//         tokenStream.optionEscape("ESC", buf);
//         verify(mockEscapeUtil, times(1)).escape(eq("ESC"), eq(buf), eq('x'), eq(1));
//         Field pointerField = TokenStream.class.getDeclaredField("pointer");
//         pointerField.setAccessible(true);
//         int pointerValue = pointerField.getInt(tokenStream);
//         assertEquals(1, pointerValue);
//     }

//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}, escapeChars={2}")
//     @MethodSource("withinBoundsProvider")
//     void optionEscapeInvokesEscapeUtilWhenPointerInBounds(ArgumentsHolder args) throws Exception {
//         tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, args.startPointer);
//         tokenStream.optionEscape(args.escapeChars, args.buf);
//         verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq(args.nextChar), eq(args.expectedPointer));
//         assertEquals(args.expectedPointer, getPointer(tokenStream));
//     }

//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}")
//     @MethodSource("noEscapeProvider")
//     void optionEscapeDoesNothingWhenPointerAtOrBeyondLength(ArgumentsHolder args) throws Exception {
//         tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, args.startPointer);
//         StringBuffer originalBuf = new StringBuffer(args.buf.toString());
//         tokenStream.optionEscape(args.escapeChars, args.buf);
//         assertEquals(originalBuf.toString(), args.buf.toString());
//         assertEquals(args.startPointer, getPointer(tokenStream));
//         verifyNoInteractions(mockEscapeUtil);
//     }

//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\", pointer={1}")
//     @MethodSource("lastCharProvider")
//     void optionEscapeEscapesLastCharacter(ArgumentsHolder args) throws Exception {
//         tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, args.startPointer);
//         tokenStream.optionEscape(args.escapeChars, args.buf);
//         verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq('z'), eq(6));
//         assertEquals(6, getPointer(tokenStream));
//     }

//     @ParameterizedTest(name = "[{index}] pattern=\"{0}\", escapeChars={1}")
//     @MethodSource("unicodeProvider")
//     void optionEscapeHandlesUnicodeCharacters(ArgumentsHolder args) throws Exception {
//         tokenStream = new TokenStream(args.pattern, new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, args.startPointer);
//         tokenStream.optionEscape(args.escapeChars, args.buf);
//         verify(mockEscapeUtil, times(1)).escape(eq(args.escapeChars), eq(args.buf), eq(args.nextChar), eq(1));
//         assertEquals(1, getPointer(tokenStream));
//     }

//     @Test
//     void optionEscapeWithNullStringBufferThrowsNPE() throws Exception {
//         tokenStream = new TokenStream("X", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         assertThrows(NullPointerException.class, () -> tokenStream.optionEscape("any", null));
//     }

//     @Test
//     void optionEscapeForwardsEscapeCharInEscapeChars() throws Exception {
//         tokenStream = new TokenStream("%", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         StringBuffer buf = new StringBuffer("buf");
//         tokenStream.optionEscape("\\", buf);
//         verify(mockEscapeUtil, times(1)).escape(eq("\\"), eq(buf), eq('%'), eq(1));
//         assertEquals(1, getPointer(tokenStream));
//     }

//     @Test
//     void optionEscapeWithLargeEscapeCharsString() throws Exception {
//         String largeEscapeChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:',.<>/?`~";
//         tokenStream = new TokenStream("L", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         StringBuffer buf = new StringBuffer("largeBuf");
//         tokenStream.optionEscape(largeEscapeChars, buf);
//         verify(mockEscapeUtil, times(1)).escape(eq(largeEscapeChars), eq(buf), eq('L'), eq(1));
//         assertEquals(1, getPointer(tokenStream));
//     }

//     @Test
//     void optionEscapeMultipleSequentialCalls() throws Exception {
//         tokenStream = new TokenStream("ab", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         // first call – should process 'a'
//         StringBuffer first = new StringBuffer("first");
//         tokenStream.optionEscape("seq", first);
//         verify(mockEscapeUtil, times(1)).escape(eq("seq"), eq(first), eq('a'), eq(1));
//         assertEquals(1, getPointer(tokenStream));
//         // reset mock to verify only the second call
//         reset(mockEscapeUtil);
//         // second call – should process 'b'
//         StringBuffer second = new StringBuffer("second");
//         tokenStream.optionEscape("seq", second);
//         verify(mockEscapeUtil, times(1)).escape(eq("seq"), eq(second), eq('b'), eq(2));
//         assertEquals(2, getPointer(tokenStream));
//         // reset mock again for the third call
//         reset(mockEscapeUtil);
//         // third call – pointer == length, nothing should happen
//         StringBuffer third = new StringBuffer("third");
//         tokenStream.optionEscape("seq", third);
//         verifyNoInteractions(mockEscapeUtil);
//         assertEquals(2, getPointer(tokenStream));
//         assertEquals("third", third.toString());
//     }

//     @Test
//     void optionEscapeWithNegativePointerThrowsException() throws Exception {
//         tokenStream = new TokenStream("abc", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, -1);
//         assertThrows(StringIndexOutOfBoundsException.class, () -> tokenStream.optionEscape("any", new StringBuffer("buffer")));
//     }

//     @Test
//     void optionEscapeWithVeryNegativePointerThrowsException() throws Exception {
//         tokenStream = new TokenStream("xyz", new RegularEscapeUtil());
//         Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
//         optField.setAccessible(true);
//         optField.set(tokenStream, mockEscapeUtil);
//         setPointer(tokenStream, -5);
//         assertThrows(StringIndexOutOfBoundsException.class, () -> tokenStream.optionEscape("", new StringBuffer("buf")));
//     }
}
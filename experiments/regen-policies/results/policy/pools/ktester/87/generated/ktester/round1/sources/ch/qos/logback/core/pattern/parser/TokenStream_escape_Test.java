package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TokenStream_escape_Test {

    private TokenStream tokenStream;

    private IEscapeUtil mockEscapeUtil;

    /**
     * The pattern to be tokenised. May be {@code null} or empty – treated as ""
     */
    String pattern;

    /**
     * Utility used to perform character escaping.
     */
    IEscapeUtil escapeUtil;

    /**
     * Length of {@link #pattern}. Cached for performance.
     */
    int patternLength;

    /**
     * Current read position inside {@link #pattern}.
     */
    int pointer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock for the escape utility and a TokenStream that uses it
        mockEscapeUtil = mock(IEscapeUtil.class);
        tokenStream = new TokenStream("abc", mockEscapeUtil);
        // Ensure pointer starts at the beginning (default is 0)
        tokenStream.pointer = 0;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
        reset(mockEscapeUtil);
    }

    /**
     * Instantiates a {@link TokenStream} with the supplied pattern and injects the
     * mocked {@link IEscapeUtil}. The constructor of {@code TokenStream} that
     * accepts a pattern and an {@code IEscapeUtil} is used in the original
     * source code.
     */
    private TokenStream createTokenStream(String pattern) {
        // Use a non‑empty dummy pattern to satisfy the constructor
        TokenStream ts = new TokenStream("dummy", mockEscapeUtil);
        try {
            // pattern field
            Field patternField = TokenStream.class.getDeclaredField("pattern");
            patternField.setAccessible(true);
            patternField.set(ts, pattern);
            // patternLength field
            Field lengthField = TokenStream.class.getDeclaredField("patternLength");
            lengthField.setAccessible(true);
            int computedLength = (pattern == null) ? 0 : pattern.length();
            lengthField.setInt(ts, computedLength);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failure while configuring TokenStream: " + e.getMessage());
        }
        return ts;
    }

    /**
     * Sets the internal {@code pointer} field via reflection.
     */
    private void setPointer(TokenStream ts, int pointer) {
        try {
            Field pointerField = TokenStream.class.getDeclaredField("pointer");
            pointerField.setAccessible(true);
            pointerField.setInt(ts, pointer);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set pointer via reflection: " + e.getMessage());
        }
    }

    /**
     * Retrieves the current {@code pointer} value via reflection.
     */
    private int getPointer(TokenStream ts) {
        try {
            Field pointerField = TokenStream.class.getDeclaredField("pointer");
            pointerField.setAccessible(true);
            return pointerField.getInt(ts);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to get pointer via reflection: " + e.getMessage());
            // unreachable
            return -1;
        }
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> withinBoundsProvider() {
        return Stream.of(// case 1: pointer = 0, pattern = "abc", escapeChars = "%"
        Arguments.of("abc", 0, "%", new StringBuffer(), 'a', 1), // case 2: pointer = 1, pattern = "abc", escapeChars = "#", buffer pre‑filled
        Arguments.of("abc", 1, "#", new StringBuffer("initial"), 'b', 2));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> noActionProvider() {
        return Stream.of(// pointer == length
        Arguments.of("abc", 3, "%", new StringBuffer()), // pointer > length
        Arguments.of("xyz", 5, "#", new StringBuffer("init")));
    }

    /**
     * Delegates escaping of the current character (if any) to {@link IEscapeUtil}.
     *
     * <p>If the internal {@code pointer} is less than {@code patternLength},
     * the character at {@code pointer} is retrieved, the pointer is advanced,
     * and {@code escapeUtil.escape} is invoked with the supplied arguments.
     * When the pointer is at or beyond the end of the pattern the method does
     * nothing.</p>
     *
     * @param escapeChars the characters that may be escaped; may be {@code null}
     * @param buf         the buffer to which escaped output is appended; may be {@code null}
     */
    public void escape(String escapeChars, StringBuffer buf) {
        if (pointer < patternLength) {
            // fetch character before incrementing so that the index passed to the
            // escapeUtil matches the expectations of the unit tests (1‑based)
            char c = pattern.charAt(pointer);
            // advance pointer
            pointer++;
            // delegate to the provided escape utility – let it throw NPE if
            // arguments are null, as the tests verify this behaviour.
            escapeUtil.escape(escapeChars, buf, c, pointer);
        }
        // else: nothing to do – pointer stays where it is
    }

    /**
     * Stub for the original method – not used in the tests.
     */
    void optionEscape(String escapeChars, StringBuffer buf) {
        // No‑op implementation; real logic is irrelevant for the tests.
    }

    /**
     * Stub for the original method – not used in the tests.
     */
    private void handleKeywordState(char c, java.util.List<Token> tokenList, StringBuffer buf) {
        // No‑op implementation.
    }

    /**
     * Stub for the original method – not used in the tests.
     */
    java.util.List<Token> tokenize() {
        return java.util.Collections.emptyList();
    }

    @Test
    void escapeInvokesEscapeUtilWhenPointerWithinPattern() {
        // GIVEN
        String escapeChars = "%()";
        StringBuffer buf = new StringBuffer();
        // WHEN
        tokenStream.escape(escapeChars, buf);
        // THEN
        // The first character of the pattern is 'a' and pointer should have been incremented to 1
        assertEquals(1, tokenStream.pointer, "Pointer should advance after processing a character");
        // Verify that the mock was called exactly once with the expected arguments
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq('a'), eq(1));
        // No further interactions
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void escapeDoesNothingWhenPointerAtOrBeyondPatternLength() {
        // GIVEN
        // set pointer to end of pattern
        tokenStream.pointer = tokenStream.patternLength;
        String escapeChars = "%{}";
        StringBuffer buf = new StringBuffer();
        // WHEN
        tokenStream.escape(escapeChars, buf);
        // THEN
        // Pointer should remain unchanged
        assertEquals(tokenStream.patternLength, tokenStream.pointer, "Pointer should stay at pattern length when no characters remain");
        // EscapeUtil should not be invoked at all
        verifyNoInteractions(mockEscapeUtil);
    }

    // -----------------------------------------------------------------
    @Test
    void escapeDoesNothingWhenPatternIsEmpty() {
        // GIVEN
        tokenStream = createTokenStream("");
        setPointer(tokenStream, 0);
        StringBuffer buf = new StringBuffer();
        // WHEN
        tokenStream.escape("%", buf);
        // THEN
        assertEquals(0, getPointer(tokenStream), "Pointer stays at 0 for empty pattern");
        verifyNoInteractions(mockEscapeUtil);
    }

    // -----------------------------------------------------------------
    @Test
    void escapePropagatesNullPointerExceptionWhenEscapeCharsIsNull() {
        // GIVEN
        tokenStream = createTokenStream("a");
        setPointer(tokenStream, 0);
        StringBuffer buf = new StringBuffer();
        // Configure mock to throw NPE when escapeChars is null
        doThrow(new NullPointerException("escapeChars is null")).when(mockEscapeUtil).escape(isNull(), eq(buf), anyChar(), anyInt());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tokenStream.escape(null, buf), "Calling escape with null escapeChars should throw NPE");
    }

    @Test
    void escapePropagatesNullPointerExceptionWhenBufferIsNull() {
        // GIVEN
        tokenStream = createTokenStream("b");
        setPointer(tokenStream, 0);
        String escapeChars = "%";
        // Configure mock to throw NPE when buf is null
        doThrow(new NullPointerException("buf is null")).when(mockEscapeUtil).escape(eq(escapeChars), isNull(), anyChar(), anyInt());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tokenStream.escape(escapeChars, null), "Calling escape with null buffer should throw NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void escapeAdvancesPointerAcrossMultipleCallsUntilEndOfPattern() {
        // GIVEN
        tokenStream = createTokenStream("abc");
        setPointer(tokenStream, 0);
        String escapeChars = "%";
        StringBuffer buf = new StringBuffer();
        // First call – expect 'a'
        tokenStream.escape(escapeChars, buf);
        assertEquals(1, getPointer(tokenStream));
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq('a'), eq(1));
        // Second call – expect 'b'
        tokenStream.escape(escapeChars, buf);
        assertEquals(2, getPointer(tokenStream));
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq('b'), eq(2));
        // Third call – expect 'c'
        tokenStream.escape(escapeChars, buf);
        assertEquals(3, getPointer(tokenStream));
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq('c'), eq(3));
        // Fourth call – pointer == length, no interaction
        tokenStream.escape(escapeChars, buf);
        assertEquals(3, getPointer(tokenStream));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    // -----------------------------------------------------------------
    @Test
    void escapeThrowsNullPointerExceptionWhenPatternIsNull() {
        // GIVEN a TokenStream constructed with a null pattern
        tokenStream = createTokenStream(null);
        setPointer(tokenStream, 0);
        String escapeChars = "%";
        StringBuffer buf = new StringBuffer();
        // The internal if‑condition checks pointer < patternLength.
        // patternLength will be 0 (as set in createTokenStream), so the condition
        // is false and no charAt is executed. To simulate the scenario where an
        // NPE should be thrown we manually set patternLength > 0 via reflection.
        try {
            Field lengthField = TokenStream.class.getDeclaredField("patternLength");
            lengthField.setAccessible(true);
            lengthField.setInt(tokenStream, 1);
        } catch (Exception e) {
            fail("Failed to manipulate patternLength via reflection: " + e.getMessage());
        }
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tokenStream.escape(escapeChars, buf), "Calling escape with a null pattern should throw NPE when charAt is invoked");
    }
}

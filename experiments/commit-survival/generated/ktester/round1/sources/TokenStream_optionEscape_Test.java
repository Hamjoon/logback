package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TokenStream_optionEscape_Test {

    private TokenStream tokenStream;

    @Mock
    private IEscapeUtil mockOptionEscapeUtil;

    /**
     * Creates a {@link TokenStream} with a simple pattern and replaces its
     * {@code optionEscapeUtil} field with a Mockito mock. This allows us to
     * verify the interaction performed by {@code optionEscape(...)} without
     * depending on the real {@code RestrictedEscapeUtil} implementation.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // pattern length 1 – the character 'x' will be consumed by optionEscape
        tokenStream = new TokenStream("x", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        // Replace the final field optionEscapeUtil with the mock
        Field optionEscapeUtilField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optionEscapeUtilField.setAccessible(true);
        optionEscapeUtilField.set(tokenStream, mockOptionEscapeUtil);
    }

    @Test
    void optionEscape_callsEscapeUtilWhenPointerInRange() throws Exception {
        // given
        String escapeChars = "ABC";
        StringBuffer buf = new StringBuffer();
        // pre‑condition: pointer should be at the start (0)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        assertEquals(0, pointerField.getInt(tokenStream));
        // when
        tokenStream.optionEscape(escapeChars, buf);
        // then
        // the mock should have been called exactly once with the expected arguments
        verify(mockOptionEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq('x'), eq(1));
        // pointer must have been advanced by one
        assertEquals(1, pointerField.getInt(tokenStream));
    }

    @Test
    void optionEscape_doesNothingWhenPointerAtOrBeyondEnd() throws Exception {
        // given
        // move pointer to the end of the pattern (pattern length == 1)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, tokenStream.patternLength);
        String escapeChars = "XYZ";
        StringBuffer buf = new StringBuffer();
        // when
        tokenStream.optionEscape(escapeChars, buf);
        // then
        // the mock should never be invoked because there is no character to consume
        verifyNoInteractions(mockOptionEscapeUtil);
        // pointer should remain unchanged
        assertEquals(tokenStream.patternLength, pointerField.getInt(tokenStream));
    }

    // ---------- group: optionEscape - pointer at or beyond pattern length ----------
    @Test
    void optionEscape_noActionWhenPatternEmpty() throws Exception {
        // pattern length = 0, pointer = 0
        tokenStream = new TokenStream("", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        // replace util with mock
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        String escapeChars = "!";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        verifyNoInteractions(mockOptionEscapeUtil);
        // pointer stays 0
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(0, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - normal execution with single character ----------
    @Test
    void optionEscape_normalSingleChar() throws Exception {
        tokenStream = new TokenStream("a", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        String escapeChars = "#";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('a'), eq(1));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(1, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - buffer pre‑filled ----------
    @Test
    void optionEscape_bufferPreFilled() throws Exception {
        tokenStream = new TokenStream("b", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        String escapeChars = "!";
        StringBuffer buf = new StringBuffer("pre");
        tokenStream.optionEscape(escapeChars, buf);
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('b'), eq(1));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(1, pointer.getInt(tokenStream));
        // we do not assert the actual content because the mock does not modify the buffer
    }

    // ---------- group: optionEscape - escape character present in pattern ----------
    @Test
    void optionEscape_escapeCharInPattern() throws Exception {
        tokenStream = new TokenStream("\\", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // escape char itself
        String escapeChars = "\\";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('\\'), eq(1));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(1, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - empty escapeChars string ----------
    @Test
    void optionEscape_emptyEscapeChars() throws Exception {
        tokenStream = new TokenStream("c", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // empty
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('c'), eq(1));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(1, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - multiple sequential calls ----------
    @Test
    void optionEscape_multipleSequentialCalls() throws Exception {
        tokenStream = new TokenStream("xy", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        String escapeChars = "#";
        StringBuffer buf = new StringBuffer();
        // first call
        tokenStream.optionEscape(escapeChars, buf);
        // second call
        tokenStream.optionEscape(escapeChars, buf);
        InOrder inOrder = inOrder(mockOptionEscapeUtil);
        inOrder.verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('x'), eq(1));
        inOrder.verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('y'), eq(2));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(2, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - pointer not starting at zero ----------
    @Test
    void optionEscape_pointerStartsAtNonZero() throws Exception {
        tokenStream = new TokenStream("abcde", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // set pointer to 2 (character 'c')
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        pointer.setInt(tokenStream, 2);
        String escapeChars = "!";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        // after call pointer should be 3
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('c'), eq(3));
        assertEquals(3, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - curly left character handling ----------
    @Test
    void optionEscape_curlyLeftCharacter() throws Exception {
        tokenStream = new TokenStream("{", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        String escapeChars = "{";
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape(escapeChars, buf);
        verify(mockOptionEscapeUtil).escape(eq(escapeChars), eq(buf), eq('{'), eq(1));
        Field pointer = TokenStream.class.getDeclaredField("pointer");
        pointer.setAccessible(true);
        assertEquals(1, pointer.getInt(tokenStream));
    }

    // ---------- group: optionEscape - null escapeChars ----------
    @Test
    void optionEscape_nullEscapeChars_throwsNPE() throws Exception {
        tokenStream = new TokenStream("abc", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // configure mock to throw NPE when escapeChars is null
        doThrow(new NullPointerException("escapeChars is null")).when(mockOptionEscapeUtil).escape(isNull(), any(), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer();
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape(null, buf));
    }

    // ---------- group: optionEscape - null buf ----------
    @Test
    void optionEscape_nullBuffer_throwsNPE() throws Exception {
        tokenStream = new TokenStream("xyz", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // configure mock to throw NPE when buf is null
        doThrow(new NullPointerException("buf is null")).when(mockOptionEscapeUtil).escape(anyString(), isNull(), anyChar(), anyInt());
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape("#", null));
    }

    // ---------- group: optionEscape - null pattern ----------
    @Test
    void optionEscape_nullPattern_throwsNPE() throws Exception {
        tokenStream = new TokenStream("any", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        // force the private 'pattern' field to null via reflection
        Field patternField = TokenStream.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(tokenStream, null);
        String escapeChars = "!";
        StringBuffer buf = new StringBuffer();
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape(escapeChars, buf));
    }

    // ---------- group: optionEscape - escapeUtil throws IllegalArgumentException ----------
    @Test
    void optionEscape_escapeUtilThrowsIllegalArgumentException() throws Exception {
        tokenStream = new TokenStream("m", new ch.qos.logback.core.pattern.util.RegularEscapeUtil());
        Field optField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optField.setAccessible(true);
        optField.set(tokenStream, mockOptionEscapeUtil);
        // mock throws IllegalArgumentException for any call
        doThrow(new IllegalArgumentException("forced")).when(mockOptionEscapeUtil).escape(anyString(), any(), anyChar(), anyInt());
        String escapeChars = "%";
        StringBuffer buf = new StringBuffer();
        assertThrows(IllegalArgumentException.class, () -> tokenStream.optionEscape(escapeChars, buf));
    }
}

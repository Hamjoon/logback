package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TokenStream_optionEscape_Test {

    private TokenStream tokenStream;

    @Mock
    private IEscapeUtil mockEscapeUtil;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Construct a TokenStream with a non‑empty pattern; the concrete escape util used for
        // the main parsing logic is irrelevant for optionEscape().
        tokenStream = new TokenStream("abc", new RegularEscapeUtil());
        // Replace the internal RestrictedEscapeUtil with a Mockito mock so that we can
        // verify calls made by optionEscape().
        Field optionEscapeField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optionEscapeField.setAccessible(true);
        optionEscapeField.set(tokenStream, mockEscapeUtil);
    }

    /**
     * Replace the {@code optionEscapeUtil} field of the current {@code tokenStream} with {@link #mockEscapeUtil}.
     */
    private void replaceOptionEscapeUtilWithMock() throws Exception {
        Field optionEscapeField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optionEscapeField.setAccessible(true);
        optionEscapeField.set(tokenStream, mockEscapeUtil);
    }

    /**
     * Set the internal {@code pointer} field to a given value.
     */
    private void setPointer(int value) throws Exception {
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, value);
    }

    /**
     * Assert that the internal {@code pointer} field equals the expected value.
     */
    private void assertPointerEquals(int expected) throws Exception {
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int actual = (int) pointerField.get(tokenStream);
        assertEquals(expected, actual, "Unexpected pointer value");
    }

    @Test
    void optionEscapeAdvancesPointerAndDelegatesToEscapeUtil() throws Exception {
        // Given
        String escapeChars = "xyz";
        StringBuffer buf = new StringBuffer();
        // When
        tokenStream.optionEscape(escapeChars, buf);
        // Then
        // The pointer should have moved from 0 to 1
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int pointer = (int) pointerField.get(tokenStream);
        assertEquals(1, pointer, "pointer must be incremented after processing one character");
        // The mock EscapeUtil must have been called with the correct arguments:
        //   escapeChars, the same buffer, the character at position 0 ('a'), and the new pointer value (1)
        verify(mockEscapeUtil).escape(eq(escapeChars), eq(buf), eq('a'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeDoesNothingWhenPointerAtOrBeyondPatternLength() throws Exception {
        // Given: move the pointer to the end of the pattern ("abc" length = 3)
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, 3);
        StringBuffer buf = new StringBuffer();
        // When
        tokenStream.optionEscape("any", buf);
        // Then
        // Pointer must stay unchanged
        int pointer = (int) pointerField.get(tokenStream);
        assertEquals(3, pointer, "pointer should remain unchanged when already at pattern end");
        // No interaction with the mock EscapeUtil should happen
        verifyNoInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeSingleCharacterPatternAdvancesPointerToEnd() throws Exception {
        // Pattern of length 1
        tokenStream = new TokenStream("x", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        // Make the mock append the consumed character to the buffer
        doAnswer(invocation -> {
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            buf.append(next);
            return null;
        }).when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape("%", buf);
        // Verify pointer is now 1 (end of pattern)
        assertPointerEquals(1);
        // Buffer should contain the single character 'x' appended by the mock
        assertEquals("x", buf.toString());
        // Ensure exactly one delegation
        verify(mockEscapeUtil).escape(eq("%"), eq(buf), eq('x'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeMultipleSequentialCallsAdvancePointerCorrectly() throws Exception {
        // Use the default pattern "abc"
        // Mock will simply append the character it receives.
        doAnswer(invocation -> {
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            buf.append(next);
            return null;
        }).when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer("start-");
        // Call three times – should consume 'a', 'b', 'c'
        tokenStream.optionEscape("%$", buf);
        tokenStream.optionEscape("%$", buf);
        tokenStream.optionEscape("%$", buf);
        // Verify final pointer value
        assertPointerEquals(3);
        // Buffer should now be "start-abc"
        assertEquals("start-abc", buf.toString());
        // Verify each call received the correct character and pointer value
        verify(mockEscapeUtil).escape(eq("%$"), eq(buf), eq('a'), eq(1));
        verify(mockEscapeUtil).escape(eq("%$"), eq(buf), eq('b'), eq(2));
        verify(mockEscapeUtil).escape(eq("%$"), eq(buf), eq('c'), eq(3));
        verifyNoMoreInteractions(mockEscapeUtil);
        // A fourth call must be a no‑op
        tokenStream.optionEscape("%$", buf);
        // Pointer stays at 3, no additional interaction
        assertPointerEquals(3);
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeWithEmptyEscapeCharsStillDelegates() throws Exception {
        // Pattern "a"
        tokenStream = new TokenStream("a", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        // Mock will not modify the buffer (no side‑effect needed for this test)
        doNothing().when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer("buf");
        tokenStream.optionEscape("", buf);
        // Pointer must have advanced
        assertPointerEquals(1);
        // Buffer should stay unchanged because mock does nothing
        assertEquals("buf", buf.toString());
        verify(mockEscapeUtil).escape(eq(""), eq(buf), eq('a'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeWithInitiallyEmptyStringBufferIsPopulatedByDelegate() throws Exception {
        // Pattern "%"
        tokenStream = new TokenStream("%", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        // Mock appends the consumed character
        doAnswer(invocation -> {
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            buf.append(next);
            return null;
        }).when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        // empty
        StringBuffer buf = new StringBuffer();
        tokenStream.optionEscape("%", buf);
        assertPointerEquals(1);
        assertEquals("%", buf.toString());
        verify(mockEscapeUtil).escape(eq("%"), eq(buf), eq('%'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeWithZeroLengthPatternDoesNothingRegardlessOfPointer() throws Exception {
        // Empty pattern
        tokenStream = new TokenStream("", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        StringBuffer buf = new StringBuffer("unchanged");
        tokenStream.optionEscape("%$", buf);
        // Pointer stays at 0 (patternLength is also 0)
        assertPointerEquals(0);
        assertEquals("unchanged", buf.toString());
        verifyNoInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeWhenPointerAtLastCharacterAdvancesToPatternLength() throws Exception {
        // Pattern "abc"
        tokenStream = new TokenStream("abc", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        // Set pointer to length-1 (2)
        setPointer(2);
        // Mock appends the character
        doAnswer(invocation -> {
            StringBuffer buf = invocation.getArgument(1);
            char next = invocation.getArgument(2);
            buf.append(next);
            return null;
        }).when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer("pre");
        tokenStream.optionEscape("%", buf);
        // Pointer should now be exactly patternLength (3)
        assertPointerEquals(3);
        // Buffer should contain the appended 'c'
        assertEquals("prec", buf.toString());
        verify(mockEscapeUtil).escape(eq("%"), eq(buf), eq('c'), eq(3));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    @Test
    void optionEscapeWithNullStringBufferThrowsNullPointerException() throws Exception {
        // Use a real RestrictedEscapeUtil (not the mock) because the mock would not throw.
        tokenStream = new TokenStream("a", new RegularEscapeUtil());
        // Replace with the real implementation
        Field optionEscapeField = TokenStream.class.getDeclaredField("optionEscapeUtil");
        optionEscapeField.setAccessible(true);
        optionEscapeField.set(tokenStream, new RestrictedEscapeUtil());
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape("%$", null), "Passing a null StringBuffer should result in NPE");
    }

    @Test
    void optionEscapeWithNullEscapeCharsPropagatesNullPointerExceptionFromDelegate() throws Exception {
        // Mock will throw NPE when escapeChars is null
        doThrow(NullPointerException.class).when(mockEscapeUtil).escape(isNull(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer("abc");
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape(null, buf), "Null escapeChars should cause delegate to throw NPE");
    }

    @Test
    void optionEscapeWithNegativePointerThrowsStringIndexOutOfBoundsException() throws Exception {
        // Set pointer to -1 (still less than patternLength)
        setPointer(-1);
        StringBuffer buf = new StringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> tokenStream.optionEscape("%$", buf), "Negative pointer should cause charAt(-1) to throw");
    }

    @Test
    void optionEscapeWithNullPatternThrowsNullPointerException() throws Exception {
        // Create a normal instance then force pattern to null via reflection.
        tokenStream = new TokenStream("dummy", new RegularEscapeUtil());
        replaceOptionEscapeUtilWithMock();
        // Force pattern to null and patternLength to 1 so the if‑condition passes.
        Field patternField = TokenStream.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(tokenStream, null);
        Field lengthField = TokenStream.class.getDeclaredField("patternLength");
        lengthField.setAccessible(true);
        lengthField.setInt(tokenStream, 1);
        // Ensure pointer is 0
        setPointer(0);
        StringBuffer buf = new StringBuffer("xyz");
        assertThrows(NullPointerException.class, () -> tokenStream.optionEscape("%", buf), "Null pattern should cause NPE on charAt");
    }

    @Test
    void optionEscapeWhenDelegateThrowsRuntimeExceptionIsPropagated() throws Exception {
        // Mock throws IllegalStateException
        doThrow(new IllegalStateException("delegate failure")).when(mockEscapeUtil).escape(anyString(), any(StringBuffer.class), anyChar(), anyInt());
        StringBuffer buf = new StringBuffer("buf");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> tokenStream.optionEscape("%$", buf), "Delegate runtime exception must propagate");
        assertEquals("delegate failure", ex.getMessage());
    }
}

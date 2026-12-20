package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TokenStream_escape_Test {

    @Mock
    IEscapeUtil // mocked collaborator
    mockEscapeUtil;

    // instance under test
    TokenStream tokenStream;

    /**
     * Common test data
     */
    static final String ESCAPE_CHARS = "%{}";

    // three characters, enough for tests
    static final String PATTERN = "xyz";

    @BeforeEach
    void setupBeforeEach() {
        // Create a TokenStream that uses the mocked IEscapeUtil.
        tokenStream = new TokenStream(PATTERN, mockEscapeUtil);
        // Ensure the pointer starts at the beginning (default constructor does this).
        tokenStream.pointer = 0;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions so each test starts clean.
        reset(mockEscapeUtil);
    }

    /**
     * Verify that when the pointer is within the pattern, {@code escape}
     * reads the next character, advances the pointer, and forwards the call
     * to {@link IEscapeUtil#escape(String, StringBuffer, char, int)} with the
     * expected arguments.
     */
    @Test
    void escape_delegatesWhenPointerInsidePattern() {
        // Arrange
        StringBuffer buf = new StringBuffer();
        // Act: invoke the package‑private method.
        tokenStream.escape(ESCAPE_CHARS, buf);
        // Assert: the pointer should have moved forward by one.
        Assertions.assertEquals(1, tokenStream.pointer, "pointer must be incremented after reading one character");
        // The mock should have received exactly one call with the correct parameters.
        // The character read from the pattern is the first one: 'x'.
        verify(mockEscapeUtil, times(1)).escape(eq(ESCAPE_CHARS), eq(buf), eq('x'), eq(1));
        // No further interactions.
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    /**
     * Verify that when the pointer is already at the end of the pattern,
     * {@code escape} does nothing – it must not call the {@link IEscapeUtil}
     * and must leave the pointer unchanged.
     */
    @Test
    void escape_noActionWhenPointerAtEnd() {
        // Arrange: move the pointer to the end of the pattern.
        // patternLength == 3 for "xyz"
        tokenStream.pointer = tokenStream.patternLength;
        StringBuffer buf = new StringBuffer();
        // Act
        tokenStream.escape(ESCAPE_CHARS, buf);
        // Assert: pointer stays the same.
        Assertions.assertEquals(tokenStream.patternLength, tokenStream.pointer, "pointer must remain unchanged when at end of pattern");
        // The mock must not be invoked.
        verifyNoInteractions(mockEscapeUtil);
    }

    /**
     * Verify that successive calls to {@code escape} correctly advance the
     * pointer and forward the appropriate character each time.
     */
    @Test
    void escape_multipleCallsAdvancePointerCorrectly() {
        // Arrange
        StringBuffer buf = new StringBuffer();
        // First call – should process 'x' (pointer becomes 1)
        tokenStream.escape(ESCAPE_CHARS, buf);
        verify(mockEscapeUtil).escape(eq(ESCAPE_CHARS), eq(buf), eq('x'), eq(1));
        Assertions.assertEquals(1, tokenStream.pointer);
        // Reset mock to capture the second call independently.
        reset(mockEscapeUtil);
        // Second call – should process 'y' (pointer becomes 2)
        tokenStream.escape(ESCAPE_CHARS, buf);
        verify(mockEscapeUtil).escape(eq(ESCAPE_CHARS), eq(buf), eq('y'), eq(2));
        Assertions.assertEquals(2, tokenStream.pointer);
    }

    /**
     * Verify that a {@code null} {@code escapeChars} argument propagates a
     * {@link NullPointerException}. The mock is configured to throw the exception
     * when it receives a {@code null} first argument.
     */
    @Test
    void escape_throwsNPEWhenEscapeCharsIsNull() {
        // Arrange
        StringBuffer buf = new StringBuffer();
        // Configure the mock to throw NPE when escapeChars is null.
        doThrow(new NullPointerException("escapeChars is null")).when(mockEscapeUtil).escape(isNull(), any(StringBuffer.class), anyChar(), anyInt());
        // Act & Assert
        Assertions.assertThrows(NullPointerException.class, () -> tokenStream.escape(null, buf), "escape should propagate NullPointerException when escapeChars is null");
        // Verify that the mock was indeed invoked with a null first argument.
        verify(mockEscapeUtil, times(1)).escape(isNull(), eq(buf), anyChar(), anyInt());
        // No further interactions.
        verifyNoMoreInteractions(mockEscapeUtil);
    }
}
package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TokenStream_escape_Test {

    // The mock escape util that will be injected into the TokenStream
    @Mock
    IEscapeUtil mockEscapeUtil;

    // The TokenStream instance under test
    TokenStream tokenStream;

    // A reusable buffer for the escape calls
    StringBuffer buf;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh buffer before each test
        buf = new StringBuffer();
        // Create a TokenStream with a simple one‑character pattern.
        // The constructor that accepts an IEscapeUtil is used so we can inject the mock.
        tokenStream = new TokenStream("X", mockEscapeUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests
        reset(mockEscapeUtil);
    }

    /**
     * Parameter provider for the normal‑operation test.
     *
     * @return a stream of arguments: escapeChars, initial buffer content,
     *         expected next character and expected pointer after the call.
     */
    static Stream<Arguments> pointerWithinPatternProvider() {
        return Stream.of(// pattern = "abc", pointer starts at 0, next char = 'a'
        Arguments.of("abc", "%", "initial", 'a', 1, "initialescaped"));
    }

    /**
     * Verify that {@code escape} reads the next character from the pattern,
     * increments the pointer and delegates to {@link IEscapeUtil#escape}.
     */
    @Test
    void escape_delegatesToEscapeUtil_whenPointerWithinPattern() {
        // GIVEN
        String escapeChars = "%()";
        // WHEN
        tokenStream.escape(escapeChars, buf);
        // THEN
        // The pointer should have been incremented from 0 to 1
        assertEquals(1, tokenStream.pointer, "pointer should be advanced after reading a character");
        // The mock should have received exactly one call with the expected arguments
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), same(buf), eq('X'), eq(1));
    }

    /**
     * Verify that when the pointer is already at the end of the pattern,
     * {@code escape} does nothing (no delegation to the escape util).
     */
    @Test
    void escape_noOpWhenPointerAtOrBeyondPatternLength() {
        // GIVEN
        String escapeChars = "%{}";
        // Move the pointer to the end of the pattern manually.
        // patternLength == 1 for pattern "X"
        tokenStream.pointer = tokenStream.patternLength;
        // WHEN
        tokenStream.escape(escapeChars, buf);
        // THEN
        // The pointer should remain unchanged
        assertEquals(tokenStream.patternLength, tokenStream.pointer, "pointer should stay at pattern length when no characters are left");
        // The escape util should never be invoked
        verifyNoInteractions(mockEscapeUtil);
    }

    /**
     * Verify that successive calls stop delegating once the pattern is exhausted.
     */
    @Test
    void escape_multipleCallsStopsWhenPatternExhausted() {
        // GIVEN
        String escapeChars = "%()";
        // First call – should delegate
        tokenStream.escape(escapeChars, buf);
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), same(buf), eq('X'), eq(1));
        // Reset interaction history to focus on the second call
        reset(mockEscapeUtil);
        // Second call – pointer is now at the end, so no delegation expected
        tokenStream.escape(escapeChars, buf);
        verifyNoInteractions(mockEscapeUtil);
    }

    /**
     * When the internal pointer is less than {@code patternLength},
     * {@code escape} must read the character at the current position,
     * increment the pointer and delegate to {@link IEscapeUtil#escape}.
     *
     * The mock is configured to append a marker to the buffer so we can also
     * verify that the buffer is passed through correctly.
     */
    @ParameterizedTest
    @MethodSource("pointerWithinPatternProvider")
    void escape_delegatesCorrectly_whenPointerLessThanPatternLength(String pattern, String escapeChars, String initialBufContent, char expectedNextChar, int expectedPointerAfterCall, String expectedBufAfterMock) {
        // GIVEN – a TokenStream with a multi‑character pattern
        tokenStream = new TokenStream(pattern, mockEscapeUtil);
        buf = new StringBuffer(initialBufContent);
        // Stub the mock to modify the buffer (simulating real escape behaviour)
        doAnswer(invocation -> {
            StringBuffer passedBuf = invocation.getArgument(1);
            passedBuf.append("escaped");
            return null;
        }).when(mockEscapeUtil).escape(eq(escapeChars), same(buf), eq(expectedNextChar), eq(expectedPointerAfterCall));
        // WHEN
        tokenStream.escape(escapeChars, buf);
        // THEN – pointer must have advanced exactly once
        assertEquals(expectedPointerAfterCall, tokenStream.pointer, "pointer should be advanced after reading a character");
        // THEN – the mock must have been invoked with the exact arguments
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), same(buf), eq(expectedNextChar), eq(expectedPointerAfterCall));
        // THEN – buffer should contain the modifications performed by the mock
        assertEquals(expectedBufAfterMock, buf.toString(), "buffer should be modified by the mock escape util");
    }

    /**
     * When {@code escapeChars} is {@code null}, the call is forwarded to the
     * {@link IEscapeUtil}. The mock is set up to throw a {@link NullPointerException},
     * and the test verifies that the exception propagates.
     *
     * The pointer is still incremented before the exception is thrown, which is
     * asserted as part of the contract.
     */
    @Test
    void escape_throwsNullPointerException_whenEscapeCharsIsNull() {
        // GIVEN – a simple pattern with at least one character
        tokenStream = new TokenStream("a", mockEscapeUtil);
        buf = new StringBuffer("test");
        // Configure the mock to throw NPE when escapeChars is null
        doThrow(new NullPointerException("escapeChars is null")).when(mockEscapeUtil).escape(isNull(), same(buf), anyChar(), anyInt());
        // WHEN / THEN – the NPE should be propagated
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> tokenStream.escape(null, buf), "escape should propagate NullPointerException from the escape util");
        assertEquals("escapeChars is null", thrown.getMessage());
        // The pointer should have been incremented before the exception bubbled up
        assertEquals(1, tokenStream.pointer, "pointer must be advanced even when escapeUtil throws");
    }
}
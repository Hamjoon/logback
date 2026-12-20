package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_escape_Test {

    /**
     * Mocked escape utility used to verify interactions.
     */
    @Mock
    IEscapeUtil mockEscapeUtil;

    /**
     * TokenStream instance used by the OptionTokenizer under test.
     */
    TokenStream tokenStream;

    /**
     * The OptionTokenizer instance whose {@code escape} method we test.
     */
    OptionTokenizer optionTokenizer;

    /**
     * Simple pattern containing a single character – sufficient for the tests.
     */
    private static final String PATTERN = "X";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh TokenStream for each test.
        tokenStream = new TokenStream(PATTERN);
        // Ensure the pointer starts at the beginning (0) – this is the default
        // but we set it explicitly for clarity.
        tokenStream.pointer = 0;
        // Create the OptionTokenizer with the mocked IEscapeUtil.
        optionTokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);
    }

    /**
     * Helper to create a {@link TokenStream} with a given pattern.
     */
    private TokenStream createTokenStream(String pattern) {
        return new TokenStream(pattern);
    }

    /**
     * Provides test data for {@link #escapeWhenPointerWithinBounds(String, String, String, String, int, char, int)}.
     */
    private static Stream<Arguments> provideEscapeWhenPointerWithinBounds() {
        return Stream.of(
                Arguments.of(
                        "Pointer 0 on pattern \"abc\" with escapeChars=\"\\\\\"",
                        "\\",          // escapeChars
                        "",            // initial buffer content
                        "abc",         // pattern
                        0,             // initial pointer
                        'a',           // expected next char
                        1              // expected pointer after call
                ),
                Arguments.of(
                        "Pointer 1 on pattern \"%Z\" with escapeChars=\"%\" and non‑empty buffer",
                        "%",           // escapeChars
                        "%",           // initial buffer content
                        "%Z",          // pattern
                        1,             // initial pointer
                        'Z',           // expected next char
                        2              // expected pointer after call
                )
        );
    }

    /**
     * Verifies that {@code escape} forwards the correct parameters to the
     * {@link IEscapeUtil#escape(String, StringBuffer, char, int)} method when
     * the token stream pointer is inside the pattern bounds.
     */
    @Test
    void testEscapeInvokesEscapeUtilWhenPointerWithinBounds() {
        // Arrange
        String escapeChars = "'";
        StringBuffer buf = new StringBuffer();

        // Act
        optionTokenizer.escape(escapeChars, buf);

        // Assert
        assertEquals(1, tokenStream.pointer, "TokenStream.pointer must advance after escape");
        verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), same(buf), eq('X'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    /**
     * Verifies that {@code escape} does nothing when the token stream pointer
     * is already at or beyond the end of the pattern.
     */
    @Test
    void testEscapeDoesNothingWhenPointerAtEnd() {
        // Arrange
        tokenStream.pointer = PATTERN.length(); // move pointer to end
        String escapeChars = "'";
        StringBuffer buf = new StringBuffer();

        // Act
        optionTokenizer.escape(escapeChars, buf);

        // Assert
        assertEquals(PATTERN.length(), tokenStream.pointer, "TokenStream.pointer must stay at the end");
        verifyNoInteractions(mockEscapeUtil);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideEscapeWhenPointerWithinBounds")
    void escapeWhenPointerWithinBounds(String description,
                                       String escapeChars,
                                       String initialBuf,
                                       String pattern,
                                       int initialPointer,
                                       char expectedNextChar,
                                       int expectedPointerAfter) {
        // Arrange
        TokenStream ts = createTokenStream(pattern);
        ts.pointer = initialPointer;
        optionTokenizer = new OptionTokenizer(ts, mockEscapeUtil);
        StringBuffer buf = new StringBuffer(initialBuf);

        // Act
        optionTokenizer.escape(escapeChars, buf);

        // Assert – pointer must have moved forward by one
        assertEquals(expectedPointerAfter, ts.pointer,
                "TokenStream.pointer should be advanced after escape");

        // Verify interaction with the mock escape utility
        verify(mockEscapeUtil, times(1))
                .escape(eq(escapeChars), same(buf), eq(expectedNextChar), eq(expectedPointerAfter));

        verifyNoMoreInteractions(mockEscapeUtil);

        // Buffer content should remain unchanged because the mock does not modify it
        assertEquals(initialBuf, buf.toString(),
                "StringBuffer content must remain unchanged when using a mock");
    }

//     @Test
//     void escapeDoesNothingWhenPointerAtEnd() {
//         // Arrange – pattern length is 1 ("X")
//         TokenStream ts = createTokenStream("X");
//         ts.pointer = ts.patternLength(); // move pointer to the end (helper method)
//         optionTokenizer = new OptionTokenizer(ts, mockEscapeUtil);
//         StringBuffer buf = new StringBuffer();
// 
//         // Act
//         optionTokenizer.escape("'", buf);
// 
//         // Assert – pointer stays unchanged and no interaction with the mock
//         assertEquals(ts.patternLength(), ts.pointer, "TokenStream.pointer must stay at the end");
//         verifyNoInteractions(mockEscapeUtil);
//     }

    @Test
    void escapeWhenTokenStreamNull_throwsNullPointerException() {
        // Arrange – construct OptionTokenizer with a null TokenStream.
        optionTokenizer = new OptionTokenizer(null, mockEscapeUtil);
        StringBuffer buf = new StringBuffer();

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> optionTokenizer.escape("%", buf),
                "Calling escape with a null tokenStream should throw NPE");
    }
}
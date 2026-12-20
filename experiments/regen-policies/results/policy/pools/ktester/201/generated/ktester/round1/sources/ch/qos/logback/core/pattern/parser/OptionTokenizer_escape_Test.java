package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.pattern.*;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_escape_Test {

    private TokenStream tokenStream;

    private OptionTokenizer optionTokenizer;

    @Mock
//     private IEscapeUtil mockEscapeUtil;

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference.
        reset(mockEscapeUtil);
    }

    private static Stream<Arguments> provideCasesWhenPointerLessThanPatternLength() {
        // pattern, initialBuf, escapeChars, startPointer, expectedNextChar, expectedPointerAfter
        return Stream.of(// case 1 – pattern length 3, pointer 0, next char 'a'
        Arguments.of("abc", "initial", "X", 0, 'a', 1), // case 2 – empty pattern, pointer 0, next char undefined (we won't call escape util)
        // we still pass a dummy next‑char and pointer value; the test will verify that
        // the util is *not* called.
        Arguments.of("", "", "YZ", 0, '\0', 1));
    }

    private static Stream<Arguments> provideCasesWhenPointerGreaterOrEqualPatternLength() {
        // pattern, initialBuf, escapeChars, startPointer
        return Stream.of(// case 1 – pointer equals pattern length (3 == 3)
        Arguments.of("def", "data", "abc", 3), // case 2 – pointer greater than pattern length (5 > 3)
        Arguments.of("ghi", "more", "abc", 5));
    }

//     @Test
//     void escapeInvokesEscapeUtilWhenPointerWithinPattern() {
//         // GIVEN – a TokenStream built from the supplied pattern and a pointer
//         tokenStream = new TokenStream(pattern);
//         tokenStream.pointer = startPointer;
//         optionTokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);
//         StringBuffer buf = new StringBuffer(initialBuf);
//         // WHEN
//         optionTokenizer.escape(escapeChars, buf);
//         // THEN – pointer must have moved forward by one character
//         assertEquals(expectedPointerAfter, tokenStream.pointer, "pointer should be incremented to the position after the consumed character");
//         // Verify that the escape util was invoked exactly once with the expected arguments
//         verify(mockEscapeUtil, times(1)).escape(eq(escapeChars), eq(buf), eq(expectedNextChar), eq(expectedPointerAfter));
//         // No further interactions with the mock
//         verifyNoMoreInteractions(mockEscapeUtil);
//     }

//     @Test
//     void escapeDoesNothingWhenPointerAtOrBeyondPatternLength() {
//         // GIVEN – a TokenStream with the supplied pattern and a pointer that is
//         //         at or beyond the end of the pattern.
//         tokenStream = new TokenStream(pattern);
//         tokenStream.pointer = startPointer;
//         optionTokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);
//         StringBuffer buf = new StringBuffer(initialBuf);
//         // WHEN
//         optionTokenizer.escape(escapeChars, buf);
//         // THEN – pointer must stay unchanged
//         assertEquals(startPointer, tokenStream.pointer, "pointer should remain unchanged when it is at or beyond pattern length");
//         // Escape util must not be invoked at all.
//         verifyNoInteractions(mockEscapeUtil);
//     }
}
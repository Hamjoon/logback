package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.util.IEscapeUtil;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_escape_Test {

    /**
     * The token stream used by the {@link OptionTokenizer} under test.
     */
    TokenStream tokenStream;

    /**
     * Mocked {@link IEscapeUtil} to verify interactions.
     */
    @Mock
    IEscapeUtil mockEscapeUtil;

    /**
     * The {@link OptionTokenizer} instance under test.
     */
    OptionTokenizer optionTokenizer;

    /**
     * Simple data holder used by the parameterised test.
     */
    private static final class EscapeCase {

        private final String escapeChars;

        private final StringBuffer buf;

        private final String pattern;

        private final int patternLength;

        private final int initialPointer;

        private final char expectedNextChar;

        private final int expectedPointerAfter;

        private final String mockAppend;

        EscapeCase(String escapeChars, StringBuffer buf, String pattern, int patternLength, int initialPointer, char expectedNextChar, int expectedPointerAfter, String mockAppend) {
            this.escapeChars = escapeChars;
            this.buf = buf;
            this.pattern = pattern;
            this.patternLength = patternLength;
            this.initialPointer = initialPointer;
            this.expectedNextChar = expectedNextChar;
            this.expectedPointerAfter = expectedPointerAfter;
            this.mockAppend = mockAppend;
        }

        String escapeChars() {
            return escapeChars;
        }

        StringBuffer buf() {
            return buf;
        }

        String pattern() {
            return pattern;
        }

        int patternLength() {
            return patternLength;
        }

        int initialPointer() {
            return initialPointer;
        }

        char expectedNextChar() {
            return expectedNextChar;
        }

        int expectedPointerAfter() {
            return expectedPointerAfter;
        }

        String mockAppend() {
            return mockAppend;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a TokenStream with a simple pattern; the concrete
        // EscapeUtil implementation is irrelevant because we replace it
        // with a mock.
        tokenStream = new TokenStream("Z");
        tokenStream.pointer = 0;
        optionTokenizer = new OptionTokenizer(tokenStream, mockEscapeUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(mockEscapeUtil);
    }

    /**
     * Provides the arguments for the pointer‑within‑bounds tests.
     */
    private static Stream<EscapeCase> withinBoundsCases() {
        return Stream.of(// regular case – non‑empty escapeChars
        new EscapeCase("\\", new StringBuffer("init"), "xa?", 3, 1, 'a', 2, "X"), // empty escapeChars
        new EscapeCase("", new StringBuffer("bar"), "cde", 3, 0, 'c', 1, "Y"), // null escapeChars
        new EscapeCase(null, new StringBuffer("z"), "pq", 2, 0, 'p', 1, "Z"));
    }

    /**
     * Helper that uses reflection to set a (possibly final) field.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that {@code escape} reads the next character, advances the pointer,
     * and delegates to {@link IEscapeUtil#escape(String, StringBuffer, char, int)}.
     */
    @Test
    void escape_WhenPointerWithinPattern_DelegatesToEscapeUtil() {
        // Arrange
        StringBuffer buf = new StringBuffer("initial");
        assertEquals(0, tokenStream.pointer);
        assertEquals(1, tokenStream.patternLength);
        // Act
        optionTokenizer.escape("'", buf);
        // Assert
        assertEquals(1, tokenStream.pointer, "pointer should be advanced by one");
        verify(mockEscapeUtil, times(1)).escape(eq("'"), same(buf), eq('Z'), eq(1));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    /**
     * Verifies that {@code escape} does nothing when the pointer is already at
     * the end of the pattern.
     */
    @Test
    void escape_WhenPointerAtEnd_DoesNothing() {
        // Arrange
        tokenStream.pointer = tokenStream.patternLength;
        StringBuffer buf = new StringBuffer("unchanged");
        // Act
        optionTokenizer.escape("'", buf);
        // Assert
        assertEquals(tokenStream.patternLength, tokenStream.pointer, "pointer should stay at the end of the pattern");
        verifyNoInteractions(mockEscapeUtil);
    }

    /**
     * Parameterised test that covers the three “pointer within bounds” cases
     * defined in the JSON spec (regular, empty and null {@code escapeChars}).
     * The mock {@code escapeUtil} appends a predefined character to the buffer
     * so we can also assert the side‑effect on the {@code StringBuffer}.
     */
    @ParameterizedTest
    @MethodSource("withinBoundsCases")
    void escape_whenPointerWithinBounds_callsEscapeUtil(EscapeCase tc) {
        // Arrange
        tokenStream.pointer = tc.initialPointer();
        setField(optionTokenizer, "pattern", tc.pattern());
        setField(optionTokenizer, "patternLength", tc.patternLength());
        // Capture the original buffer content before the call.
        String originalBufferContent = tc.buf().toString();
        // Mock behaviour: append the supplied character to the buffer.
        doAnswer(invocation -> {
            StringBuffer sb = invocation.getArgument(1);
            sb.append(tc.mockAppend());
            return null;
        }).when(mockEscapeUtil).escape(any(), any(), anyChar(), anyInt());
        // Act
        optionTokenizer.escape(tc.escapeChars(), tc.buf());
        // Assert pointer movement
        assertEquals(tc.expectedPointerAfter(), tokenStream.pointer, "pointer should be incremented correctly");
        // Assert buffer mutation (original content + the mock‑appended character)
        assertEquals(originalBufferContent + tc.mockAppend(), tc.buf().toString(), "buffer should contain the mock‑appended character");
        // Verify the exact arguments passed to the mock
        verify(mockEscapeUtil, times(1)).escape(eq(tc.escapeChars()), same(tc.buf()), eq(tc.expectedNextChar()), eq(tc.expectedPointerAfter()));
        verifyNoMoreInteractions(mockEscapeUtil);
    }

    /**
     * Verifies that {@code escape} does nothing when the pointer is beyond the
     * pattern length.
     */
    @Test
    void escape_WhenPointerGreaterThanPatternLength_DoesNothing() {
        // Arrange
        tokenStream.pointer = 5;
        setField(optionTokenizer, "pattern", "abc");
        setField(optionTokenizer, "patternLength", 3);
        StringBuffer buf = new StringBuffer();
        // Act
        optionTokenizer.escape("", buf);
        // Assert
        assertEquals(5, tokenStream.pointer, "pointer should remain unchanged");
        assertEquals("", buf.toString(), "buffer must stay empty");
        verifyNoInteractions(mockEscapeUtil);
    }

    /**
     * When {@code tokenStream} is {@code null} the method should throw a
     * {@link NullPointerException} before any other processing.
     */
    @Test
    void escape_whenTokenStreamIsNull_throwsNullPointerException() {
        // Arrange
        setField(optionTokenizer, "tokenStream", null);
        StringBuffer buf = new StringBuffer("test");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> optionTokenizer.escape("\\", buf));
    }

    /**
     * When {@code pattern} is {@code null} but {@code patternLength} is
     * positive, accessing {@code pattern.charAt} must throw a
     * {@link NullPointerException}.
     */
    @Test
    void escape_whenPatternIsNull_throwsNullPointerException() {
        // Arrange
        setField(optionTokenizer, "pattern", null);
        setField(optionTokenizer, "patternLength", 1);
        tokenStream.pointer = 0;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> optionTokenizer.escape("", new StringBuffer("abc")));
    }

    /**
     * When {@code escapeUtil} is {@code null} the delegate call should raise a
     * {@link NullPointerException}.
     */
    @Test
    void escape_whenEscapeUtilIsNull_throwsNullPointerException() {
        // Arrange
        setField(optionTokenizer, "escapeUtil", null);
        setField(optionTokenizer, "pattern", "x");
        setField(optionTokenizer, "patternLength", 1);
        tokenStream.pointer = 0;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> optionTokenizer.escape("%", new StringBuffer("xyz")));
    }

    /**
     * Passing a {@code null} buffer should result in a {@link NullPointerException}
     * from the mocked {@code escapeUtil}.
     */
    @Test
    void escape_whenBufIsNull_throwsNullPointerException() {
        // Arrange
        setField(optionTokenizer, "pattern", "a");
        setField(optionTokenizer, "patternLength", 1);
        tokenStream.pointer = 0;
        // Mock to throw NPE when buffer argument is null.
        doThrow(new NullPointerException()).when(mockEscapeUtil).escape(any(), isNull(), anyChar(), anyInt());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> optionTokenizer.escape("*", null));
    }

    /**
     * A negative pointer passes the guard condition and triggers
     * {@link String#indexOutOfBoundsException} from {@code pattern.charAt}.
     */
    @Test
    void escape_whenPointerNegative_throwsStringIndexOutOfBoundsException() {
        // Arrange
        tokenStream.pointer = -1;
        setField(optionTokenizer, "pattern", "neg");
        setField(optionTokenizer, "patternLength", 3);
        // Act & Assert
        assertThrows(StringIndexOutOfBoundsException.class, () -> optionTokenizer.escape("-", new StringBuffer("neg")));
    }
}

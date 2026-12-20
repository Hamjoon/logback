package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EchoLayout_doLayout_Test {

    private EchoLayout<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        layout = new EchoLayout<>();
    }

    /**
     * Supplies the test data for {@link #doLayout_returnsEventStringPlusLineSeparator(Object, String)}.
     */
    private static Stream<Arguments> provideEventsForDoLayout() {
        // Helper objects used in several test cases
        Object customToString = new Object() {

            @Override
            public String toString() {
                return "CustomObject";
            }
        };
        Object toStringThrows = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("toString failure");
            }
        };
        Date epochDate = Date.from(Instant.EPOCH);
        List<String> list = List.of("a", "b");
        return Stream.of(// Simple String
        Arguments.of("Hello World", "Hello World" + CoreConstants.LINE_SEPARATOR), // Integer (non‑String) – relies on Integer.toString()
        Arguments.of(12345, "12345" + CoreConstants.LINE_SEPARATOR), // Object with overridden toString()
        Arguments.of(customToString, "CustomObject" + CoreConstants.LINE_SEPARATOR), // Null event – Java string concatenation yields the literal "null"
        Arguments.of(null, "null" + CoreConstants.LINE_SEPARATOR), // Empty string
        Arguments.of("", "" + CoreConstants.LINE_SEPARATOR), // String containing internal newline characters
        Arguments.of("Line1\nLine2", "Line1\nLine2" + CoreConstants.LINE_SEPARATOR), // Boolean true
        Arguments.of(true, "true" + CoreConstants.LINE_SEPARATOR), // Boolean false
        Arguments.of(false, "false" + CoreConstants.LINE_SEPARATOR), // Double value
        Arguments.of(3.1415, "3.1415" + CoreConstants.LINE_SEPARATOR), // StringBuilder – its toString() returns the built string
        Arguments.of(new StringBuilder("SB"), "SB" + CoreConstants.LINE_SEPARATOR), // java.util.Date – uses Date.toString()
        Arguments.of(epochDate, epochDate.toString() + CoreConstants.LINE_SEPARATOR), // Character literal
        Arguments.of('c', "c" + CoreConstants.LINE_SEPARATOR), // List – List.toString() produces a bracketed representation
        Arguments.of(list, list.toString() + CoreConstants.LINE_SEPARATOR), // String with leading/trailing whitespace
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   " + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    void doLayout_returnsEventPlusLineSeparator_forNonNullEvent() {
        // given
        String event = "sample message";
        // when
        String result = layout.doLayout(event);
        // then
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, result);
    }

    @Test
    void doLayout_returnsStringNullPlusLineSeparator_forNullEvent() {
        // given
        Object event = null;
        // when
        String result = layout.doLayout(event);
        // then
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, result);
    }

    /**
     * Parameterized test that verifies normal behaviour of {@code doLayout}
     * for a variety of event objects, including {@code null}.
     *
     * The expected result is always the string representation of the event
     * (or the literal "null" when the event itself is {@code null}) followed
     * by {@link CoreConstants#LINE_SEPARATOR}.
     */
    @ParameterizedTest(name = "{index}: doLayout({0}) => \"{1}\"")
    @MethodSource("provideEventsForDoLayout")
    void doLayout_returnsEventStringPlusLineSeparator(Object event, String expected) {
        // when
        String result = layout.doLayout(event);
        // then
        assertEquals(expected, result);
    }

    /**
     * Verifies that {@code doLayout} does **not** swallow exceptions thrown by
     * {@code event.toString()}. The original {@link IllegalStateException}
     * should propagate unchanged.
     */
    @Test
    void doLayout_propagatesExceptionFromEventToString() {
        // given – an object whose toString() deliberately throws
        Object event = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("toString failure");
            }
        };
        // when / then – the exception is expected to bubble up
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> layout.doLayout(event));
        assertEquals("toString failure", thrown.getMessage());
    }
}

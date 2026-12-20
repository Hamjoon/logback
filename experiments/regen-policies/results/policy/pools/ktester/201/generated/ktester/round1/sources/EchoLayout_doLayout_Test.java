package ch.qos.logback.core.layout;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EchoLayout_doLayout_Test {

    /**
     * Instance under test.
     */
    private EchoLayout<Object> layout;

    /**
     * Simple object with a custom {@code toString()} implementation.
     */
    private static final class CustomObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws the supplied {@link Throwable}.
     * Used to verify that {@code EchoLayout#doLayout} does not swallow exceptions.
     */
    private static final class ThrowingObject {

        private final Throwable toThrow;

        ThrowingObject(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String toString() {
            // The compiler forces us to wrap checked exceptions; we re‑throw as unchecked.
            if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            } else if (toThrow instanceof Error) {
                throw (Error) toThrow;
            } else if (toThrow instanceof NullPointerException) {
                throw (NullPointerException) toThrow;
            } else {
                // Wrap any other throwable in a RuntimeException.
                throw new RuntimeException(toThrow);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh layout for each test to avoid state leakage.
        layout = new EchoLayout<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    private static Stream<Arguments> provideNormalEvents() {
        return Stream.of(// Basic functionality
        Arguments.of("sample text", "sample text" + CoreConstants.LINE_SEPARATOR), Arguments.of(123, "123" + CoreConstants.LINE_SEPARATOR), Arguments.of(null, "null" + CoreConstants.LINE_SEPARATOR), Arguments.of(new CustomObject(), "CustomObject" + CoreConstants.LINE_SEPARATOR), // Edge case – empty string
        Arguments.of("", "" + CoreConstants.LINE_SEPARATOR));
    }

    private static Stream<Arguments> provideThrowingEvents() {
        return Stream.of(Arguments.of(new ThrowingObject(new RuntimeException("toString failure")), RuntimeException.class), Arguments.of(new ThrowingObject(new NullPointerException("toString NPE")), NullPointerException.class), Arguments.of(new ThrowingObject(new Error("toString error")), Error.class));
    }

    @Test
    void doLayout_returnsStringEventWithLineSeparator() {
        // given
        String event = "sample event";
        // when
        String result = layout.doLayout(event);
        // then
        assertEquals(event + CoreConstants.LINE_SEPARATOR, result, "doLayout should append the platform line separator to the event string");
    }

    @Test
    void doLayout_handlesNonStringEvent() {
        // given
        // Integer's toString() returns "42"
        Integer event = 42;
        // when
        String result = layout.doLayout(event);
        // then
        assertEquals(event.toString() + CoreConstants.LINE_SEPARATOR, result, "doLayout should use the event's toString() representation");
    }

    @Test
    void doLayout_handlesNullEvent() {
        // given
        Object event = null;
        // when
        String result = layout.doLayout(event);
        // then
        assertEquals("null" + CoreConstants.LINE_SEPARATOR, result, "doLayout should render a null event as the string \"null\" followed by the line separator");
    }

    /**
     * Verifies that {@code doLayout} returns the string representation of the event
     * followed by the Logback line separator for a variety of normal inputs,
     * including an empty string.
     */
    @ParameterizedTest(name = "[{index}] event={0} → expected=\"{1}\"")
    @MethodSource("provideNormalEvents")
    void doLayout_returnsStringRepresentationWithLineSeparator(Object event, String expected) {
        // when
        String result = layout.doLayout(event);
        // then
        assertEquals(expected, result, () -> "Expected layout to append CoreConstants.LINE_SEPARATOR to the event's string representation");
    }

    /**
     * Ensures that unchecked exceptions thrown from {@code event.toString()}
     * are propagated unchanged by {@code doLayout}.
     */
    @ParameterizedTest(name = "[{index}] throws {1}")
    @MethodSource("provideThrowingEvents")
    void doLayout_propagatesExceptionsFromToString(Object event, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> layout.doLayout(event), () -> "doLayout should propagate the exception thrown by event.toString()");
    }
}
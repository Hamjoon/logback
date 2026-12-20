package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_setNext_Test {

    private TestConverter head;
    private TestConverter middle;
    private TestConverter tail;

    /** Simple concrete implementation of {@link Converter} for testing. */
    private static class TestConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /** Another concrete implementation used in parameterised tests. */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        head = new TestConverter();
        middle = new TestConverter();
        tail = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        head = null;
        middle = null;
        tail = null;
    }

    /** Arguments for successful `setNext` calls (including `null`). */
    private static Stream<Arguments> successfulSetNextProvider() {
        return Stream.of(
                Arguments.of(new DummyConverter(), "non‑null DummyConverter"),
                Arguments.of(null, "null")
        );
    }

    /** Arguments for the illegal‑state scenario where `setNext` is called twice. */
    private static Stream<Arguments> illegalStateSetNextProvider() {
        return Stream.of(
                Arguments.of(new DummyConverter(), new DummyConverter(), "non‑null -> non‑null"),
                Arguments.of(new DummyConverter(), null, "non‑null -> null"),
                Arguments.of(null, new DummyConverter(), "null -> non‑null"),
                Arguments.of(null, null, "null -> null")
        );
    }

    @Test
    @DisplayName("setNext should link the next converter when it has not been set yet")
    void setNext_linksSuccessfully() {
        head.setNext(middle);
        assertSame(middle, head.getNext(),
                "The next converter should be the one that was set via setNext()");
    }

    @Test
    @DisplayName("setNext should throw IllegalStateException if next is already set")
    void setNext_throwsWhenAlreadySet() {
        head.setNext(middle);
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> head.setNext(tail),
                "Calling setNext a second time must raise IllegalStateException"
        );
        assertEquals("Next converter has been already set", thrown.getMessage(),
                "Exception message should match the contract");
    }

    @ParameterizedTest(name = "setNext should store ''{1}'' without throwing")
    @MethodSource("successfulSetNextProvider")
    @DisplayName("setNext stores provided value (including null) when not previously set")
    void setNext_successful(Object nextConverter, String description) {
        assertDoesNotThrow(
                () -> head.setNext((Converter<Object>) nextConverter),
                "setNext must not throw for the first assignment, even when argument is null"
        );
        assertSame(nextConverter, head.getNext(),
                "After successful setNext, getNext() should return the same instance (or null)");
    }

    @ParameterizedTest(name = "setNext should throw when called a second time: {2}")
    @MethodSource("illegalStateSetNextProvider")
    @DisplayName("setNext throws IllegalStateException on second invocation regardless of argument")
    void setNext_illegalState(Object first, Object second, String description) {
        head.setNext((Converter<Object>) first);
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> head.setNext((Converter<Object>) second),
                "Second call to setNext must raise IllegalStateException irrespective of argument"
        );
        assertEquals("Next converter has been already set", thrown.getMessage(),
                "Exception message must match the contract");
    }
}
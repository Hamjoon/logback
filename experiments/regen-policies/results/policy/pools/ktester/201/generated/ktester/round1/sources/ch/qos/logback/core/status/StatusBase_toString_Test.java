package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StatusBase_toString_Test {

    /* --------------------------------------------------------------------- */
    private StatusBase createStatus(String level, String message, Object origin, Throwable throwable) {
        switch(level) {
            case "INFO":
                // InfoStatus has a (String message, Object origin) ctor.
                return new InfoStatus(message, origin);
            case "WARN":
                // WarnStatus has a (String message, Object origin) ctor.
                return new WarnStatus(message, origin);
            case "ERROR":
                // ErrorStatus has a (String message, Object origin, Throwable t) ctor.
                return new ErrorStatus(message, origin, throwable);
            default:
                throw new IllegalArgumentException("Unsupported level: " + level);
        }
    }

    private Stream<Arguments> effectiveLevelProvider() {
        return Stream.of(Arguments.of("INFO", "INFO msg"), Arguments.of("WARN", "WARN msg"), Arguments.of("ERROR", "ERROR msg"));
    }

    private Stream<Arguments> originHandlingProvider() {
        return Stream.of(// INFO with non‑null origin
        Arguments.of("INFO", "MyClass", "INFO in MyClass - msg"), // WARN with non‑null origin
        Arguments.of("WARN", "MyClass", "WARN in MyClass - msg"));
    }

    private Stream<Arguments> throwableHandlingProvider() {
        RuntimeException ex = new RuntimeException("boom");
        return Stream.of(Arguments.of("WARN", ex, "WARN msg java.lang.RuntimeException: boom"));
    }

    private Stream<Arguments> originAndThrowableProvider() {
        IllegalStateException ex = new IllegalStateException("bad");
        return Stream.of(Arguments.of("ERROR", "MyClass", ex, "ERROR in MyClass - msg java.lang.IllegalStateException: bad"));
    }

    /**
     * Verify the string representation for an INFO level status without an
     * origin and without a throwable.
     */
    @Test
    void toString_infoLevel_withoutOrigin_withoutThrowable() {
        // given
        InfoStatus status = new InfoStatus("simple message", null);
        // when
        String result = status.toString();
        // then
        assertEquals("INFO simple message", result);
    }

    /**
     * Verify the string representation for a WARN level status that has an
     * origin object but no throwable.
     */
    @Test
    void toString_warnLevel_withOrigin_withoutThrowable() {
        // given
        Object origin = "myOriginObject";
        WarnStatus status = new WarnStatus("warning occurred", origin);
        // when
        String result = status.toString();
        // then
        assertEquals("WARN in myOriginObject - warning occurred", result);
    }

    /**
     * Verify the string representation for an ERROR level status that carries a
     * throwable.
     */
    @Test
    void toString_errorLevel_withoutOrigin_withThrowable() {
        // given
        RuntimeException ex = new RuntimeException("boom");
        ErrorStatus status = new ErrorStatus("something failed", null, ex);
        // when
        String result = status.toString();
        // then
        // The throwable's {@code toString()} is appended after a space.
        assertEquals("ERROR something failed java.lang.RuntimeException: boom", result);
    }

    /**
     * Verify that when both an origin and a throwable are present, the string
     * contains both pieces of information in the correct order.
     */
    @Test
    void toString_errorLevel_withOrigin_withThrowable() {
        // given
        Object origin = new Object() {

            @Override
            public String toString() {
                return "originObject";
            }
        };
        IllegalStateException ex = new IllegalStateException("illegal state");
        ErrorStatus status = new ErrorStatus("critical failure", origin, ex);
        // when
        String result = status.toString();
        // then
        assertEquals("ERROR in originObject - critical failure java.lang.IllegalStateException: illegal state", result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] level={0} → expected=''{1}''")
    @MethodSource("effectiveLevelProvider")
    @DisplayName("toString - effective level handling")
    void toString_effectiveLevel(String level, String expected) {
        // given – message is fixed, origin & throwable are null
        StatusBase status = createStatus(level, "msg", null, null);
        // when
        String result = status.toString();
        // then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] level={0}, origin={1} → expected=''{2}''")
    @MethodSource("originHandlingProvider")
    @DisplayName("toString - origin handling")
    void toString_originHandling(String level, Object origin, String expected) {
        // given – message is fixed, no throwable
        StatusBase status = createStatus(level, "msg", origin, null);
        // when
        String result = status.toString();
        // then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] level={0}, throwable={1} → expected=''{2}''")
    @MethodSource("throwableHandlingProvider")
    @DisplayName("toString - throwable handling")
    void toString_throwableHandling(String level, Throwable throwable, String expected) {
        // given – origin is null, message is fixed
        StatusBase status = createStatus(level, "msg", null, throwable);
        // when
        String result = status.toString();
        // then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] level={0}, origin={1}, throwable={2} → expected=''{3}''")
    @MethodSource("originAndThrowableProvider")
    @DisplayName("toString - origin and throwable combined")
    void toString_originAndThrowable(String level, Object origin, Throwable throwable, String expected) {
        // given – message is fixed
        StatusBase status = createStatus(level, "msg", origin, throwable);
        // when
        String result = status.toString();
        // then
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString - null message handling")
    void toString_nullMessage() {
        // given – message is null, level INFO, no origin, no throwable
        StatusBase status = new InfoStatus(null, null);
        // when
        String result = status.toString();
        // then – StringBuilder appends literal "null"
        assertEquals("INFO null", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString - empty origin handling")
    void toString_emptyOrigin() {
        // given – empty string as origin, level WARN
        StatusBase status = new WarnStatus("msg", "");
        // when
        String result = status.toString();
        // then – the "in  -" fragment is still present (two spaces after 'in')
        assertEquals("WARN in  - msg", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString - origin toString exception")
    void toString_originToStringThrows() {
        // given – an origin whose toString() throws RuntimeException
        Object badOrigin = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("origin failure");
            }
        };
        StatusBase status = new InfoStatus("msg", badOrigin);
        // when / then – the exception should propagate out of StatusBase.toString()
        RuntimeException thrown = assertThrows(RuntimeException.class, status::toString);
        assertEquals("origin failure", thrown.getMessage());
    }
}

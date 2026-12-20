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
class StatusBase_toString_Test {

    // -------------------------------------------------------------------------
    private static class SimpleStatus extends StatusBase {

        SimpleStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        SimpleStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }
        // The abstract methods from Status are already implemented in StatusBase,
        // so no additional implementation is required here.
    }

    private static Stream<Arguments> infoLevelProvider() {
        return Stream.of(// INFO, no origin, no throwable
        Arguments.of("INFO level with no origin and no throwable – only the level and message should appear.", Status.INFO, "Simple message", null, null, "INFO Simple message"), // INFO, with origin, no throwable
        Arguments.of("INFO level with an origin but no throwable – the origin should be prefixed with \"in\" and a hyphen.", Status.INFO, "Simple message", "MyOriginObject", null, "INFO in MyOriginObject - Simple message"), // INFO, no origin, with throwable
        Arguments.of("INFO level with a throwable but no origin – the throwable's toString() should be appended after the message.", Status.INFO, "Simple message", null, new RuntimeException("boom"), "INFO Simple message java.lang.RuntimeException: boom"), // INFO, with origin and throwable
        Arguments.of("INFO level with both origin and throwable – all parts must appear in the correct order.", Status.INFO, "Simple message", "MyOriginObject", new RuntimeException("boom"), "INFO in MyOriginObject - Simple message java.lang.RuntimeException: boom"));
    }

    private static Stream<Arguments> warnLevelProvider() {
        return Stream.of(Arguments.of("WARN level with no origin and no throwable.", Status.WARN, "Warning issued", null, null, "WARN Warning issued"), Arguments.of("WARN level with an origin but no throwable.", Status.WARN, "Warning issued", "ConfigLoader", null, "WARN in ConfigLoader - Warning issued"), Arguments.of("WARN level with a throwable but no origin.", Status.WARN, "Warning issued", null, new IllegalStateException("illegal state"), "WARN Warning issued java.lang.IllegalStateException: illegal state"), Arguments.of("WARN level with both origin and throwable.", Status.WARN, "Warning issued", "ConfigLoader", new IllegalStateException("illegal state"), "WARN in ConfigLoader - Warning issued java.lang.IllegalStateException: illegal state"));
    }

    private static Stream<Arguments> errorLevelProvider() {
        return Stream.of(Arguments.of("ERROR level with no origin and no throwable.", Status.ERROR, "Fatal error", null, null, "ERROR Fatal error"), Arguments.of("ERROR level with an origin but no throwable.", Status.ERROR, "Fatal error", "DatabaseConnector", null, "ERROR in DatabaseConnector - Fatal error"), Arguments.of("ERROR level with a throwable but no origin.", Status.ERROR, "Fatal error", null, new OutOfMemoryError("Java heap space"), "ERROR Fatal error java.lang.OutOfMemoryError: Java heap space"), Arguments.of("ERROR level with both origin and throwable.", Status.ERROR, "Fatal error", "DatabaseConnector", new OutOfMemoryError("Java heap space"), "ERROR in DatabaseConnector - Fatal error java.lang.OutOfMemoryError: Java heap space"));
    }

    private static Stream<Arguments> effectiveLevelProvider() {
        return Stream.of(Arguments.of("The underlying status reports level INFO, but getEffectiveLevel() is overridden to return WARN. toString() must use the effective level, not the stored level.", Status.INFO, "Override test", null, null, Status.WARN, "WARN Override test"), Arguments.of("Even though the stored level is ERROR, the overridden getEffectiveLevel() returns INFO, so the string must start with INFO while still including origin and throwable.", Status.ERROR, "Full override", "OriginObj", new Exception("boom"), Status.INFO, "INFO in OriginObj - Full override java.lang.Exception: boom"));
    }

    private static Stream<Arguments> nullOrEmptyMessageProvider() {
        return Stream.of(// null message
        Arguments.of("When the message field is null, StringBuilder appends the literal \"null\".", Status.INFO, null, null, null, "INFO null"), // empty message
        Arguments.of("An empty message results in a trailing space after the level (\"WARN \") because the code always appends a space before the message.", Status.WARN, "", null, null, "WARN "));
    }

    @Test
    void toString_whenLevelInfo_noOrigin_noThrowable() {
        // GIVEN
        // origin = null
        InfoStatus status = new InfoStatus("testing", null);
        // WHEN
        String result = status.toString();
        // THEN
        assertEquals("INFO testing", result, "toString should contain level INFO and the message when no origin or throwable is present");
    }

    @Test
    void toString_whenLevelWarn_withOrigin_noThrowable() {
        // GIVEN
        // any non‑null object
        Object origin = this;
        WarnStatus status = new WarnStatus("warning", origin);
        // WHEN
        String result = status.toString();
        // THEN
        String expected = "WARN in " + origin + " - warning";
        assertEquals(expected, result, "toString should include the origin when it is not null");
    }

    @Test
    void toString_whenLevelError_noOrigin_withThrowable() {
        // GIVEN
        RuntimeException ex = new RuntimeException("boom");
        ErrorStatus status = new ErrorStatus("error", null);
        // Use reflection to inject the throwable because the public constructor does not expose it.
        // Since we are in the same package we can use the package‑private constructor.
        SimpleStatus statusWithThrowable = new SimpleStatus(Status.ERROR, "error", null, ex);
        // WHEN
        String result = statusWithThrowable.toString();
        // THEN
        String expected = "ERROR error " + ex;
        assertEquals(expected, result, "toString should append the throwable's toString when present");
    }

    @Test
    void toString_whenAllComponentsPresent() {
        // GIVEN
        Object origin = this;
        IllegalStateException ex = new IllegalStateException("bad state");
        SimpleStatus status = new SimpleStatus(Status.WARN, "something went wrong", origin, ex);
        // WHEN
        String result = status.toString();
        // THEN
        String expected = "WARN in " + origin + " - something went wrong " + ex;
        assertEquals(expected, result, "toString should combine level, origin, message and throwable correctly");
    }

    // -------------------- Level INFO --------------------
    @ParameterizedTest(name = "[INFO] {index}: {0}")
    @MethodSource("infoLevelProvider")
    void toString_LevelInfo(String description, int level, String message, Object origin, Throwable throwable, String expected) {
        SimpleStatus status = new SimpleStatus(level, message, origin, throwable);
        assertEquals(expected, status.toString(), description);
    }

    // -------------------- Level WARN --------------------
    @ParameterizedTest(name = "[WARN] {index}: {0}")
    @MethodSource("warnLevelProvider")
    void toString_LevelWarn(String description, int level, String message, Object origin, Throwable throwable, String expected) {
        SimpleStatus status = new SimpleStatus(level, message, origin, throwable);
        assertEquals(expected, status.toString(), description);
    }

    // -------------------- Level ERROR --------------------
    @ParameterizedTest(name = "[ERROR] {index}: {0}")
    @MethodSource("errorLevelProvider")
    void toString_LevelError(String description, int level, String message, Object origin, Throwable throwable, String expected) {
        SimpleStatus status = new SimpleStatus(level, message, origin, throwable);
        assertEquals(expected, status.toString(), description);
    }

    // -------------------- Effective Level Override --------------------
    @ParameterizedTest(name = "[Effective Override] {index}: {0}")
    @MethodSource("effectiveLevelProvider")
    void toString_EffectiveLevelOverride(String description, int storedLevel, String message, Object origin, Throwable throwable, int effectiveLevel, String expected) {
        // Anonymous subclass that overrides getEffectiveLevel()
        StatusBase status = new SimpleStatus(storedLevel, message, origin, throwable) {

            @Override
            public synchronized int getEffectiveLevel() {
                return effectiveLevel;
            }
        };
        assertEquals(expected, status.toString(), description);
    }

    // -------------------- Null or Empty Message --------------------
    @ParameterizedTest(name = "[Null/Empty Message] {index}: {0}")
    @MethodSource("nullOrEmptyMessageProvider")
    void toString_NullOrEmptyMessage(String description, int level, String message, Object origin, Throwable throwable, String expected) {
        SimpleStatus status = new SimpleStatus(level, message, origin, throwable);
        assertEquals(expected, status.toString(), description);
    }

    // -------------------- Empty Origin String --------------------
    @Test
    void toString_EmptyOriginString() {
        // GIVEN
        SimpleStatus status = new SimpleStatus(Status.ERROR, "Empty origin", "", null);
        // WHEN
        String result = status.toString();
        // THEN
        assertEquals("ERROR in  - Empty origin", result, "An empty string is a non‑null origin, so the formatter adds \" in  -\".");
    }

    // -------------------- Special Characters in Origin --------------------
    @Test
    void toString_SpecialCharactersInOrigin() {
        // GIVEN
        SimpleStatus status = new SimpleStatus(Status.WARN, "Special chars", "Obj#1$%&*", null);
        // WHEN
        String result = status.toString();
        // THEN
        assertEquals("WARN in Obj#1$%&* - Special chars", result, "Origin contains special characters; they must be preserved exactly in the output.");
    }

    // -------------------- Throwable with Custom toString --------------------
    @Test
    void toString_ThrowableWithCustomToString() {
        // GIVEN
        Throwable custom = new Throwable() {

            @Override
            public String toString() {
                return "com.example.CustomThrowable: custom message";
            }
        };
        SimpleStatus status = new SimpleStatus(Status.INFO, "Custom throwable", null, custom);
        // WHEN
        String result = status.toString();
        // THEN
        assertEquals("INFO Custom throwable com.example.CustomThrowable: custom message", result, "A throwable whose toString() returns a custom formatted string should be appended unchanged.");
    }

    // -------------------- Origin toString Exception --------------------
    @Test
    void toString_OriginToStringThrowsException() {
        // GIVEN
        Object faultyOrigin = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("origin failure");
            }
        };
        SimpleStatus status = new SimpleStatus(Status.INFO, "Message", faultyOrigin, null);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, status::toString, "The origin object's toString() throws a RuntimeException; toString() of StatusBase should propagate that exception.");
        assertEquals("origin failure", thrown.getMessage(), "The propagated exception should contain the original message.");
    }
}

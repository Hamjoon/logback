package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class StatusBase_toString_Test {

    /**
     * Supplies all test cases from the JSON specification.
     */
    private static Stream<Arguments> toStringTestCases() {
        // Helper objects used in several cases
        Object customOrigin = new Object() {

            @Override
            public String toString() {
                return "Custom Origin";
            }
        };
        Throwable customThrowable = new RuntimeException("boom") {

            @Override
            public String toString() {
                return "CustomException: boom";
            }
        };
        Object emptyStringOrigin = "";
        Object whitespaceOrigin = " ";
        // -----------------------------------------------------------------
        // Known levels (INFO, WARN, ERROR) – each combination of origin /
        // throwable presence is covered.
        // -----------------------------------------------------------------
        return Stream.of(// INFO
        Arguments.of(Status.INFO, "TestMessage", null, null, "INFO TestMessage"), Arguments.of(Status.INFO, "TestMessage", "MyOrigin", null, "INFO in MyOrigin - TestMessage"), Arguments.of(Status.INFO, "TestMessage", null, new RuntimeException("boom"), "INFO TestMessage java.lang.RuntimeException: boom"), Arguments.of(Status.INFO, "TestMessage", "MyOrigin", new RuntimeException("boom"), "INFO in MyOrigin - TestMessage java.lang.RuntimeException: boom"), // WARN
        Arguments.of(Status.WARN, "TestMessage", null, null, "WARN TestMessage"), Arguments.of(Status.WARN, "TestMessage", "MyOrigin", null, "WARN in MyOrigin - TestMessage"), Arguments.of(Status.WARN, "TestMessage", null, new RuntimeException("boom"), "WARN TestMessage java.lang.RuntimeException: boom"), Arguments.of(Status.WARN, "TestMessage", "MyOrigin", new RuntimeException("boom"), "WARN in MyOrigin - TestMessage java.lang.RuntimeException: boom"), // ERROR
        Arguments.of(Status.ERROR, "TestMessage", null, null, "ERROR TestMessage"), Arguments.of(Status.ERROR, "TestMessage", "MyOrigin", null, "ERROR in MyOrigin - TestMessage"), Arguments.of(Status.ERROR, "TestMessage", null, new RuntimeException("boom"), "ERROR TestMessage java.lang.RuntimeException: boom"), Arguments.of(Status.ERROR, "TestMessage", "MyOrigin", new RuntimeException("boom"), "ERROR in MyOrigin - TestMessage java.lang.RuntimeException: boom"), // -----------------------------------------------------------------
        // Unknown level (not handled by the switch)
        // -----------------------------------------------------------------
        Arguments.of(999, "TestMessage", null, null, "TestMessage"), Arguments.of(999, "TestMessage", "MyOrigin", null, " in MyOrigin - TestMessage"), // -----------------------------------------------------------------
        // Message handling edge cases
        // -----------------------------------------------------------------
        Arguments.of(Status.INFO, null, null, null, "INFO null"), Arguments.of(Status.INFO, "", null, null, "INFO "), // -----------------------------------------------------------------
        // Custom objects with overridden toString()
        // -----------------------------------------------------------------
        Arguments.of(Status.INFO, "TestMessage", customOrigin, null, "INFO in Custom Origin - TestMessage"), Arguments.of(Status.INFO, "TestMessage", null, customThrowable, "INFO TestMessage CustomException: boom"), // Origin as empty string
        Arguments.of(Status.INFO, "TestMessage", emptyStringOrigin, null, "INFO in  - TestMessage"), // Origin as whitespace string
        Arguments.of(Status.INFO, "TestMessage", whitespaceOrigin, null, "INFO in   - TestMessage"), // Both origin and throwable custom objects (WARN level)
        Arguments.of(Status.WARN, "TestMessage", new Object() {

            @Override
            public String toString() {
                return "Orig#1";
            }
        }, new IllegalStateException("bad") {

            @Override
            public String toString() {
                return "BadState: bad";
            }
        }, "WARN in Orig#1 - TestMessage BadState: bad"));
    }

    /**
     * Verify the string representation when level is INFO, without origin and without throwable.
     */
    @Test
    void toStringInfoNoOriginNoThrowable() {
        // InfoStatus extends StatusBase and uses the INFO level (0)
        InfoStatus status = new InfoStatus("simple message", null);
        String result = status.toString();
        assertEquals("INFO simple message", result, "toString() should contain level and message only when origin and throwable are absent");
    }

    /**
     * Verify the string representation when an origin object is supplied.
     */
    @Test
    void toStringInfoWithOrigin() {
        // any non‑null object
        Object origin = this;
        InfoStatus status = new InfoStatus("origin message", origin);
        String result = status.toString();
        assertTrue(result.startsWith("INFO in "), "String should contain the level followed by \" in \" when origin is present");
        assertTrue(result.contains(origin.toString()), "String should contain the origin object's toString() value");
        assertTrue(result.endsWith(" - origin message"), "String should end with \" - <message>\" when origin is present");
    }

    /**
     * Verify the string representation when a throwable is attached.
     */
    @Test
    void toStringErrorWithThrowable() {
        RuntimeException ex = new RuntimeException("boom");
        // Create an anonymous concrete subclass of StatusBase because StatusBase is abstract.
        StatusBase status = new StatusBase(Status.ERROR, "error with throwable", this, ex) {
        };
        String result = status.toString();
        assertTrue(result.startsWith("ERROR"), "String should start with the effective level (ERROR)");
        assertTrue(result.contains("error with throwable"), "Message must be present in the string");
        assertTrue(result.contains(ex.toString()), "Throwable's toString() must be appended");
    }

    /**
     * Verify that WARN level is correctly rendered.
     */
    @Test
    void toStringWarnNoOriginNoThrowable() {
        WarnStatus status = new WarnStatus("warn message", null);
        String result = status.toString();
        assertEquals("WARN warn message", result, "WARN level should be rendered as \"WARN <message>\"");
    }

    /**
     * Verify that the effective level (which may be inherited from children) is used for the
     * textual prefix. The {@link StatusBase#getEffectiveLevel()} method is exercised indirectly
     * via {@code toString()}.
     */
    @Test
    void toStringEffectiveLevelFromChildren() {
        // Parent is INFO, child is ERROR – effective level becomes ERROR.
        InfoStatus parent = new InfoStatus("parent", null);
        ErrorStatus child = new ErrorStatus("child", null);
        // adds child to the parent's list
        parent.add(child);
        String result = parent.toString();
        // The parent itself is INFO, but getEffectiveLevel() will return ERROR because of the child.
        // The toString implementation uses getEffectiveLevel(), so we expect the prefix to be "ERROR".
        assertTrue(result.startsWith("ERROR"), "toString() should use the effective level (ERROR) derived from children");
        assertTrue(result.contains("parent"), "Original message must still be present");
    }

    /**
     * Parameterised test that iterates over all scenarios defined in the JSON
     * test‑case list.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the effective level (int, may be a known constant or an unknown value)</li>
     *   <li>the message (String, may be null or empty)</li>
     *   <li>the origin object (Object, may be null, a String or a custom object)</li>
     *   <li>the throwable (Throwable, may be null or a custom throwable)</li>
     *   <li>the expected result of {@code toString()}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] level={0}, origin={2}, throwable={3}")
    @MethodSource("toStringTestCases")
    void toStringParameterized(int level, String message, Object origin, Throwable throwable, String expected) {
        // Create an anonymous concrete subclass of StatusBase.
        StatusBase status = new StatusBase(level, message, origin, throwable) {

            @Override
            public int getEffectiveLevel() {
                // Force the effective level to the value supplied by the test case.
                return level;
            }
        };
        String actual = status.toString();
        assertEquals(expected, actual);
    }
}

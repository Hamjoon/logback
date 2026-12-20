package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

class TimestampModel_getTimeReference_Test {

    private TimestampModel timestampModel;

    /**
     * Simple DTO for a single input operation.
     */
    private static class Input {

        final String parameter;

        // null is allowed
        final String value;

        Input(String parameter, String value) {
            this.parameter = parameter;
            this.value = value;
        }
    }

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final List<Input> inputs;

        final String expected;

        final String description;

        ArgumentsHolder(List<Input> inputs, String expected, String description) {
            this.inputs = inputs;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection and ensure no
        // accidental reuse between tests.
        timestampModel = null;
    }

    /**
     * Helper to set a field via the public setter (or via reflection for the special case).
     */
    private void applyInput(List<Input> inputs) throws Exception {
        for (Input in : inputs) {
            switch(in.parameter) {
                case "timeReference":
                    timestampModel.setTimeReference(in.value);
                    break;
                case "datePattern":
                    timestampModel.setDatePattern(in.value);
                    break;
                case "scopeStr":
                    timestampModel.setScopeStr(in.value);
                    break;
                case "timeReference_reflection":
                    // Direct field manipulation, bypassing the setter.
                    Field f = TimestampModel.class.getDeclaredField("timeReference");
                    f.setAccessible(true);
                    f.set(timestampModel, in.value);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported parameter: " + in.parameter);
            }
        }
    }

    /**
     * Test data for normal, empty, whitespace, special‑char, Unicode, control‑char cases.
     */
    private static Stream<ArgumentsHolder> simpleStringProvider() {
        return Stream.of(// empty string
        new ArgumentsHolder(List.of(new Input("timeReference", "")), "", "Setting timeReference to an empty string should be reflected unchanged by getTimeReference()."), // whitespace only
        new ArgumentsHolder(List.of(new Input("timeReference", "   ")), "   ", "A string containing only whitespace is a valid value; getTimeReference() should return it unchanged."), // special characters
        new ArgumentsHolder(List.of(new Input("timeReference", "!@#$%^&*()_+|~=`{}[]:\";'<>?,./")), "!@#$%^&*()_+|~=`{}[]:\";'<>?,./", "When timeReference contains special characters, getTimeReference() must return the exact same sequence."), // Unicode & emoji
        new ArgumentsHolder(List.of(new Input("timeReference", "時間🕒🚀")), "時間🕒🚀", "Unicode characters and emojis are valid string values; getTimeReference() should return them unchanged."), // newline & tab
        new ArgumentsHolder(List.of(new Input("timeReference", "line1\nline2\tend")), "line1\nline2\tend", "Control characters such as newline and tab are part of the stored value; getTimeReference() must preserve them."));
    }

    /**
     * Test data for the reflection‑based case.
     */
    private static Stream<ArgumentsHolder> reflectionProvider() {
        return Stream.of(new ArgumentsHolder(List.of(new Input("timeReference_reflection", "reflectedValue")), "reflectedValue", "Even if the private field is altered via reflection (bypassing the setter), getTimeReference() should still return the current field value."));
    }

    /**
     * Test data for null handling.
     */
    private static Stream<ArgumentsHolder> nullProvider() {
        return Stream.of(new ArgumentsHolder(List.of(new Input("timeReference", null)), null, "Calling setTimeReference(null) should store a null value; getTimeReference() must return null."));
    }

    /**
     * Test data for overwriting values (multiple set operations).
     */
    private static Stream<ArgumentsHolder> overwriteProvider() {
        return Stream.of(new ArgumentsHolder(List.of(new Input("timeReference", "firstValue"), new Input("timeReference", "secondValue")), "secondValue", "After setting the timeReference to \"firstValue\" and then to \"secondValue\", getTimeReference() should return the most recent value."), new ArgumentsHolder(List.of(new Input("timeReference", "constant"), new Input("timeReference", "constant")), "constant", "Calling setTimeReference with the same string twice should leave the value unchanged; getTimeReference() returns the constant string."));
    }

    /**
     * Test data for interaction with other setters.
     */
    private static Stream<ArgumentsHolder> otherFieldsProvider() {
        return Stream.of(new ArgumentsHolder(List.of(new Input("timeReference", "stableValue"), new Input("datePattern", "yyyy-MM-dd"), new Input("scopeStr", "global")), "stableValue", "Setting other fields (datePattern, scopeStr) after timeReference should not alter the stored timeReference; getTimeReference() must still return \"stableValue\"."));
    }

    @Test
    @DisplayName("getTimeReference() returns null when not set")
    void getTimeReference_ReturnsNull_ByDefault() {
        // Given: a newly created TimestampModel (no timeReference set)
        // When
        String result = timestampModel.getTimeReference();
        // Then
        assertNull(result, "Expected timeReference to be null when not initialized");
    }

    @Test
    @DisplayName("getTimeReference() returns the value set via setTimeReference")
    void getTimeReference_ReturnsValue_AfterSet() {
        // Given
        String expected = "contextBirth";
        timestampModel.setTimeReference(expected);
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals(expected, actual, "getTimeReference() should return the value previously set by setTimeReference()");
    }

    @Test
    @DisplayName("getTimeReference() reflects the most recent set value")
    void getTimeReference_ReflectsLatestSet() {
        // Given
        timestampModel.setTimeReference("firstValue");
        timestampModel.setTimeReference("secondValue");
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals("secondValue", actual, "The getter should return the latest value assigned to timeReference");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("simpleStringProvider")
    @DisplayName("getTimeReference() returns the exact string that was set")
    void getTimeReference_ReturnsExactString(ArgumentsHolder holder) throws Exception {
        applyInput(holder.inputs);
        String actual = timestampModel.getTimeReference();
        assertEquals(holder.expected, actual, holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("reflectionProvider")
    @DisplayName("getTimeReference() reflects a value set via reflection")
    void getTimeReference_ReflectionModification(ArgumentsHolder holder) throws Exception {
        applyInput(holder.inputs);
        String actual = timestampModel.getTimeReference();
        assertEquals(holder.expected, actual, holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullProvider")
    @DisplayName("getTimeReference() returns null after setting null")
    void getTimeReference_SetNull(ArgumentsHolder holder) throws Exception {
        applyInput(holder.inputs);
        String actual = timestampModel.getTimeReference();
        assertNull(actual, holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("overwriteProvider")
    @DisplayName("getTimeReference() reflects the latest set value")
    void getTimeReference_Overwrite(ArgumentsHolder holder) throws Exception {
        applyInput(holder.inputs);
        String actual = timestampModel.getTimeReference();
        assertEquals(holder.expected, actual, holder.description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("otherFieldsProvider")
    @DisplayName("getTimeReference() is unaffected by other field setters")
    void getTimeReference_UnaffectedByOtherSetters(ArgumentsHolder holder) throws Exception {
        applyInput(holder.inputs);
        String actual = timestampModel.getTimeReference();
        assertEquals(holder.expected, actual, holder.description);
    }

    /**
     * Test for an extremely long string (10 000 characters).
     */
    @Test
    @DisplayName("getTimeReference() returns an extremely long string without truncation")
    void getTimeReference_ExtremelyLongString() {
        // Build a 10 000‑character string consisting of repeated 'a'.
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        timestampModel.setTimeReference(longString);
        String actual = timestampModel.getTimeReference();
        assertEquals(10_000, actual.length(), "Returned string should have length 10,000");
        assertEquals(longString, actual, "The getter must return the exact long string without alteration");
    }
}

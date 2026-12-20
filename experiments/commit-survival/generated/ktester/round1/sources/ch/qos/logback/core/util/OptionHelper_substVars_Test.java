package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashSet;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.HashMap;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_Test {

    /**
     * common test data
     */
    private static final String TEXT_WITH_VARS = "Testing ${v1} variable substitution ${v2}";

    private static final String EXPECTED_SUBSTITUTED = "Testing if variable substitution works";

    /**
     * the PropertyContainer used in the tests – Context implements PropertyContainer
     */
    private Context context;

    /**
     * keep track of any system properties we set so they can be cleared
     */
    private String[] systemPropsSet = new String[0];

    /**
     * Marker appended to a variable name when the variable cannot be resolved.
     */
    public static final String _IS_UNDEFINED = "_IS_UNDEFINED";

    /**
     * Marker used when a circular reference is detected.
     */
    public static final String CIRCULAR_VARIABLE_REFERENCE_DETECTED = "CIRCULAR_VARIABLE_REFERENCE_DETECTED";

    /**
     * Simple stub that implements PropertyContainer using a Map
     */
    private static class PropertyContainerStub implements PropertyContainer {

        private final Map<String, String> map = new HashMap<>();

        PropertyContainerStub(String... entries) {
            for (String entry : entries) {
                int eq = entry.indexOf('=');
                String key = entry.substring(0, eq);
                String value = entry.substring(eq + 1);
                map.put(key, value);
            }
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        // PropertyContainer provides a default implementation for this method,
        // therefore we do not annotate it with @Override.
        public String getProperty(String key, String defaultValue) {
            return map.getOrDefault(key, defaultValue);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh context for every test
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any system properties that might have been set during a test
        for (String key : systemPropsSet) {
            System.clearProperty(key);
        }
        systemPropsSet = new String[0];
    }

    /**
     * Parses a string like "PropertyContainerStub{a=1,b=2}" into a stub or null
     */
    private static PropertyContainer parseContainer(String spec) {
        if (spec == null || spec.equals("null")) {
            return null;
        }
        // strip the leading "PropertyContainerStub{" and trailing "}"
        String inside = spec.substring(spec.indexOf('{') + 1, spec.lastIndexOf('}'));
        if (inside.isBlank()) {
            return new PropertyContainerStub();
        }
        String[] parts = inside.split(",");
        return new PropertyContainerStub(parts);
    }

    static Stream<Arguments> nullAndEmptyInputProvider() {
        return Stream.of(
                Arguments.of("null input returns null (method contract)", null, "null", null),
                Arguments.of("empty string returns empty", "", "null", "")
        );
    }

    static Stream<Arguments> noVariableDelimitersProvider() {
        return Stream.of(
                Arguments.of("plain text without vars", "plain text without vars", "null", "plain text without vars")
        );
    }

    static Stream<Arguments> simpleVariableSubstitutionProvider() {
        return Stream.of(
                Arguments.of("single variable substitution", "Hello ${user}", "PropertyContainerStub{user=John}", "Hello John")
        );
    }

    static Stream<Arguments> defaultReplacementProvider() {
        return Stream.of(
                Arguments.of("default value used when missing", "Port=${port:-8080}", "PropertyContainerStub{}", "Port=8080"),
                Arguments.of("nested default variable", "Port=${port:-${defaultPort}}", "PropertyContainerStub{defaultPort=9090}", "Port=9090")
        );
    }

    static Stream<Arguments> primaryVsSecondaryProvider() {
        return Stream.of(
                Arguments.of("primary overrides secondary", "${var}", "PropertyContainerStub{var=primary}", "PropertyContainerStub{var=secondary}", "primary"),
                Arguments.of("fallback to secondary when primary missing", "${var}", "PropertyContainerStub{}", "PropertyContainerStub{var=secondary}", "secondary")
        );
    }

    @Test
    void literalStringIsReturnedUnchanged() throws ScanException {
        String literal = "hello world";
        String result = OptionHelper.substVars(literal, context);
        assertEquals(literal, result);
    }

    @Test
    void undefinedVariableIsMarkedAsUndefined() throws ScanException {
        String input = "${unknown}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("unknown" + OptionHelper._IS_UNDEFINED, result);
    }

    @Test
    void variableNotClosedThrowsIllegalArgumentException() {
        String malformed = "testing ${v1 works";
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, context));
    }

    @Test
    void substitutionUsingContextProperties() throws ScanException {
        context.putProperty("v1", "if");
        context.putProperty("v2", "works");
        String result = OptionHelper.substVars("Testing ${v1} variable substitution ${v2}", context);
        assertEquals("Testing if variable substitution works", result);
    }

    @Test
    void substitutionUsingSystemProperties() throws ScanException {
        System.setProperty("v1", "if");
        System.setProperty("v2", "works");
        systemPropsSet = new String[]{"v1", "v2"};
        String result = OptionHelper.substVars("Testing ${v1} variable substitution ${v2}", context);
        assertEquals("Testing if variable substitution works", result);
    }

    @Test
    void defaultValueIsUsedWhenVariableIsMissing() throws ScanException {
        String input = "${missing:-defaultValue}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("defaultValue", result);
    }

    @Test
    void defaultValueCanBeEmptyString() throws ScanException {
        String input = "${missing:-}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("", result);
    }

    @Test
    void circularReferenceIsDetected() throws ScanException {
        // v1 refers to itself – the implementation replaces the value with a marker
        context.putProperty("v1", "${v1}");
        String result = OptionHelper.substVars("${v1}", context);
        assertTrue(result.contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED), "Result should contain the circular reference marker");
    }

    @Test
    void bracesThatAreNotVariableDelimitersArePreserved() throws ScanException {
        String[] inputs = {"foo{bar}", "{foo{\"bar\"}}", "a:{y}", "{world:{yay}}", "{hello:{world:yay}}", "{\"hello\":{\"world\":\"yay\"}}"};
        for (String input : inputs) {
            assertEquals(input, OptionHelper.substVars(input, context), "Input without proper ${...} delimiters must be returned unchanged");
        }
    }

    @Test
    void trailingColonIsHandledCorrectly_LOGBACK_1140() throws ScanException {
        String prefix = "c:";
        String suffix = "/tmp";
        context.putProperty("var", prefix);
        String result = OptionHelper.substVars("${var}" + suffix, context);
        assertEquals(prefix + suffix, result);
    }

    @Test
    void emptyStringReturnsEmpty() throws ScanException {
        assertEquals("", OptionHelper.substVars("", context));
    }

    @Test
    void nullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> OptionHelper.substVars(null, context));
    }

    @Test
    void propertyLookupFallsBackToSystemProperties() throws ScanException {
        System.setProperty("sysProp", "sysValue");
        systemPropsSet = new String[]{"sysProp"};
        String input = "${sysProp}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("sysValue", result);
    }

    @Test
    void propertyLookupPrefersContextOverSystemProperties() throws ScanException {
        System.setProperty("shared", "system");
        systemPropsSet = new String[]{"shared"};
        context.putProperty("shared", "context");
        String result = OptionHelper.substVars("${shared}", context);
        assertEquals("context", result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndEmptyInputProvider")
    void nullAndEmptyInputTests(String description, String val, String pc1Spec, String expected) throws ScanException {
        PropertyContainer pc1 = parseContainer(pc1Spec);
        if (val == null) {
            assertThrows(NullPointerException.class, () -> OptionHelper.substVars(val, pc1));
        } else {
            String result = OptionHelper.substVars(val, pc1);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("noVariableDelimitersProvider")
    void noVariableDelimitersTests(String description, String val, String pc1Spec, String expected) throws ScanException {
        PropertyContainer pc1 = parseContainer(pc1Spec);
        String result = OptionHelper.substVars(val, pc1);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("simpleVariableSubstitutionProvider")
    void simpleVariableSubstitutionTests(String description, String val, String pc1Spec, String expected) throws ScanException {
        PropertyContainer pc1 = parseContainer(pc1Spec);
        String result = OptionHelper.substVars(val, pc1);
        assertEquals(expected, result);
    }

    @Test
    void variableNotFoundIsMarkedUndefined() throws ScanException {
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{}");
        String result = OptionHelper.substVars("Path=${missing}", pc1);
        assertEquals("missing" + OptionHelper._IS_UNDEFINED, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("defaultReplacementProvider")
    void defaultReplacementTests(String description, String val, String pc1Spec, String expected) throws ScanException {
        PropertyContainer pc1 = parseContainer(pc1Spec);
        String result = OptionHelper.substVars(val, pc1);
        assertEquals(expected, result);
    }

    @Test
    void nestedVariableSubstitutionUsesSecondContainer() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{homeDir=${userHome}}");
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{userHome=/home/jane}");
        String result = OptionHelper.substVars("Home=${homeDir}", pc0, pc1);
        assertEquals("Home=/home/jane", result);
    }

    @Test
    void multipleVariablesAllSubstituted() throws ScanException {
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{greeting=Hi,user=Alice,day=Monday}");
        String input = "${greeting}, ${user}! Today is ${day}.";
        String result = OptionHelper.substVars(input, pc1);
        assertEquals("Hi, Alice! Today is Monday.", result);
    }

    @Test
    void escapedDelimiterIsPreserved() throws ScanException {
        PropertyContainer pc1 = null;
        String input = "Literal \\${notAVar}";
        String result = OptionHelper.substVars(input, pc1);
        assertEquals("Literal ${notAVar}", result);
    }

    @Test
    void unclosedVariableDelimiterThrowsScanException() {
        assertThrows(ScanException.class, () -> OptionHelper.substVars("Bad=${unclosed", null));
    }

    @Test
    void nullPrimaryContainerFallsBackToSystemProperties() throws ScanException {
        // Ensure the system property is *not* set
        System.clearProperty("java.home");
        String result = OptionHelper.substVars("JavaHome=${java.home}", null);
        // According to the current implementation an absent property yields the undefined marker
        assertEquals("java.home" + OptionHelper._IS_UNDEFINED, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("primaryVsSecondaryProvider")
    void primaryVsSecondaryPrecedenceTests(String description, String val, String pc0Spec, String pc1Spec, String expected) throws ScanException {
        PropertyContainer pc0 = parseContainer(pc0Spec);
        PropertyContainer pc1 = parseContainer(pc1Spec);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result);
    }

    @Test
    void emptyDefaultClauseYieldsEmptyString() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{}");
        String result = OptionHelper.substVars("${var:-}", pc0, null);
        assertEquals("", result);
    }

    @Test
    void defaultContainsUndefinedVariableResultsInUndefinedMarker() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{}");
        String result = OptionHelper.substVars("${var:-${missing}}", pc0, null);
        // The missing variable inside the default triggers the undefined marker
        assertEquals(OptionHelper._IS_UNDEFINED, result);
    }

    @Test
    void variableDefinedAsEmptyStringIsSubstitutedWithEmpty() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{emptyVar=}");
        String result = OptionHelper.substVars("${emptyVar}", pc0, null);
        assertEquals("", result);
    }

    @Test
    void multipleDefaultsHandledIndependently() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{}");
        String input = "A=${a:-1}, B=${b:-2}";
        String result = OptionHelper.substVars(input, pc0, null);
        assertEquals("A=1, B=2", result);
    }

    @Test
    void escapedBackslashBeforeDelimiterProducesLiteralBackslash() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{var=home}");
        String input = "Path=\\\\${var}";
        String result = OptionHelper.substVars(input, pc0, null);
        assertEquals("Path=\\home", result);
    }

    @Test
    void cyclicVariableReferenceThrowsScanException() {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{a=${b}}");
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{b=${a}}");
        assertThrows(ScanException.class, () -> OptionHelper.substVars("${a}", pc0, pc1));
    }

    @Test
    void nullPrimaryContainerUsesSecondary() throws ScanException {
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{fallback=secondaryValue}");
        String result = OptionHelper.substVars("${fallback}", null, pc1);
        assertEquals("secondaryValue", result);
    }

    @Test
    void nestedDefaultWithAnotherDefaultResolvesCorrectly() throws ScanException {
        PropertyContainer pc0 = parseContainer("PropertyContainerStub{}");
        PropertyContainer pc1 = parseContainer("PropertyContainerStub{defaultPort=}");
        String input = "${port:-${defaultPort:-9090}}";
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("9090", result);
    }

    @Test
    void malformedDefaultSyntaxThrowsScanException() {
        assertThrows(ScanException.class, () -> OptionHelper.substVars("${var:default}", null));
    }
}
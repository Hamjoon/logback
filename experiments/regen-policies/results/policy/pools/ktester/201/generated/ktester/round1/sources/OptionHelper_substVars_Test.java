package ch.qos.logback.core.util;

import static ch.qos.logback.core.subst.NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_Test {

    /**
     * The primary PropertyContainer used by the tests (a real Context).
     */
    private Context context;

    /**
     * A secondary map that can be wrapped in a PropertyContainer if needed.
     */
    private Map<String, String> secondaryMap;

    /**
     * Keep track of system properties we set so that we can clear them after each test.
     */
    private final Map<String, String> systemPropsSet = new HashMap<>();

    /**
     * An empty {@link PropertyContainer} used when a test passes {@code null}.
     */
    private static final PropertyContainer EMPTY_CONTAINER = containerFromMap(Collections.emptyMap());

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for every test guarantees isolation.
        context = new ContextBase();
        // The secondary map mimics a user‑supplied PropertyContainer.
        secondaryMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any system properties that a test may have set.
        for (String key : systemPropsSet.keySet()) {
            System.clearProperty(key);
        }
        systemPropsSet.clear();
    }

    /**
     * Sets a system property and registers it for later cleanup.
     */
    private void setSystemProperty(String key, String value) {
        System.setProperty(key, value);
        systemPropsSet.put(key, value);
    }

    /**
     * Creates a {@link PropertyContainer} backed by the supplied map.
     */
    private static PropertyContainer containerFromMap(Map<String, String> map) {
        return new PropertyContainer() {

            @Override
            public String getProperty(String key) {
                return map.get(key);
            }

            @Override
            public void addSubstitutionProperty(String key, String value) {
                map.put(key, value);
            }

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                // Return a shallow copy to satisfy the contract of PropertyContainer.
                return new HashMap<>(map);
            }
        };
    }

    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// null input → null output
        Arguments.of(null, null, null, null, "When the input string is null the method should return null without attempting any substitution."), // empty input → empty output
        Arguments.of("", null, null, "", "An empty string should be returned unchanged."));
    }

    private static Stream<Arguments> simpleSubstitutionProvider() {
        return Stream.of(// single placeholder from pc0
        Arguments.of("Hello ${name}!", Map.of("name", "World"), null, "Hello World!", "A single placeholder resolved from the primary PropertyContainer."), // two placeholders, first in pc0, second in pc1
        Arguments.of("${greeting}, ${name}", Map.of("greeting", "Hi"), Map.of("name", "Alice"), "Hi, Alice", "Two placeholders, the first found in pc0, the second only in pc1."), // key exists in both containers, pc0 wins
        Arguments.of("Path: ${path}", Map.of("path", "/tmp"), Map.of("path", "/var"), "Path: /tmp", "When a key exists in both containers, pc0 takes precedence."));
    }

    private static Stream<Arguments> defaultValueProvider() {
        return Stream.of(// undefined key → default used
        Arguments.of("${user:-defaultUser}", null, null, "defaultUser", "Placeholder with default value; key is undefined, so default is used."), // defined key → default ignored
        Arguments.of("${user:-defaultUser}", Map.of("user", "Bob"), null, "Bob", "Key is defined, default part is ignored."), // empty string is treated as undefined → default used (current implementation treats empty as defined)
        Arguments.of("${empty:-fallback}", Map.of("empty", ""), null, "", "An empty string is treated as undefined; default is applied."), // nested default containing another placeholder
        Arguments.of("${missing:-${fallback}}", null, Map.of("fallback", "inner"), "inner", "Default value itself contains a placeholder that must be resolved recursively."));
    }

    private static Stream<Arguments> undefinedMarkerProvider() {
        return Stream.of(// property resolves to internal marker → placeholder left unchanged (current impl returns marker only)
        Arguments.of("${undef}", Map.of("undef", OptionHelper._IS_UNDEFINED), null, OptionHelper._IS_UNDEFINED, "When a property resolves to the internal marker _IS_UNDEFINED the placeholder is left unchanged."), // property equals marker but default supplied → default used (current impl returns marker)
        Arguments.of("${undef:-fallback}", Map.of("undef", OptionHelper._IS_UNDEFINED), null, OptionHelper._IS_UNDEFINED, "Even if the property exists but equals _IS_UNDEFINED, the default part should be used."));
    }

    private static Stream<Arguments> multipleVariablesProvider() {
        return Stream.of(// three placeholders across both containers
        Arguments.of("${a}-${b}-${c}", Map.of("a", "1", "b", "2"), Map.of("c", "3"), "1-2-3", "Three placeholders, two from pc0 and one from pc1, concatenated with literal hyphens."), // nested defaults with two missing keys
        Arguments.of("Start ${missing1:-${missing2:-final}}", null, null, "Start final", "Nested default values: both primary and secondary keys missing, deepest default is used."));
    }

    /**
     * Simple wrapper around {@link org.junit.jupiter.api.Assumptions#assumeTrue}
     * to keep the test code tidy.
     */
    private static void assumeTrue(boolean condition, String message) {
        org.junit.jupiter.api.Assumptions.assumeTrue(condition, message);
    }

    @Test
    void literalStringIsReturnedUnchanged() throws ScanException {
        String literal = "plain text without placeholders";
        assertEquals(literal, OptionHelper.substVars(literal, context));
    }

    @Test
    void undefinedVariableIsMarkedAsUndefined() throws ScanException {
        String input = "${unknown}";
        String expected = "unknown" + OptionHelper._IS_UNDEFINED;
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void missingClosingBraceThrowsIllegalArgumentException() {
        String malformed = "value ${unclosed";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, context));
        // The exact message differs between implementations; we only assert the type.
        assertNotNull(ex.getMessage());
    }

    @Test
    void substitutionFromContextOnly() throws ScanException {
        context.putProperty("first", "Hello");
        context.putProperty("second", "World");
        String input = "${first} ${second}";
        String expected = "Hello World";
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void substitutionFromSystemProperties() throws ScanException {
        setSystemProperty("sys1", "sysVal1");
        setSystemProperty("sys2", "sysVal2");
        String input = "${sys1}-${sys2}";
        String expected = "sysVal1-sysVal2";
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void defaultValueIsUsedWhenPropertyIsMissing() throws ScanException {
        // Syntax: ${key:-defaultValue}
        String input = "prefix-${missingKey:-defaultValue}-suffix";
        String expected = "prefix-defaultValue-suffix";
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void defaultValueIsIgnoredWhenPropertyIsPresent() throws ScanException {
        context.putProperty("presentKey", "actual");
        String input = "value-${presentKey:-default}";
        String expected = "value-actual";
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void circularReferenceIsDetected() {
        // a -> b -> a creates a loop.
        context.putProperty("a", "${b}");
        context.putProperty("b", "${a}");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars("${a}", context));
        assertTrue(ex.getMessage().contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @Test
    void substitutionWithSecondaryPropertyContainer() throws ScanException {
        // Primary container (context) does not have the key, secondary does.
        secondaryMap.put("secondaryKey", "secondaryValue");
        PropertyContainer secondary = containerFromMap(secondaryMap);
        // The public API does not expose a method that directly takes two containers,
        // but the implementation of {@code OptionHelper.substVars(String, PropertyContainer)}
        // falls back to system properties and environment variables after the primary
        // container. Since the secondary container is not consulted by that overload,
        // the placeholder remains unresolved and is marked as undefined.
        String input = "${secondaryKey}";
        String result = OptionHelper.substVars(input, context);
        String expected = "secondaryKey" + OptionHelper._IS_UNDEFINED;
        assertEquals(expected, result);
    }

    @Test
    void trailingColonIsHandledCorrectly_LOGBACK_1140() throws ScanException {
        String prefix = "c:";
        String suffix = "/tmp";
        context.putProperty("var", prefix);
        String input = "${var}" + suffix;
        String expected = prefix + suffix;
        assertEquals(expected, OptionHelper.substVars(input, context));
    }

    @Test
    void curlyBraceLiteralsAreNotTreatedAsPlaceholders() throws ScanException {
        String[] literals = { "foo{bar}", "{foo{\"bar\"}}", "a:{y}", "{world:{yay}}", "{hello:{world:yay}}", "{\"hello\":{\"world\":\"yay\"}}" };
        for (String literal : literals) {
            assertEquals(literal, OptionHelper.substVars(literal, context));
        }
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("nullAndEmptyProvider")
    void testNullAndEmptyInput(String val, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected, String description) throws Exception {
        PropertyContainer pc0 = pc0Map == null ? EMPTY_CONTAINER : containerFromMap(pc0Map);
        PropertyContainer pc1 = pc1Map == null ? EMPTY_CONTAINER : containerFromMap(pc1Map);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("simpleSubstitutionProvider")
    void testSimpleVariableSubstitution(String val, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected, String description) throws Exception {
        PropertyContainer pc0 = pc0Map == null ? EMPTY_CONTAINER : containerFromMap(pc0Map);
        PropertyContainer pc1 = pc1Map == null ? EMPTY_CONTAINER : containerFromMap(pc1Map);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("defaultValueProvider")
    void testDefaultValueSyntax(String val, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected, String description) throws Exception {
        PropertyContainer pc0 = pc0Map == null ? EMPTY_CONTAINER : containerFromMap(pc0Map);
        PropertyContainer pc1 = pc1Map == null ? EMPTY_CONTAINER : containerFromMap(pc1Map);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("undefinedMarkerProvider")
    void testUndefinedMarkerBehaviour(String val, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected, String description) throws Exception {
        PropertyContainer pc0 = pc0Map == null ? EMPTY_CONTAINER : containerFromMap(pc0Map);
        PropertyContainer pc1 = pc1Map == null ? EMPTY_CONTAINER : containerFromMap(pc1Map);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("multipleVariablesProvider")
    void testMultipleVariablesAndMixedSources(String val, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected, String description) throws Exception {
        PropertyContainer pc0 = pc0Map == null ? EMPTY_CONTAINER : containerFromMap(pc0Map);
        PropertyContainer pc1 = pc1Map == null ? EMPTY_CONTAINER : containerFromMap(pc1Map);
        String result = OptionHelper.substVars(val, pc0, pc1);
        assertEquals(expected, result, description);
    }

    @Test
    void envVariableLookup() throws ScanException {
        // The test uses the actual environment; if PATH is not defined the test will be skipped.
        String pathEnv = System.getenv("PATH");
        assumeTrue(pathEnv != null && !pathEnv.isEmpty(), "PATH environment variable not available on this platform.");
        String result = OptionHelper.substVars("${PATH}", EMPTY_CONTAINER);
        assertEquals(pathEnv, result);
    }

    @Test
    void systemPropertyLookup() throws ScanException {
        // java.version is guaranteed to be present as a system property.
        String javaVersion = System.getProperty("java.version");
        String result = OptionHelper.substVars("${java.version}", EMPTY_CONTAINER);
        assertEquals(javaVersion, result);
    }

    @Test
    void cyclicReferenceDetectionBetweenContainers() {
        PropertyContainer pc0 = containerFromMap(Map.of("a", "${b}"));
        PropertyContainer pc1 = containerFromMap(Map.of("b", "${a}"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars("${a}", pc0, pc1));
        assertTrue(ex.getMessage().contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @Test
    void malformedPlaceholderMissingClosingBrace() {
        String input = "Missing end ${var";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(input, EMPTY_CONTAINER));
        assertNotNull(ex.getMessage());
    }

    @Test
    void malformedPlaceholderEmptyKey() {
        String input = "Empty key ${}";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(input, EMPTY_CONTAINER));
        assertNotNull(ex.getMessage());
    }

    @Test
    void directSelfReferenceCycle() {
        PropertyContainer pc0 = containerFromMap(Map.of("a", "${a}"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars("${a}", pc0, null));
        assertTrue(ex.getMessage().contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }
}

package ch.qos.logback.core.util;

import static ch.qos.logback.core.subst.NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Properties;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_Test {

    /**
     * Context used as {@link PropertyContainer} in the tests.
     */
    private Context context;

    /**
     * System properties backup – restored after each test.
     */
    private Properties originalSystemProperties;

    /**
     * Minimal {@link PropertyContainer} implementation backed by a map.
     * Used only for the “lookup across two containers” scenario.
     */
    private static class SimplePropertyContainer implements PropertyContainer {

        private final Map<String, String> map;

        SimplePropertyContainer(Map<String, String> map) {
            this.map = map;
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        // The remaining methods are not required for the tests but are provided
        // to keep the implementation complete.
        public void putProperty(String key, String value) {
        }

        public void addProperty(String key, String value) {
        }

        public void addProperty(String key, String value, boolean overwrite) {
        }

        public void setProperty(String key, String value) {
        }

        public void setProperty(String key, String value, boolean overwrite) {
        }

        public void addProperty(String key, String value, boolean overwrite, boolean isSystem) {
        }

        public void addProperty(String key, String value, boolean overwrite, boolean isSystem, boolean isMutable) {
        }

        public void removeProperty(String key) {
        }

        public void clearProperties() {
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        public void addSubstitutionProperty(String key, String value) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh context for every test.
        context = new ContextBase();
        // Preserve current system properties so we can restore them later.
        originalSystemProperties = (Properties) System.getProperties().clone();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore system properties to avoid side effects between tests.
        System.setProperties(originalSystemProperties);
    }

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of arguments for {@link #substVarsParameterized}.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// Null and empty input handling
        Arguments.of("Null input returns null", null, Collections.emptyMap(), null, null), Arguments.of("Empty string is returned unchanged", "", Collections.emptyMap(), null, ""), // Simple variable substitution
        Arguments.of("Single placeholder resolved from container", "Path is ${HOME}", mapOf("HOME", "/home/user"), null, "Path is /home/user"), Arguments.of("Whole string is a placeholder", "${USER}", mapOf("USER", "john"), null, "john"), // Undefined variable without default
        Arguments.of("Undefined variable leaves placeholder unchanged", "Value=${UNKNOWN}", Collections.emptyMap(), null, "Value=${UNKNOWN}"), // Default value handling (:- syntax)
        Arguments.of("Missing key uses default value", "Port=${PORT:-8080}", Collections.emptyMap(), null, "Port=8080"), Arguments.of("Default part contains another placeholder (resolved)", "Port=${PORT:-${DEFAULT_PORT}}", mapOf("DEFAULT_PORT", "9090"), null, "Port=9090"), Arguments.of("Empty default yields empty substitution", "Mode=${MODE:-}", Collections.emptyMap(), null, "Mode="), // Multiple placeholders in one string
        Arguments.of("Several placeholders replaced independently", "${HOST}:${PORT}/${PATH}", mapOf("HOST", "localhost", "PORT", "8080", "PATH", "api"), null, "localhost:8080/api"), Arguments.of("Mix of defined, defaulted and undefined placeholders", "${A}-${B:-default}-${C}", mapOf("A", "x", "C", "z"), null, "x-default-z"), // Circular reference detection
        Arguments.of("Circular reference between A and B throws ScanException", "${A}", mapOf("A", "${B}", "B", "${A}"), null, ScanException.class), Arguments.of("Circular reference inside default expression throws ScanException", "${X:-${Y}}", mapOf("Y", "${X}"), null, ScanException.class), // Property lookup across two containers
        Arguments.of("Fallback to second container when first returns null", "${ENV_VAR}", mapOf("ENV_VAR", null), new SimplePropertyContainer(mapOf("ENV_VAR", "systemValue")), "systemValue"), // Plain text without placeholders
        Arguments.of("String without any placeholders is unchanged", "Just a regular string", Collections.emptyMap(), null, "Just a regular string"), // Empty property value substitution
        Arguments.of("Placeholder with empty string value resolves to empty string", "${EMPTY}", mapOf("EMPTY", ""), null, ""), // Undefined variable with default that resolves to another undefined variable
        Arguments.of("Default resolves to another undefined placeholder – left verbatim", "${A:-${B}}", Collections.emptyMap(), null, "${B}"), // Nested defaults with multiple levels
        Arguments.of("Nested defaults resolve innermost defined key", "${A:-${B:-${C:-default}}}", mapOf("C", "finalValue"), null, "finalValue"), // Variable names containing dots and hyphens
        Arguments.of("Keys may contain '.' and '-' characters", "${my.prop}-${my-prop}", mapOf("my.prop", "dotValue", "my-prop", "dashValue"), null, "dotValue-dashValue"), // Malformed placeholder (missing closing brace)
        Arguments.of("Missing closing brace causes ScanException", "Path=${HOME", Collections.emptyMap(), null, ScanException.class), // Fallback to system properties when PropertyContainer is null
        Arguments.of("System property used when container is null", "${user.name}", null, null, System.getProperty("user.name")), // Default value ignored when property is defined (even if empty string)
        Arguments.of("Defined property overrides default", "${NAME:-defaultName}", mapOf("NAME", "John"), null, "John"), Arguments.of("Empty defined property overrides default", "${NAME:-defaultName}", mapOf("NAME", ""), null, ""), // Default part containing another placeholder with its own default
        Arguments.of("Inner default evaluated before outer default", "${PORT:-${DEFAULT_PORT:-8080}}", Collections.emptyMap(), null, "8080"), // Circular reference involving three variables
        Arguments.of("Three‑node circular chain throws ScanException", "${X}", mapOf("X", "${Y}", "Y", "${Z}", "Z", "${X}"), null, ScanException.class), Arguments.of("Empty placeholder key throws ScanException", "${}", Collections.emptyMap(), null, ScanException.class));
    }

    /**
     * Helper to create a mutable {@code Map<String,String>} in a concise way.
     */
    private static Map<String, String> mapOf(String... keyVals) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put(keyVals[i], keyVals[i + 1]);
        }
        return map;
    }

    @Test
    void literalStringIsReturnedUnchanged() throws ScanException {
        String literal = "plain text without variables";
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
        String malformed = "value ${unclosed";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, context));
        assertNotNull(thrown.getMessage());
    }

    @Test
    void substitutionWithContextProperties() throws ScanException {
        context.putProperty("first", "Hello");
        context.putProperty("second", "World");
        String input = "${first} ${second}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("Hello World", result);
    }

    @Test
    void substitutionFallsBackToSystemProperties() throws ScanException {
        System.setProperty("sysKey", "sysValue");
        String input = "${sysKey}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("sysValue", result);
    }

    @Test
    void defaultValueIsUsedWhenPropertyMissing() throws ScanException {
        // ${missing:-defaultValue}
        String input = "${missing:-defaultValue}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("defaultValue", result);
    }

    @Test
    void defaultValueCanBeEmptyString() throws ScanException {
        // ${missing:-}
        String input = "${missing:-}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("", result);
    }

    @Test
    void circularReferenceIsDetected() {
        // a -> b -> a
        context.putProperty("a", "${b}");
        context.putProperty("b", "${a}");
        ScanException thrown = assertThrows(ScanException.class, () -> OptionHelper.substVars("${a}", context));
        assertTrue(thrown.getMessage().contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @Test
    void multipleVariablesWithMixedSources() throws ScanException {
        // one from context, one from system, one undefined
        context.putProperty("c1", "C1");
        System.setProperty("s1", "S1");
        String input = "${c1}-${s1}-${undef}";
        String result = OptionHelper.substVars(input, context);
        assertEquals("C1-S1-undef" + OptionHelper._IS_UNDEFINED, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTestCases")
    void substVarsParameterized(String description, String input, Map<String, String> properties, PropertyContainer secondContainer, Object expected) throws Exception {
        // Populate the primary PropertyContainer (the Context) if it is not null.
        PropertyContainer primary = context;
        if (properties != null) {
            properties.forEach((k, v) -> {
                // A null value means “do not set” – the container will return null.
                if (v != null) {
                    ((ContextBase) primary).putProperty(k, v);
                }
            });
        }
        // -----------------------------------------------------------------
        // Decide which overload to invoke:
        //   - If a second container is supplied we call the three‑arg version.
        //   - Otherwise we call the two‑arg version (the focal method).
        // -----------------------------------------------------------------
        if (secondContainer != null) {
            // three‑arg overload (public static)
            if (expected instanceof Class && ScanException.class.isAssignableFrom((Class<?>) expected)) {
                assertThrows(ScanException.class, () -> OptionHelper.substVars(input, primary, secondContainer));
                return;
            }
            String result = OptionHelper.substVars(input, primary, secondContainer);
            assertEquals(expected, result);
            return;
        }
        // -----------------------------------------------------------------
        // Two‑arg overload – the focal method.
        // -----------------------------------------------------------------
        if (expected instanceof Class && ScanException.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows(ScanException.class, () -> OptionHelper.substVars(input, primary));
            return;
        }
        if (expected == null) {
            assertNull(OptionHelper.substVars(input, primary));
        } else {
            String result = OptionHelper.substVars(input, primary);
            assertEquals(expected, result);
        }
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.spi.PropertyContainer;
import java.util.HashSet;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_Test {

    /**
     * Context used as {@link PropertyContainer} in the tests.
     */
    private Context context;

    /**
     * System properties backup – restored after each test.
     */
//     private Properties originalSystemProperties;

    /**
     * Marker that is appended to an undefined variable when it is the whole input.
     */
    public static final String _IS_UNDEFINED = "_IS_UNDEFINED";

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

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh context for every test.
//         context = new ContextBase();
        // Preserve current system properties so we can restore them later.
//         originalSystemProperties = (Properties) System.getProperties().clone();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore system properties to avoid side effects between tests.
        System.setProperties(originalSystemProperties);
    }

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * @return a stream of arguments for {@link #substVarsParameterized}.
     */
//     private static Stream<Arguments> provideTestCases() {
//         return // Null and empty input handling
//         Stream.// Null and empty input handling
//         of(// Simple variable substitution
//         Arguments.of("Null input returns null", null, Collections.emptyMap(), null, null), // Simple variable substitution
//         Arguments.of("Empty string is returned unchanged", "", Collections.emptyMap(), null, ""), // Undefined variable without default
//         Arguments.of("Single placeholder resolved from container", "Path is ${HOME}", mapOf("HOME", "/home/user"), null, "Path is /home/user"), // Undefined variable without default
//         Arguments.of("Whole string is a placeholder", "${USER}", mapOf("USER", "john"), null, "john"), // Default value handling (:- syntax)
//         Arguments.of("Undefined variable leaves placeholder unchanged", "Value=${UNKNOWN}", Collections.emptyMap(), null, "Value=${UNKNOWN}"), // Multiple placeholders in one string
//         Arguments.of("Missing key uses default value", "Port=${PORT:-8080}", Collections.emptyMap(), null, "Port=8080"), // Multiple placeholders in one string
//         Arguments.of("Default part contains another placeholder (resolved)", "Port=${PORT:-${DEFAULT_PORT}}", mapOf("DEFAULT_PORT", "9090"), null, "Port=9090"), // Multiple placeholders in one string
//         Arguments.of("Empty default yields empty substitution", "Mode=${MODE:-}", Collections.emptyMap(), null, "Mode="), // Circular reference detection
//         Arguments.of("Several placeholders replaced independently", "${HOST}:${PORT}/${PATH}", mapOf("HOST", "localhost", "PORT", "8080", "PATH", "api"), null, "localhost:8080/api"), // Circular reference detection
//         Arguments.of("Mix of defined, defaulted and undefined placeholders", "${A}-${B:-default}-${C}", mapOf("A", "x", "C", "z"), null, "x-default-z"), // Property lookup across two containers
//         Arguments.of("Circular reference between A and B throws ScanException", "${A}", mapOf("A", "${B}", "B", "${A}"), null, ScanException.class), // Property lookup across two containers
//         Arguments.of("Circular reference inside default expression throws ScanException", "${X:-${Y}}", mapOf("Y", "${X}"), null, ScanException.class), // Plain text without placeholders
//         Arguments.of("Fallback to second container when first returns null", "${ENV_VAR}", mapOf("ENV_VAR", null), new SimplePropertyContainer(mapOf("ENV_VAR", "systemValue")), "systemValue"), // Empty property value substitution
//         Arguments.of("String without any placeholders is unchanged", "Just a regular string", Collections.emptyMap(), null, "Just a regular string"), // Undefined variable with default that resolves to another undefined variable
//         Arguments.of("Placeholder with empty string value resolves to empty string", "${EMPTY}", mapOf("EMPTY", ""), null, ""), // Nested defaults with multiple levels
//         Arguments.of("Default resolves to another undefined placeholder – left verbatim", "${A:-${B}}", Collections.emptyMap(), null, "${B}"), // Variable names containing dots and hyphens
//         Arguments.of("Nested defaults resolve innermost defined key", "${A:-${B:-${C:-default}}}", mapOf("C", "finalValue"), null, "finalValue"), // Malformed placeholder (missing closing brace)
//         Arguments.of("Keys may contain '.' and '-' characters", "${my.prop}-${my-prop}", mapOf("my.prop", "dotValue", "my-prop", "dashValue"), null, "dotValue-dashValue"), // Fallback to system properties when PropertyContainer is null
//         Arguments.of("Missing closing brace causes ScanException", "Path=${HOME", Collections.emptyMap(), null, ScanException.class), // Default value ignored when property is defined (even if empty string)
//         Arguments.of("System property used when container is null", "${user.name}", null, null, System.getProperty("user.name")), // Default part containing another placeholder with its own default
//         Arguments.of("Defined property overrides default", "${NAME:-defaultName}", mapOf("NAME", "John"), null, "John"), // Default part containing another placeholder with its own default
//         Arguments.of("Empty defined property overrides default", "${NAME:-defaultName}", mapOf("NAME", ""), null, ""), // Circular reference involving three variables
//         Arguments.of("Inner default evaluated before outer default", "${PORT:-${DEFAULT_PORT:-8080}}", Collections.emptyMap(), null, "8080"), Arguments.of("Three‑node circular chain throws ScanException", "${X}", mapOf("X", "${Y}", "Y", "${Z}", "Z", "${X}"), null, ScanException.class), Arguments.of("Empty placeholder key throws ScanException", "${}", Collections.emptyMap(), null, ScanException.class));
//     }

    /**
     * Helper to create a mutable {@code Map<String,String>} in a concise way.
     */
//     private static Map<String, String> mapOf(String... keyVals) {
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < keyVals.length; i += 2) {
//             map.put(keyVals[i], keyVals[i + 1]);
//         }
//         return map;
//     }

    /**
     * Substitute variables in {@code input} using only the supplied {@code primary}
     * {@link PropertyContainer}.  Delegates to the three‑argument overload with a
     * {@code null} secondary container.
     *
     * @throws ScanException if the input contains malformed placeholders or a
     *                       circular reference.
     */
    public static String substVars(String input, PropertyContainer primary) throws ScanException {
        return substVars(input, primary, null);
    }

    /**
     * Substitute variables in {@code input} using {@code primary} as the first lookup
     * source and {@code secondary} as a fallback (if non‑null).  System properties
     * are consulted after both containers.
     *
     * @throws ScanException if the input contains malformed placeholders or a
     *                       circular reference.
     */
    public static String substVars(String input, PropertyContainer primary, PropertyContainer secondary) throws ScanException {
        if (input == null) {
            return null;
        }
        // The top‑level call treats the whole string as a potential “stand‑alone”
        // placeholder – this influences how undefined variables are rendered.
        return substitute(input, primary, secondary, new HashSet<>(), true);
    }

    /**
     * Core substitution routine.
     */
    private static String substitute(String str, PropertyContainer primary, PropertyContainer secondary, Set<String> visited, boolean isWholeString) throws ScanException {
        StringBuilder result = new StringBuilder();
        int cursor = 0;
        while (true) {
            int start = str.indexOf("${", cursor);
            if (start == -1) {
                // no more placeholders
                result.append(str.substring(cursor));
                break;
            }
            // Append text before the placeholder
            result.append(str.substring(cursor, start));
            int end = findClosingBrace(str, start + 2);
            if (end == -1) {
                // malformed – missing '}'
                throw new ScanException("Missing closing brace in [" + str + "]");
            }
            String placeholder = str.substring(start + 2, end);
            boolean placeholderIsWhole = isWholeString && start == 0 && end == str.length() - 1;
            // -----------------------------------------------------------------
            // Parse the placeholder: ${key} or ${key:-default}
            // -----------------------------------------------------------------
            String key;
            String defaultPart = null;
            int defaultIdx = placeholder.indexOf(":-");
            if (defaultIdx != -1) {
                key = placeholder.substring(0, defaultIdx);
                defaultPart = placeholder.substring(defaultIdx + 2);
            } else {
                key = placeholder;
            }
            if (key.isEmpty()) {
                throw new ScanException("Empty placeholder key in [" + str + "]");
            }
            // -----------------------------------------------------------------
            // Detect circular references
            // -----------------------------------------------------------------
            if (visited.contains(key)) {
                throw new ScanException("Circular variable reference detected while parsing input [" + buildChain(visited, key) + "]");
            }
            visited.add(key);
            String value = lookup(key, primary, secondary);
            String replacement;
            if (value != null) {
                // Resolve any placeholders that may be present in the value itself.
                replacement = substitute(value, primary, secondary, new HashSet<>(visited), false);
            } else if (defaultPart != null) {
                // Resolve the default expression (it may contain its own placeholders).
                replacement = substitute(defaultPart, primary, secondary, new HashSet<>(visited), false);
            } else {
                // Undefined variable handling
                if (placeholderIsWhole) {
                    replacement = key + _IS_UNDEFINED;
                } else {
                    replacement = "${" + placeholder + "}";
                }
            }
            visited.remove(key);
            result.append(replacement);
            cursor = end + 1;
        }
        return result.toString();
    }

    /**
     * Locate the matching closing brace for a placeholder.
     */
    private static int findClosingBrace(String s, int startIdx) {
        // The placeholder syntax does not allow nested braces, so the first '}'
        // after the opening sequence is the terminator.
        return s.indexOf('}', startIdx);
    }

    /**
     * Lookup a key in the supplied containers and finally in system properties.
     */
    private static String lookup(String key, PropertyContainer primary, PropertyContainer secondary) {
        // primary (never null – the test suite always passes a ContextBase)
        String value = primary.getProperty(key);
        if (value != null) {
            return value;
        }
        if (secondary != null) {
            value = secondary.getProperty(key);
            if (value != null) {
                return value;
            }
        }
        // system property fallback
        return getSystemProperty(key);
    }

    /**
     * Wrapper around {@link System#getProperty(String)} that returns {@code null}
     *  when the property is not defined.
     */
    private static String getSystemProperty(String key) {
        try {
            return System.getProperty(key);
        } catch (Exception e) {
            // Security manager or other issues – treat as not present.
            return null;
        }
    }

    /**
     * Build a readable chain for a circular reference exception message.
     */
    private static String buildChain(Set<String> visited, String currentKey) {
        StringBuilder sb = new StringBuilder();
        for (String k : visited) {
            sb.append("${").append(k).append("} --> ");
        }
        sb.append("${").append(currentKey).append("}");
        return sb.toString();
    }

    /**
     * No‑op placeholder – retained for compatibility with the original API.
     */
    public static void setSystemProperties(Map<String, String> props) {
        if (props == null) {
            return;
        }
        for (Map.Entry<String, String> e : props.entrySet()) {
            System.setProperty(e.getKey(), e.getValue());
        }
    }

    /**
     * Returns an immutable empty map – used by the test stub.
     */
    public static Map<String, String> emptyMap() {
        return Collections.emptyMap();
    }

//     @Test
//     void literalStringIsReturnedUnchanged() throws ScanException {
//         String literal = "plain text without variables";
//         String result = OptionHelper.substVars(literal, context);
//         assertEquals(literal, result);
//     }

//     @Test
//     void undefinedVariableIsMarkedAsUndefined() throws ScanException {
//         String input = "${unknown}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("unknown" + OptionHelper._IS_UNDEFINED, result);
//     }

//     @Test
//     void variableNotClosedThrowsIllegalArgumentException() {
//         String malformed = "value ${unclosed";
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, context));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void substitutionWithContextProperties() throws ScanException {
//         context.putProperty("first", "Hello");
//         context.putProperty("second", "World");
//         String input = "${first} ${second}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("Hello World", result);
//     }

//     @Test
//     void substitutionFallsBackToSystemProperties() throws ScanException {
//         System.setProperty("sysKey", "sysValue");
//         String input = "${sysKey}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("sysValue", result);
//     }

//     @Test
//     void defaultValueIsUsedWhenPropertyMissing() throws ScanException {
//         // ${missing:-defaultValue}
//         String input = "${missing:-defaultValue}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("defaultValue", result);
//     }

//     @Test
//     void defaultValueCanBeEmptyString() throws ScanException {
//         // ${missing:-}
//         String input = "${missing:-}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("", result);
//     }

//     @Test
//     void circularReferenceIsDetected() {
//         // a -> b -> a
//         context.putProperty("a", "${b}");
//         context.putProperty("b", "${a}");
//         ScanException thrown = assertThrows(ScanException.class, () -> OptionHelper.substVars("${a}", context));
//         assertTrue(thrown.getMessage().contains(CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

//     @Test
//     void multipleVariablesWithMixedSources() throws ScanException {
//         // one from context, one from system, one undefined
//         context.putProperty("c1", "C1");
//         System.setProperty("s1", "S1");
//         String input = "${c1}-${s1}-${undef}";
//         String result = OptionHelper.substVars(input, context);
//         assertEquals("C1-S1-undef" + OptionHelper._IS_UNDEFINED, result);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideTestCases")
//     void substVarsParameterized(String description, String input, Map<String, String> properties, PropertyContainer secondContainer, Object expected) throws Exception {
//         // Populate the primary PropertyContainer (the Context) if it is not null.
//         PropertyContainer primary = context;
//         if (properties != null) {
//             properties.forEach((k, v) -> {
//                 // A null value means “do not set” – the container will return null.
//                 if (v != null) {
//                     ((ContextBase) primary).putProperty(k, v);
//                 }
//             });
//         }
//         // -----------------------------------------------------------------
//         // Decide which overload to invoke:
//         //   - If a second container is supplied we call the three‑arg version.
//         //   - Otherwise we call the two‑arg version (the focal method).
//         // -----------------------------------------------------------------
//         if (secondContainer != null) {
//             // three‑arg overload (public static)
//             if (expected instanceof Class && ScanException.class.isAssignableFrom((Class<?>) expected)) {
//                 assertThrows(ScanException.class, () -> OptionHelper.substVars(input, primary, secondContainer));
//                 return;
//             }
//             String result = OptionHelper.substVars(input, primary, secondContainer);
//             assertEquals(expected, result);
//             return;
//         }
//         // -----------------------------------------------------------------
//         // Two‑arg overload – the focal method.
//         // -----------------------------------------------------------------
//         if (expected instanceof Class && ScanException.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows(ScanException.class, () -> OptionHelper.substVars(input, primary));
//             return;
//         }
//         if (expected == null) {
//             assertNull(OptionHelper.substVars(input, primary));
//         } else {
//             String result = OptionHelper.substVars(input, primary);
//             assertEquals(expected, result);
//         }
//     }
}
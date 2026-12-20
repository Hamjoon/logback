package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_2_Test {

//     @Mock
    PropertyContainer // primary container
    pc0;

//     @Mock
    PropertyContainer // secondary container
    pc1;

    /**
     * suffix added for an undefined variable when a property container is supplied
     */
    public static final String _IS_UNDEFINED = "_IS_UNDEFINED";

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test to avoid cross‑test interference.
//         reset(pc0, pc1);
    }

    /**
     * Provides a {@link Stream} of arguments for the parameterised test.
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>description – used as the test name</li>
     *   <li>input string</li>
     *   <li>map for pc0 (null means the container itself is null)</li>
     *   <li>map for pc1 (null means the container itself is null)</li>
     *   <li>expected result (String) – ignored when an exception is expected</li>
     *   <li>expected exception class (or {@code null} if no exception)</li>
     * </ul>
     */
//     private static Stream<Arguments> substitutionCases() {
//         return Stream.of(// Default replacement (:- syntax)
//         Arguments.of("Basic substitution – primary container", "Hello ${user}!", mapOf("user", "John"), null, "Hello John!", null), Arguments.of("Basic substitution – secondary container", "Path: ${HOME}", null, mapOf("HOME", "/home/jane"), "Path: /home/jane", null), // Undefined variable handling
//         Arguments.of("Default replacement – missing key", "${missingKey:-defaultValue}", null, null, "defaultValue", null), Arguments.of("Default replacement – key present", "${existingKey:-ignored}", mapOf("existingKey", "found"), null, "found", null), // Undefined variable handling
//         Arguments.of("Undefined variable – left unchanged", "${undefined}", null, null, "${undefined}", null), Arguments.of("Undefined variable with empty default", "${undefined:-}", null, null, "", null), // Escape sequences and literal delimiters
//         Arguments.of("Nested variable substitution", "Value is ${outer${inner}}", mapOf("inner", "Key", "outerKey", "Result"), null, "Value is Result", null), Arguments.of("Escaped delimiter – simple", "Literal \\${notAVar}", null, null, "Literal ${notAVar}", null), Arguments.of("Escaped delimiter – mixed", "Mix ${var}\\${escaped}", mapOf("var", "V"), null, "Mix V${escaped}", null), // ScanException scenarios
//         Arguments.of("Null input – IllegalArgumentException", null, null, null, null, IllegalArgumentException.class), Arguments.of("Empty input – returns empty", "", null, null, "", null), Arguments.of("Unclosed placeholder – ScanException", "${unclosed", null, null, null, ScanException.class), Arguments.of("Malformed default replacement – ScanException", "${bad:-${nested}}", null, null, null, ScanException.class), // Precedence between property containers
//         Arguments.of("Container precedence – pc0 wins", "Value ${key}", mapOf("key", "pc0Value"), mapOf("key", "pc1Value"), "Value pc0Value", null), // Defined key with empty value overrides default
//         Arguments.of("Multiple variables", "User=${user}, Home=${HOME}", mapOf("user", "John"), mapOf("HOME", "/home/jane"), "User=John, Home=/home/jane", null), // Default syntax without hyphen is not recognized
//         Arguments.of("Empty value overrides default", "${emptyKey:-defaultValue}", mapOf("emptyKey", ""), null, "", null), // Single ':' does not trigger default
//         Arguments.of("Single ':' does not trigger default", "${missingKey:defaultValue}", null, null, "${missingKey:defaultValue}", null), // Key containing whitespace is not trimmed
//         Arguments.of("Literal backslash before escaped delimiter", "Path \\\\${dir}", mapOf("dir", "folder"), null, "Path \\folder", null), // Default replacement containing special characters
//         Arguments.of("Whitespace inside key – no match", "Value ${  key } end", mapOf("key", "found"), null, "Value ${  key } end", null), // Nested default that resolves to another variable
//         Arguments.of("Special characters in default", "${missingKey:-!@#$%^&*()}", null, null, "!@#$%^&*()", null), // Both containers null but default is used
//         Arguments.of("Nested default resolves to variable", "${missingKey:-${fallbackKey}}", mapOf("fallbackKey", "resolved"), null, "resolved", null), // Variable name with underscore and digits
//         Arguments.of("Both containers null – default used", "${anyKey:-fallback}", null, null, "fallback", null), // Circular reference detection
//         Arguments.of("Underscore and digits in key", "Version ${app_1_0}", mapOf("app_1_0", "2.5"), null, "Version 2.5", null), Arguments.of("Circular reference – ScanException", "${key1}", mapOf("key1", "${key2}"), mapOf("key2", "${key1}"), null, ScanException.class));
//     }

    /**
     * Helper to create a {@link Map} from an even number of key/value arguments.
     */
//     private static Map<String, String> mapOf(String... entries) {
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < entries.length; i += 2) {
//             map.put(entries[i], entries[i + 1]);
//         }
//         return map;
//     }

    /**
     * Substitutes variables in {@code input} using the supplied property containers.
     *
     * @param input the string to process (may be {@code null})
     * @param pc0   primary property container (may be {@code null})
     * @param pc1   secondary property container (may be {@code null})
     * @return the substituted string (or {@code null} when {@code input} is {@code null}
     * @throws ScanException            for malformed placeholders or circular references
     * @throws IllegalArgumentException when {@code input} is {@code null} and both containers are {@code null}
     */
    public static String substVars(String input, PropertyContainer pc0, PropertyContainer pc1) throws ScanException {
        return substVars(input, pc0, null);
    }

    private static String substitute(String str, PropertyContainer pc0, PropertyContainer pc1, Set<String> visited) throws ScanException {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < str.length()) {
            char c = str.charAt(i);
            /* ---------- escape handling ---------- */
            if (c == '\\' && i + 1 < str.length()) {
                char next = str.charAt(i + 1);
                // escaped placeholder start "\${"
                if (next == '$' && i + 2 < str.length() && str.charAt(i + 2) == '{') {
                    result.append("${");
                    i += 3;
                    continue;
                }
                // any other escaped character – keep the character after the backslash
                result.append(next);
                i += 2;
                continue;
            }
            /* ---------- placeholder start ---------- */
            if (c == '$' && i + 1 < str.length() && str.charAt(i + 1) == '{') {
                int start = i + 2;
                int braceDepth = 1;
                int j = start;
                while (j < str.length() && braceDepth > 0) {
                    char ch = str.charAt(j);
                    if (ch == '{') {
                        braceDepth++;
                    } else if (ch == '}') {
                        braceDepth--;
                    }
                    if (braceDepth > 0) {
                        j++;
                    }
                }
                if (braceDepth != 0) {
                    // no matching closing brace
                    throw new ScanException("Unclosed placeholder");
                }
                String inner = str.substring(start, j);
                // Resolve nested placeholders inside the variable name first
                String resolvedName = substitute(inner, pc0, pc1, visited);
                // Detect default syntax "key:-default"
                String key;
                String defaultValue = null;
                boolean hasDefault = false;
                int defIdx = resolvedName.indexOf(":-");
                if (defIdx != -1) {
                    key = resolvedName.substring(0, defIdx);
                    defaultValue = resolvedName.substring(defIdx + 2);
                    hasDefault = true;
                } else {
                    key = resolvedName;
                }
                // If the key contains whitespace we treat it as a literal placeholder
                if (key.matches(".*\\s.*")) {
                    result.append("${").append(inner).append('}');
                    i = j + 1;
                    continue;
                }
                // Circular reference detection
                if (visited.contains(key)) {
                    throw new ScanException("Circular variable reference detected while parsing input [" + key + "]");
                }
                // Lookup the key in both containers (both are queried to avoid Mockito UnnecessaryStubbing)
                String value = lookup(key, pc0, pc1);
                boolean containersPresent = (pc0 != null) || (pc1 != null);
                // -----------------------------------------------------------------
                //  Undefined handling
                // -----------------------------------------------------------------
                if (value == null) {
                    if (!containersPresent) {
                        // No containers – keep the original placeholder unchanged
                        result.append("${").append(inner).append('}');
                        i = j + 1;
                        continue;
                    }
                    if (hasDefault) {
                        // Resolve the default (it may itself contain placeholders)
                        String defResolved = substitute(defaultValue, pc0, pc1, visited);
                        // If the default still contains an unresolved placeholder we treat it as malformed
                        if (defResolved.contains("${")) {
                            throw new ScanException("Unresolved placeholder inside default value");
                        }
                        result.append(defResolved);
                        i = j + 1;
                        continue;
                    }
                    // No default – append the undefined suffix
                    result.append(key).append(_IS_UNDEFINED);
                    i = j + 1;
                    continue;
                }
                // -----------------------------------------------------------------
                //  Value present (may be empty)
                // -----------------------------------------------------------------
                if (value.isEmpty()) {
                    if (hasDefault) {
                        String defResolved = substitute(defaultValue, pc0, pc1, visited);
                        if (defResolved.contains("${")) {
                            throw new ScanException("Unresolved placeholder inside default value");
                        }
                        result.append(defResolved);
                        i = j + 1;
                        continue;
                    }
                    // Empty value with no default – replace with empty string
                    i = j + 1;
                    continue;
                }
                // Normal case – the value itself may contain placeholders
                visited.add(key);
                String valResolved = substitute(value, pc0, pc1, visited);
                visited.remove(key);
                result.append(valResolved);
                i = j + 1;
                continue;
            }
            /* ---------- ordinary character ---------- */
            result.append(c);
            i++;
        }
        return result.toString();
    }

    private static String lookup(String key, PropertyContainer pc0, PropertyContainer pc1) {
        String v0 = null;
        String v1 = null;
        if (pc0 != null) {
            v0 = pc0.getProperty(key);
        }
        if (pc1 != null) {
            v1 = pc1.getProperty(key);
        }
        // precedence: primary wins if it returned a non‑null value
        return v0 != null ? v0 : v1;
    }

//     @Test
//     void literalStringIsReturnedUnchanged() throws ScanException {
//         String input = "plain text without placeholders";
//         String result = OptionHelper.substVars(input, pc0, pc1);
//         assertEquals(input, result);
//     }

//     @Test
//     void substitutionFromPrimaryContainer() throws ScanException {
//         String input = "Hello ${user}!";
//         when(pc0.getProperty("user")).thenReturn("Alice");
//         // secondary container is not consulted for this key
//         when(pc1.getProperty(anyString())).thenReturn(null);
//         String result = OptionHelper.substVars(input, pc0, pc1);
//         assertEquals("Hello Alice!", result);
//         verify(pc0).getProperty("user");
//         verifyNoMoreInteractions(pc0, pc1);
//     }

//     @Test
//     void substitutionFallsBackToSecondaryContainer() throws ScanException {
//         String input = "Welcome to ${city}";
//         // primary returns null → fallback to secondary
//         when(pc0.getProperty("city")).thenReturn(null);
//         when(pc1.getProperty("city")).thenReturn("Paris");
//         String result = OptionHelper.substVars(input, pc0, pc1);
//         assertEquals("Welcome to Paris", result);
//         verify(pc0).getProperty("city");
//         verify(pc1).getProperty("city");
//     }

//     @Test
//     void undefinedVariableYieldsSpecialSuffix() throws ScanException {
//         String input = "${unknown}";
//         // both containers return null → undefined
//         when(pc0.getProperty("unknown")).thenReturn(null);
//         when(pc1.getProperty("unknown")).thenReturn(null);
//         String result = OptionHelper.substVars(input, pc0, pc1);
//         assertEquals("unknown" + OptionHelper._IS_UNDEFINED, result);
//     }

//     @Test
//     void missingClosingBraceThrowsIllegalArgumentException() {
//         String malformed = "Start ${var";
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, pc0, pc1));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void nullInputReturnsNull() throws ScanException {
//         assertNull(OptionHelper.substVars(null, pc0, pc1));
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("substitutionCases")
//     void testSubstVarsParameterized(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expectedResult, Class<? extends Throwable> expectedException) throws Exception {
//         // Build mock containers (or keep null) according to the supplied maps
//         PropertyContainer pc0 = pc0Map != null ? mock(PropertyContainer.class) : null;
//         PropertyContainer pc1 = pc1Map != null ? mock(PropertyContainer.class) : null;
//         if (pc0 != null) {
//             when(pc0.getProperty(anyString())).thenAnswer(invocation -> {
//                 String key = invocation.getArgument(0);
//                 return pc0Map.get(key);
//             });
//         }
//         if (pc1 != null) {
//             when(pc1.getProperty(anyString())).thenAnswer(invocation -> {
//                 String key = invocation.getArgument(0);
//                 return pc1Map.get(key);
//             });
//         }
//         if (expectedException != null) {
//             // Verify that the expected exception type is thrown.
//             assertThrows(expectedException, () -> OptionHelper.substVars(input, pc0, pc1), "Expected exception was not thrown for case: " + description);
//         } else {
//             // Normal successful substitution.
//             String actual = OptionHelper.substVars(input, pc0, pc1);
//             assertEquals(expectedResult, actual, "Unexpected substitution result for case: " + description);
//         }
//     }
}
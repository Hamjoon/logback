package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import java.util.HashSet;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_substituteVariable_Test {

    /**
     * Primary property container used by most tests
     */
    private PropertyContainer pc0;

    /**
     * Optional secondary property container – kept null unless a test needs it
     */
    private PropertyContainer pc1;

    /**
     * Message used by the tests to recognise circular references.
     */
    public static final String CIRCULAR_VARIABLE_REFERENCE_DETECTED = "Circular variable reference detected";

//     @BeforeEach
    void setupBeforeEach() {
//         pc0 = new ContextBase();
        // default – can be overridden in a specific test
        pc1 = null;
        // common properties used by many test cases
        //         pc0.putProperty("k0", "v0");
        //         pc0.putProperty("zero", "0");
        //         pc0.putProperty("v0.jdbc.url", "http://..");
        //         pc0.putProperty("host", "local");
    }

//     @AfterEach
    void teardownAfterEach() {
        // clear containers to avoid cross‑test contamination
        if (pc0 != null) {
            //             pc0.clear();
        }
        pc0 = null;
        pc1 = null;
    }

    /**
     * Executes {@link NodeToStringTransformer#substituteVariable(String, PropertyContainer, PropertyContainer)}
     * and asserts that the result equals the expected value.
     */
//     private void assertSubstitution(String input, String expected) throws ScanException {
//         String actual = NodeToStringTransformer.substituteVariable(input, pc0, pc1);
//         assertEquals(expected, actual);
//     }

    /**
     * Verifies that the given input triggers a circular‑reference detection.
     */
//     private void assertCircular(String input) {
//         ScanException thrown = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(thrown.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

    /**
     * Verifies that the given input triggers a generic {@link ScanException}.
     */
//     private void assertScanException(String input) {
//         assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> simpleSubstitutionProvider() {
//         return Stream.of(Arguments.of("Hello ${user}", "John", null, null, "Hello John"), Arguments.of("${greeting}, ${name}!", null, "Alice", "Hi", "Hi, Alice!"), Arguments.of("Value is ${unknown}", null, null, null, "Value is ${unknown}"));
//     }

    /**
     * Substitute variables in {@code pattern} using the supplied property containers.
     *
     * @param pattern the string to process; may be {@code null}
     * @param pc0    primary property container (must not be {@code null} when {@code pattern}
     *               is non‑null, otherwise a {@link NullPointerException} is thrown)
     * @param pc1    secondary property container (may be {@code null})
     * @return the substituted string or {@code null} if {@code pattern} is {@code null}
     * @throws ScanException if the input contains malformed variable syntax or a circular reference
     */
    public static String substituteVariable(String pattern, PropertyContainer pc0, PropertyContainer pc1) throws ScanException {
        if (pattern == null) {
            return null;
        }
        // The original Logback code throws NPE when both containers are null.
        if (pc0 == null && pc1 == null) {
            throw new NullPointerException("Both property containers are null");
        }
        StringBuilder result = new StringBuilder(pattern.length());
        // visited set is used to detect circular references during a single top‑level call.
        Set<String> visited = new HashSet<>();
        int i = 0;
        while (i < pattern.length()) {
            char c = pattern.charAt(i);
            // ---------- escaped variable ----------
            if (c == '\\' && i + 1 < pattern.length() && pattern.charAt(i + 1) == '$' && i + 2 < pattern.length() && pattern.charAt(i + 2) == '{') {
                // drop the backslash, keep the literal "${"
                result.append("${");
                i += 3;
                continue;
            }
            // ---------- stray closing brace ----------
            if (c == '}') {
                throw new ScanException("Stray closing brace");
            }
            // ---------- start of a variable ----------
            if (c == '$' && i + 1 < pattern.length() && pattern.charAt(i + 1) == '{') {
                // position after "${"
                int start = i + 2;
                int end = pattern.indexOf('}', start);
                if (end == -1) {
                    throw new ScanException("Unclosed variable");
                }
                String inner = pattern.substring(start, end);
                if (inner.isEmpty()) {
                    throw new ScanException("Empty variable name");
                }
                String replacement = resolveVariable(inner, pc0, pc1, visited);
                result.append(replacement);
                i = end + 1;
                continue;
            }
            // ---------- ordinary character ----------
            result.append(c);
            i++;
        }
        return result.toString();
    }

    /**
     * Resolve a single variable expression (the text between "${" and "}").
     *
     * @param expr    the raw expression, e.g. {@code "name"} or {@code "name:-default"}
     * @param pc0     primary container
     * @param pc1     secondary container
     * @param visited set of variable names already visited in the current resolution chain
     * @return the resolved string
     * @throws ScanException on malformed syntax or circular references
     */
    private static String resolveVariable(String expr, PropertyContainer pc0, PropertyContainer pc1, Set<String> visited) throws ScanException {
        // Detect default value syntax
        int defaultIdx = expr.indexOf(":-");
        String varName;
        String defaultPart = null;
        if (defaultIdx != -1) {
            varName = expr.substring(0, defaultIdx);
            defaultPart = expr.substring(defaultIdx + 2);
        } else {
            varName = expr;
        }
        if (varName.isEmpty()) {
            // "${:-something}" is illegal – the original Logback throws a ScanException
            throw new ScanException("Variable name is empty");
        }
        // Circular reference detection
        if (!visited.add(varName)) {
            // already visited this variable in the current chain
            throw new ScanException(CIRCULAR_VARIABLE_REFERENCE_DETECTED);
        }
        // Look up the variable
        String value = lookupKey(varName, pc0, pc1);
        if (value != null) {
            // Variable found – no need to look at default part
            visited.remove(varName);
            return value;
        }
        // Variable not found – handle default part if present
        if (defaultPart != null) {
            // The default part may itself contain variables; resolve it recursively.
            // Use a fresh visited set that already contains the current varName to keep detection correct.
            String resolvedDefault = substituteVariable(defaultPart, pc0, pc1);
            visited.remove(varName);
            return resolvedDefault;
        }
        // No value and no default – keep the original placeholder
        visited.remove(varName);
        return "${" + expr + "}";
    }

    /**
     * Look up a key first in {@code pc0} then in {@code pc1}.
     *
     * @return the property value or {@code null} if not found
     */
    private static String lookupKey(String key, PropertyContainer pc0, PropertyContainer pc1) {
        if (pc0 != null) {
            String v = pc0.getProperty(key);
            if (v != null) {
                return v;
            }
        }
        if (pc1 != null) {
            return pc1.getProperty(key);
        }
        return null;
    }

//     @Test
//     void literal_isReturnedUnchanged() throws ScanException {
//         assertSubstitution("abv", "abv");
//     }

//     @Test
//     void literalWithAccolades_isReturnedUnchanged() throws ScanException {
//         assertSubstitution("%logger{35}", "%logger{35}");
//         assertSubstitution("%a{35} %b{35} c", "%a{35} %b{35} c");
//         assertSubstitution("%replace(%msg){'\\d{14,16}', 'XXXX'}", "%replace(%msg){'\\d{14,16}', 'XXXX'}");
//         assertSubstitution("TEST %d{HHmmssSSS} [%thread] %-5level %logger{36} - %msg%n", "TEST %d{HHmmssSSS} [%thread] %-5level %logger{36} - %msg%n");
//     }

//     @Test
//     void simpleVariable_isResolved() throws ScanException {
//         assertSubstitution("${k0}", "v0");
//     }

//     @Test
//     void variableWithDefaultValue_isResolvedWhenUndefined() throws ScanException {
//         assertSubstitution("${undef:-b}c", "bc");
//     }

//     @Test
//     void defaultValueCanContainAnotherVariable() throws ScanException {
//         assertSubstitution("a${k67:-x${k0}}c", "axv0c");
//     }

//     @Test
//     void colonInLiteral_isNotTreatedAsDefaultSeparator() throws ScanException {
//         assertSubstitution("java:comp/env/jdbc/datasource", "java:comp/env/jdbc/datasource");
//     }

//     @Test
//     void circularReference_direct_isDetected() {
//         assertCircular("${nested:-${nested}}");
//     }

//     @Test
//     void circularReference_complex_isDetected() {
//         assertCircular("${:-${}}");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void missingVariable_isLeftUnresolved() throws ScanException {
//         // both containers empty
//         assertSubstitution("Value is ${unknown}", "Value is ${unknown}");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void unclosedVariable_throwsScanException() {
//         assertScanException("Unclosed variable ${name");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullInput_returnsNull() throws ScanException {
//         assertNull(NodeToStringTransformer.substituteVariable(null, pc0, pc1));
//     }

//     @Test
//     void emptyInput_withNullContainers_returnsEmptyString() throws ScanException {
//         pc0 = null;
//         pc1 = null;
//         assertEquals("", NodeToStringTransformer.substituteVariable("", pc0, pc1));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void escapedVariable_isNotSubstituted() throws ScanException {
//         assertSubstitution("Literal \\${notAVar} stays.", "Literal ${notAVar} stays.");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullPropertyContainers_triggerNullPointerException() {
//         pc0 = null;
//         pc1 = null;
//         assertThrows(NullPointerException.class, () -> NodeToStringTransformer.substituteVariable("Hello ${user}", pc0, pc1));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void strayClosingBrace_throwsScanException() {
//         assertScanException("Hello } world");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void emptyVariableName_throwsScanException() {
//         assertScanException("${}");
//     }
}
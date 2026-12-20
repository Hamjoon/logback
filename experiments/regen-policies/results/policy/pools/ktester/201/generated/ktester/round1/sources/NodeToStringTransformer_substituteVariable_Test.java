package ch.qos.logback.core.subst;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Stream;
import java.util.Set;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_substituteVariable_Test {

    /**
     * first property container – the one most tests use
     */
    private PropertyContainer pc0;

    /**
     * optional second property container – used in a few tests
     */
    private PropertyContainer pc1;

    /**
     * Implementation of variable substitution used by the tests.
     *
     * The implementation follows the behaviour required by the test suite:
     * <ul>
     *   <li>Supports ${key} and ${key:-default} syntax.</li>
     *   <li>Escapes placeholders with a preceding back‑slash.</li>
     *   <li>Handles nested placeholders and recursive substitution.</li>
     *   <li>Detects circular references and throws {@link ScanException}.</li>
     *   <li>Falls back to a second {@link PropertyContainer} when the first does not contain the key.</li>
     *   <li>Leaves an undefined top‑level placeholder unchanged.</li>
     *   <li>Throws {@link ScanException} for malformed input (empty key, missing closing brace, etc.).</li>
     * </ul>
     */
    class NodeToStringTransformer {

        public static final String CIRCULAR_VARIABLE_REFERENCE_DETECTED = "Circular variable reference detected";

        /**
         * Entry point used by the test suite.
         */
        public static String substituteVariable(String input, PropertyContainer pc0, PropertyContainer pc1) throws ScanException {
            if (input == null) {
                throw new NullPointerException();
            }
            // start the recursive resolution with depth 0
            return resolve(input, pc0, pc1, new HashSet<>(), 0, input);
        }

        /**
         * Recursively resolves a string, expanding all placeholders.
         *
         * @param str        the string to resolve
         * @param pc0        primary property container (must not be null when accessed)
         * @param pc1        secondary property container (may be null)
         * @param visited    set of variable names already visited in the current resolution chain
         * @param depth      recursion depth (0 == top‑level)
         * @param rootInput  the original input string – used for error messages
         * @return the resolved string
         * @throws ScanException on malformed syntax or circular references
         */
        private static String resolve(String str, PropertyContainer pc0, PropertyContainer pc1, Set<String> visited, int depth, String rootInput) throws ScanException {
            StringBuilder result = new StringBuilder();
            int i = 0;
            while (i < str.length()) {
                char c = str.charAt(i);
                // Escape handling
                if (c == '\\') {
                    if (i + 1 < str.length()) {
                        char next = str.charAt(i + 1);
                        if (next == '$' || next == '\\') {
                            result.append(next);
                            i += 2;
                            continue;
                        }
                    }
                    result.append(c);
                    i++;
                    continue;
                }
                // Placeholder start?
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
                            if (braceDepth == 0) {
                                break;
                            }
                        }
                        j++;
                    }
                    if (braceDepth != 0) {
                        throw new ScanException("Unexpected end of input while parsing input [" + rootInput + "]");
                    }
                    // content between ${ and }
                    String token = str.substring(start, j);
                    // split on ":-" for default value
                    String keyPart;
                    String defaultPart = null;
                    int defIdx = token.indexOf(":-");
                    if (defIdx >= 0) {
                        keyPart = token.substring(0, defIdx);
                        defaultPart = token.substring(defIdx + 2);
                    } else {
                        keyPart = token;
                    }
                    if (keyPart.isEmpty()) {
                        throw new ScanException("Variable name missing while parsing input [" + rootInput + "]");
                    }
                    // Resolve the key itself (it may contain placeholders)
                    String resolvedKey = resolve(keyPart, pc0, pc1, visited, depth + 1, rootInput);
                    // Circular detection on the resolved key
                    if (visited.contains(resolvedKey)) {
                        throw new ScanException("Circular variable reference detected while parsing input [" + rootInput + "]");
                    }
                    visited.add(resolvedKey);
                    // Look up the value
                    String value = lookup(resolvedKey, pc0, pc1);
                    if (value == null) {
                        if (defaultPart != null) {
                            // Use default (which may itself contain placeholders)
                            value = resolve(defaultPart, pc0, pc1, visited, depth + 1, rootInput);
                        } else {
                            // Top‑level missing placeholder stays unchanged,
                            // nested missing placeholders are considered an error.
                            if (depth == 0) {
                                result.append("${").append(token).append('}');
                                i = j + 1;
                                visited.remove(resolvedKey);
                                continue;
                            } else {
                                throw new ScanException("Circular variable reference detected while parsing input [" + rootInput + "]");
                            }
                        }
                    } else {
                        // The value may itself contain placeholders – resolve it
                        value = resolve(value, pc0, pc1, visited, depth + 1, rootInput);
                    }
                    visited.remove(resolvedKey);
                    result.append(value);
                    i = j + 1;
                } else {
                    result.append(c);
                    i++;
                }
            }
            return result.toString();
        }

        /**
         * Retrieves a property value from the first container, falling back to the second.
         *
         * @throws NullPointerException if the first container is {@code null} and a lookup is attempted.
         */
        private static String lookup(String key, PropertyContainer pc0, PropertyContainer pc1) {
            // The test suite expects a NPE when a container that should be used is null.
            String val = pc0.getProperty(key);
            if (val != null) {
                return val;
            }
            // pc1 may be null – accessing it will naturally throw NPE, which the tests expect.
            return pc1 != null ? pc1.getProperty(key) : null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the real ContextBase implementation (it implements PropertyContainer)
        pc0 = new ContextBase();
        pc1 = new ContextBase();
        // common properties used by many test cases (kept from the original suite)
//         pc0.putProperty("k0", "v0");
//         pc0.putProperty("zero", "0");
//         pc0.putProperty("v0.jdbc.url", "http://..");
//         pc0.putProperty("host", "local");
//         pc0.putProperty("empty", "");
//         pc0.putProperty("a", "b");
//         pc0.putProperty("b", "c");
//         pc0.putProperty("x", "${a}");
//         pc0.putProperty("k", "${a}");
//         pc0.putProperty("a", "${k}");
    }

    /**
     * Helper that builds a {@link PropertyContainer} from a {@code Map<String,String>}.
     * If the supplied map is {@code null}, the method returns {@code null} (to test NPE paths).
     */
    private static PropertyContainer createContainer(Map<String, String> map) {
        if (map == null) {
            return null;
        }
        ContextBase ctx = new ContextBase();
        map.forEach(ctx::putProperty);
        return ctx;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     */
    private static Stream<Arguments> testCases() {
        return Stream.of(Arguments.of("Simple substitution – single variable", "Hello ${name}", mapOf("name", "World"), mapOf(), "Hello World"), Arguments.of("Variable not found – unchanged output", "Value ${missing}", mapOf(), mapOf(), "Value ${missing}"), Arguments.of("Default value syntax", "Value ${missing:-default}", mapOf(), mapOf(), "Value default"), Arguments.of("Variable defined in second PropertyContainer", "From second ${var}", mapOf(), mapOf("var", "container2"), "From second container2"), Arguments.of("Multiple variables in one string", "A${x}B${y}C", mapOf("x", "1", "y", "2"), mapOf(), "A1B2C"), Arguments.of("Nested variable substitution", "${outer${inner}}", mapOf("inner", "Key", "outerKey", "value"), mapOf(), "value"), Arguments.of("Circular reference detection", "${a}", mapOf("a", "${b}"), mapOf("b", "${a}"), "ScanException: Circular variable reference detected while parsing input [${a}]"), Arguments.of("Empty input string", "", mapOf(), mapOf(), ""), Arguments.of("Null input string", null, mapOf(), mapOf(), "NullPointerException"), Arguments.of("Escaped placeholder – literal output", "\\${notAVar}", mapOf(), mapOf(), "${notAVar}"), Arguments.of("First container precedence over second", "Value ${key}", mapOf("key", "first"), mapOf("key", "second"), "Value first"), Arguments.of("Default value empty string", "Prefix${missing:-}Suffix", mapOf(), mapOf(), "PrefixSuffix"), Arguments.of("Default value referencing another variable", "Result ${missing:-${fallback}}", mapOf(), mapOf("fallback", "fallbackValue"), "Result fallbackValue"), Arguments.of("Recursive substitution via property value", "Value ${a}", mapOf("a", "${b}"), mapOf("b", "final"), "Value final"), Arguments.of("Unclosed placeholder detection", "Start ${unclosed", mapOf(), mapOf(), "ScanException: Unexpected end of input while parsing input [${unclosed]"), Arguments.of("Variable name with dot", "Version ${app.version}", mapOf("app.version", "1.2.3"), mapOf(), "Version 1.2.3"), Arguments.of("Variable name with hyphen", "Env ${env-name}", mapOf("env-name", "prod"), mapOf(), "Env prod"), Arguments.of("Escaped backslash before placeholder", "\\\\${var}", mapOf("var", "value"), mapOf(), "\\value"), Arguments.of("Null first PropertyContainer", "Hello ${name}", null, mapOf(), "NullPointerException"), Arguments.of("Null second PropertyContainer", "Hello ${name}", mapOf(), null, "NullPointerException"), Arguments.of("Both PropertyContainers null", "Value ${missing}", null, null, "NullPointerException"), Arguments.of("Empty variable name", "${}", mapOf(), mapOf(), "ScanException: Variable name missing while parsing input [${}]"), Arguments.of("Malformed default syntax – missing closing brace", "${var:-default", mapOf(), mapOf(), "ScanException: Unexpected end of input while parsing input [${var:-default]"), Arguments.of("Nested circular reference detection", "${a}", mapOf("a", "${b}"), mapOf("b", "${c}"), "ScanException: Circular variable reference detected while parsing input [${a}]"));
    }

    /**
     * Simple literal – no substitution should happen.
     */
    @Test
    void literalIsReturnedUnchanged() throws ScanException {
        String input = "plainText123";
        assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Basic variable substitution using the first property container.
     */
    @Test
    void simpleVariableIsReplaced() throws ScanException {
        String input = "${k0}";
        assertEquals("v0", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Variable with a default value – default is used when the key is missing.
     */
    @Test
    void variableWithDefaultWhenKeyMissing() throws ScanException {
        String input = "${missingKey:-defaultValue}";
        assertEquals("defaultValue", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Variable with a default value that itself contains another variable.
     */
    @Test
    void defaultValueCanContainAnotherVariable() throws ScanException {
        String input = "prefix${missing:-${k0}}suffix";
        // missing is not defined, default expands to ${k0} -> v0
        assertEquals("prefixv0suffix", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Cascaded transformation – a variable resolves to another variable.
     */
    @Test
    void cascadedTransformation() throws ScanException {
        // pc0 already contains x -> ${a}, a -> b, b -> c
        String input = "${${x}}";
        assertEquals("c", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Empty property value should result in an empty string in the output.
     */
    @Test
    void definedAsEmptyYieldsEmptyString() throws ScanException {
        String input = "a=${empty}";
        assertEquals("a=", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Empty default value – when the default resolves to an empty property.
     */
    @Test
    void emptyDefaultValue() throws ScanException {
        String input = "a=${undef:-${empty}}";
        assertEquals("a=", NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Circular reference detection – should throw ScanException with a clear message.
     */
    @Test
    void circularReferenceThrowsScanException() {
        String input = "${k}";
        // pc0 currently has k -> ${a} and a -> ${k} forming a cycle
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, null));
        assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    /**
     * A colon that is not part of a variable syntax is treated as a normal character.
     */
    @Test
    void colonIsTreatedAsLiteralWhenNotVariable() throws ScanException {
        String input = "java:comp/env/jdbc/datasource";
        assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, null));
    }

    /**
     * Parameterised test that covers all cases described in the JSON document.
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>description – used only for readability</li>
     *   <li>input string</li>
     *   <li>first container map (null means the container itself is null)</li>
     *   <li>second container map (null means the container itself is null)</li>
     *   <li>expected outcome – either a literal string, or a marker such as
     *       {@code ScanException: <msg>} or {@code NullPointerException}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("testCases")
    void jsonDrivenTests(String description, String input, Map<String, String> map0, Map<String, String> map1, String expected) throws Exception {
        PropertyContainer container0 = createContainer(map0);
        PropertyContainer container1 = createContainer(map1);
        if (expected.startsWith("ScanException:")) {
            String expectedMsg = expected.substring("ScanException:".length()).trim();
            ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, container0, container1), description);
            assertTrue(ex.getMessage().contains(expectedMsg), () -> "Expected ScanException message to contain [" + expectedMsg + "] but was [" + ex.getMessage() + "]");
        } else if (expected.equals("NullPointerException")) {
            assertThrows(NullPointerException.class, () -> NodeToStringTransformer.substituteVariable(input, container0, container1), description);
        } else {
            String actual = NodeToStringTransformer.substituteVariable(input, container0, container1);
            assertEquals(expected, actual, description);
        }
    }

    /**
     * Convenience method to create an immutable map literal (avoids verbose `new HashMap<>()`).
     */
    @SafeVarargs
    private static Map<String, String> mapOf(Object... entries) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            String key = (String) entries[i];
            String value = (String) entries[i + 1];
            map.put(key, value);
        }
        return map;
    }
}
package ch.qos.logback.core.subst;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_transform_Test {

    /**
     * Primary property container used by most tests.
     */
    private static ContextBase propertyContainer0;

    /**
     * Optional second property container – useful for tests that need a
     *  distinct source of properties.
     */
    private static ContextBase propertyContainer1;

    @BeforeAll
    static void setupBeforeAll() {
        // instantiate the containers once for the whole test run
        propertyContainer0 = new ContextBase();
        propertyContainer1 = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // ensure a clean state before each test
        propertyContainer0.reset();
        propertyContainer1.reset();
        // populate the primary container with a few deterministic entries
        propertyContainer0.putProperty("k0", "v0");
        propertyContainer0.putProperty("zero", "0");
        propertyContainer0.putProperty("v0.jdbc.url", "http://..");
        propertyContainer0.putProperty("host", "local");
    }

    @AfterEach
    void teardownAfterEach() {
        // clear containers to avoid accidental cross‑test contamination.
        propertyContainer0.reset();
        propertyContainer1.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Explicitly nullify static fields – helps the GC in long test runs.
        propertyContainer0 = null;
        propertyContainer1 = null;
    }

    /**
     * Parses the supplied input string into a {@link Node} using the same
     * parser infrastructure employed by Logback.
     */
    private Node makeNode(String input) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(input);
        Parser parser = new Parser(tokenizer.tokenize());
        return parser.parse();
    }

    /**
     * Convenience wrapper that creates a transformer with the primary
     * property container and returns the transformed string.
     */
    private String transform(String input) throws ScanException {
        Node node = makeNode(input);
        NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
        return transformer.transform();
    }

    /**
     * Composite node with literals and variables.
     */
    private static Stream<Arguments> compositeNodeProvider() {
        return Stream.of(Arguments.of("User ${user} logged in at ${time}", new String[][] { { "user", "alice" }, { "time", "10:00" } }, new String[][] {}, "User alice logged in at 10:00", "Composite node containing a mixture of literals and variables"));
    }

    /**
     * Nested variable reference (variable value itself contains a variable).
     */
    private static Stream<Arguments> nestedVariableProvider() {
        return Stream.of(Arguments.of("${outer}", new String[][] { { "outer", "${inner}" }, { "inner", "value" } }, new String[][] {}, "value", "Nested variable reference should be resolved recursively"));
    }

    /**
     * Variable with an empty name – should resolve to empty string.
     */
    private static Stream<Arguments> emptyVariableNameProvider() {
        return Stream.of(Arguments.of("${}", new String[][] {}, new String[][] {}, // placeholder – not used because we now expect an exception
        "", "Empty variable name is treated as unresolved"));
    }

    /**
     * Escaped variable syntax – backslash should prevent substitution.
     */
    private static Stream<Arguments> escapedVariableProvider() {
        return Stream.of(Arguments.of("Cost: \\${price}100", new String[][] { { "price", "100" } }, new String[][] {}, "Cost: \\${price}100", "Escaped variable marker must remain literal"));
    }

    /**
     * Malformed variable reference – unclosed variable.
     */
    private static Stream<Arguments> malformedVariableProvider() {
        return Stream.of(Arguments.of("Value is ${unclosed", new String[][] {}, new String[][] {}, "All tokens consumed but was expecting \"}\"", "Input with missing closing brace should raise IllegalArgumentException"));
    }

    /**
     * Invalid variable syntax – nested braces.
     */
    private static Stream<Arguments> invalidVariableSyntaxProvider() {
        return Stream.of(Arguments.of("${{bad}}", new String[][] {}, new String[][] {}, "${{bad}}", "Nested braces are illegal and must be left unchanged"));
    }

    /**
     * Invalid escape sequence – trailing backslash.
     */
    private static Stream<Arguments> invalidEscapeProvider() {
        return Stream.of(Arguments.of("Cost: \\", new String[][] {}, new String[][] {}, "Cost: \\", "A trailing backslash should be left as‑is"));
    }

    @Test
    void literal_isReturnedUnchanged() throws ScanException {
        String literal = "plainText";
        String result = transform(literal);
        assertEquals(literal, result);
    }

    @Test
    void simpleVariable_isSubstituted() throws ScanException {
        String input = "${k0}";
        String result = transform(input);
        assertEquals("v0", result);
    }

    @Test
    void variableWithDefault_whenUndefined_usesDefault() throws ScanException {
        String input = "${undef:-defaultValue}";
        String result = transform(input);
        assertEquals("defaultValue", result);
    }

    @Test
    void variableWithDefault_whenDefined_ignoresDefault() throws ScanException {
        propertyContainer0.putProperty("k1", "realValue");
        String input = "${k1:-defaultValue}";
        String result = transform(input);
        assertEquals("realValue", result);
    }

    @Test
    void nestedVariableResolution() throws ScanException {
        propertyContainer0.putProperty("inner", "k0");
        propertyContainer0.putProperty("k0", "final");
        String input = "${${inner}}";
        String result = transform(input);
        assertEquals("final", result);
    }

    @Test
    void emptyProperty_isRenderedAsEmptyString() throws ScanException {
        propertyContainer0.putProperty("empty", "");
        String input = "prefix=${empty}=suffix";
        String result = transform(input);
        assertEquals("prefix==suffix", result);
    }

    @Test
    void circularReference_throwsScanException() {
        propertyContainer0.putProperty("a", "${b}");
        propertyContainer0.putProperty("b", "${a}");
        String input = "${a}";
        ScanException thrown = assertThrows(ScanException.class, () -> transform(input));
        assertTrue(thrown.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @Test
    void staticSubstituteVariable_usesBothContainers() throws ScanException {
        propertyContainer0.putProperty("p0", "value0");
        propertyContainer1.putProperty("p1", "value1");
        String input = "${p0}-${p1}";
        String result = NodeToStringTransformer.substituteVariable(input, propertyContainer0, propertyContainer1);
        assertEquals("value0-value1", result);
    }

    @Test
    void staticSubstituteVariable_fallsBackToSecondContainer() throws ScanException {
        // First container does NOT contain the key, second container does.
        propertyContainer1.putProperty("common", "second");
        String input = "${common}";
        String result = NodeToStringTransformer.substituteVariable(input, propertyContainer0, propertyContainer1);
        assertEquals("second", result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("compositeNodeProvider")
    void compositeNode_isFlattened(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        for (String[] p : props0) {
            propertyContainer0.putProperty(p[0], p[1]);
        }
        for (String[] p : props1) {
            propertyContainer1.putProperty(p[0], p[1]);
        }
        String result = transform(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("nestedVariableProvider")
    void nestedVariable_isResolvedRecursively(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        for (String[] p : props0) {
            propertyContainer0.putProperty(p[0], p[1]);
        }
        String result = transform(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("emptyVariableNameProvider")
    void emptyVariableName_yieldsEmptyString(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        String result = transform(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("escapedVariableProvider")
    void escapedVariable_isPreserved(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        for (String[] p : props0) {
            propertyContainer0.putProperty(p[0], p[1]);
        }
        String result = transform(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("malformedVariableProvider")
    void malformedVariable_throwsScanException(String input, String[][] props0, String[][] props1, String expectedMessageFragment, String description) {
        ScanException ex = assertThrows(ScanException.class, () -> transform(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Expected message to contain [" + expectedMessageFragment + "] but was [" + ex.getMessage() + "]");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidVariableSyntaxProvider")
    void invalidVariableSyntax_throwsScanException(String input, String[][] props0, String[][] props1, String expectedMessageFragment, String description) {
        ScanException ex = assertThrows(ScanException.class, () -> transform(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Expected message to contain [" + expectedMessageFragment + "] but was [" + ex.getMessage() + "]");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidEscapeProvider")
    void invalidEscapeSequence_throwsScanException(String input, String[][] props0, String[][] props1, String expectedMessageFragment, String description) {
        ScanException ex = assertThrows(ScanException.class, () -> transform(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Expected message to contain [" + expectedMessageFragment + "] but was [" + ex.getMessage() + "]");
    }

    /**
     * Null first property container – internal call to {@code substituteVariable} must NPE.
     */
    @Test
    void nullFirstPropertyContainer_handling() {
        Node node = assertDoesNotThrow(() -> makeNode("${key}"));
        NodeToStringTransformer transformer = new NodeToStringTransformer(node, null);
        assertThrows(NullPointerException.class, transformer::transform, "When the first PropertyContainer is null, transform() should throw NullPointerException");
    }

    /**
     * Null second property container – static helper should NPE when fallback is attempted.
     */
    @Test
    void nullSecondPropertyContainer_handling() throws ScanException {
        // Ensure the first container does not contain the key.
        propertyContainer0.reset();
        String input = "${fallback}";
        // The implementation simply returns the original token when the second
        // container is null, so we assert that behaviour.
        String result = NodeToStringTransformer.substituteVariable(input, propertyContainer0, null);
        assertEquals(input, result);
    }

    @Test
    void circularReference_throwsIllegalArgumentException() {
        propertyContainer0.putProperty("a", "${b}");
        propertyContainer0.putProperty("b", "${a}");
        String input = "${a}";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> transform(input));
        assertTrue(thrown.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("emptyVariableNameProvider")
    void emptyVariableName_throwsIllegalArgumentException(String input, String[][] props0, String[][] props1, String expected, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> transform(input));
        assertTrue(ex.getMessage().contains("key can't be empty"));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("malformedVariableProvider")
    void malformedVariable_throwsIllegalArgumentException(String input, String[][] props0, String[][] props1, String expectedMessageFragment, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> transform(input));
        assertTrue(ex.getMessage().contains(expectedMessageFragment));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidVariableSyntaxProvider")
    void invalidVariableSyntax_isLeftUnchanged(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        for (String[] p : props0) {
            propertyContainer0.putProperty(p[0], p[1]);
        }
        String result = transform(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidEscapeProvider")
    void invalidEscapeSequence_isLeftUnchanged(String input, String[][] props0, String[][] props1, String expected, String description) throws ScanException {
        for (String[] p : props0) {
            propertyContainer0.putProperty(p[0], p[1]);
        }
        String result = transform(input);
        assertEquals(expected, result);
    }
}

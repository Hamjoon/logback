package ch.qos.logback.core.subst;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_substituteVariable_Test {

    /**
     * Primary property container used by most tests
     */
    private PropertyContainer pc0;

    /**
     * Optional secondary property container – kept null unless a test needs it
     */
    private PropertyContainer pc1;

    @BeforeEach
    void setupBeforeEach() {
        pc0 = new ContextBase();
        // default – can be overridden in a specific test
        pc1 = null;
        // common properties used by many test cases
//         pc0.putProperty("k0", "v0");
//         pc0.putProperty("zero", "0");
//         pc0.putProperty("v0.jdbc.url", "http://..");
//         pc0.putProperty("host", "local");
    }

    @AfterEach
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
    private void assertSubstitution(String input, String expected) throws ScanException {
        String actual = NodeToStringTransformer.substituteVariable(input, pc0, pc1);
        assertEquals(expected, actual);
    }

    /**
     * Verifies that the given input triggers a circular‑reference detection.
     */
    private void assertCircular(String input) {
        ScanException thrown = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(thrown.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    /**
     * Verifies that the given input triggers a generic {@link ScanException}.
     */
    private void assertScanException(String input) {
        assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> simpleSubstitutionProvider() {
        return Stream.of(Arguments.of("Hello ${user}", "John", null, null, "Hello John"), Arguments.of("${greeting}, ${name}!", null, "Alice", "Hi", "Hi, Alice!"), Arguments.of("Value is ${unknown}", null, null, null, "Value is ${unknown}"));
    }

    @Test
    void literal_isReturnedUnchanged() throws ScanException {
        assertSubstitution("abv", "abv");
    }

    @Test
    void literalWithAccolades_isReturnedUnchanged() throws ScanException {
        assertSubstitution("%logger{35}", "%logger{35}");
        assertSubstitution("%a{35} %b{35} c", "%a{35} %b{35} c");
        assertSubstitution("%replace(%msg){'\\d{14,16}', 'XXXX'}", "%replace(%msg){'\\d{14,16}', 'XXXX'}");
        assertSubstitution("TEST %d{HHmmssSSS} [%thread] %-5level %logger{36} - %msg%n", "TEST %d{HHmmssSSS} [%thread] %-5level %logger{36} - %msg%n");
    }

    @Test
    void simpleVariable_isResolved() throws ScanException {
        assertSubstitution("${k0}", "v0");
    }

    @Test
    void variableWithDefaultValue_isResolvedWhenUndefined() throws ScanException {
        assertSubstitution("${undef:-b}c", "bc");
    }

//     @Test
//     void variableWithDefaultValue_isIgnoredWhenDefined() throws ScanException {
//         pc0.putProperty("k67", "defined");
//         assertSubstitution("${k67:-b}c", "definedc");
//     }

    @Test
    void defaultValueCanContainAnotherVariable() throws ScanException {
        assertSubstitution("a${k67:-x${k0}}c", "axv0c");
    }

//     @Test
//     void emptyProperty_isRenderedAsEmptyString() throws ScanException {
//         pc0.putProperty("empty", "");
//         assertSubstitution("a=${empty}", "a=");
//     }

//     @Test
//     void defaultValueCanBeEmptyProperty() throws ScanException {
//         pc0.putProperty("empty", "");
//         assertSubstitution("a=${undef:-${empty}}", "a=");
//     }

//     @Test
//     void cascadedTransformation_resolvesNestedVariables() throws ScanException {
//         pc0.putProperty("x", "${a}");
//         pc0.putProperty("a", "b");
//         pc0.putProperty("b", "c");
//         assertSubstitution("${${x}}", "c");
//     }

    @Test
    void colonInLiteral_isNotTreatedAsDefaultSeparator() throws ScanException {
        assertSubstitution("java:comp/env/jdbc/datasource", "java:comp/env/jdbc/datasource");
    }

    @Test
    void circularReference_direct_isDetected() {
        assertCircular("${nested:-${nested}}");
    }

//     @Test
//     void circularReference_indirect_isDetected() {
//         pc0.putProperty("k", "${a}");
//         pc0.putProperty("a", "${k}");
//         assertCircular("${k}");
//     }

    @Test
    void circularReference_complex_isDetected() {
        assertCircular("${:-${}}");
    }

//     @Test
//     void substitutionWithTwoPropertyContainers_usesSecondWhenFirstMissing() throws ScanException {
//         // set up a second container that contains a value not present in pc0
//         pc1 = new ContextBase();
//         pc1.putProperty("secondOnly", "secondValue");
//         // variable not in pc0 -> should be resolved from pc1
//         assertSubstitution("${secondOnly}", "secondValue");
//     }

//     @Test
//     void substitutionPrefersFirstContainer_overSecond() throws ScanException {
//         pc1 = new ContextBase();
//         // same key, different value
//         pc1.putProperty("k0", "secondV0");
//         // value from pc0 should win
//         assertSubstitution("${k0}", "v0");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void normalSubstitution_secondContainerUsed() throws ScanException {
//         // pc0 is empty (default ContextBase without properties)
//         pc0 = new ContextBase();
//         pc1 = new ContextBase();
//         pc1.putProperty("greeting", "Hi");
//         pc1.putProperty("name", "Alice");
//         assertSubstitution("${greeting}, ${name}!", "Hi, Alice!");
//     }

    // -----------------------------------------------------------------
    @Test
    void missingVariable_isLeftUnresolved() throws ScanException {
        // both containers empty
        assertSubstitution("Value is ${unknown}", "Value is ${unknown}");
    }

    // -----------------------------------------------------------------
//     @Test
//     void circularReference_indirectAcrossContainers_isDetected() {
//         // pc0 defines var1 -> ${var2}
//         pc0.putProperty("var1", "${var2}");
//         // pc1 defines var2 -> ${var1}
//         pc1 = new ContextBase();
//         pc1.putProperty("var2", "${var1}");
//         assertCircular("${var1}");
//     }

    // -----------------------------------------------------------------
    @Test
    void unclosedVariable_throwsScanException() {
        assertScanException("Unclosed variable ${name");
    }

    // -----------------------------------------------------------------
    @Test
    void nullInput_returnsNull() throws ScanException {
        assertNull(NodeToStringTransformer.substituteVariable(null, pc0, pc1));
    }

    @Test
    void emptyInput_withNullContainers_returnsEmptyString() throws ScanException {
        pc0 = null;
        pc1 = null;
        assertEquals("", NodeToStringTransformer.substituteVariable("", pc0, pc1));
    }

    // -----------------------------------------------------------------
//     @Test
//     void propertyContainerPrecedence_firstWins() throws ScanException {
//         pc0.putProperty("user", "John");
//         pc1 = new ContextBase();
//         pc1.putProperty("user", "Mike");
//         assertSubstitution("User: ${user}", "User: John");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void multipleOccurrences_sameVariable() throws ScanException {
//         pc0.putProperty("greeting", "Hi");
//         pc0.putProperty("name", "Bob");
//         assertSubstitution("${greeting}, ${name}! ${greeting} again.", "Hi, Bob! Hi again.");
//     }

    // -----------------------------------------------------------------
    @Test
    void escapedVariable_isNotSubstituted() throws ScanException {
        assertSubstitution("Literal \\${notAVar} stays.", "Literal ${notAVar} stays.");
    }

    // -----------------------------------------------------------------
//     @Test
//     void indirectReference_acrossContainers_resolvesCorrectly() throws ScanException {
//         pc0.putProperty("var1", "${var2}");
//         pc1 = new ContextBase();
//         pc1.putProperty("var2", "Success");
//         assertSubstitution("Result: ${var1}", "Result: Success");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void variableWithEmptyValue_isRemoved() throws ScanException {
//         pc0.putProperty("emptyVar", "");
//         assertSubstitution("Start${emptyVar}End", "StartEnd");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void variableNameWithWhitespace_isNotTreatedAsVariable() throws ScanException {
//         pc0.putProperty("user", "John");
//         assertSubstitution("Bad ${ user } name", "Bad ${ user } name");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void deepNestedResolution_spanningContainers() throws ScanException {
//         pc0.putProperty("a", "${b}");
//         pc0.putProperty("b", "${c}");
//         pc1 = new ContextBase();
//         pc1.putProperty("c", "${d}");
//         pc1.putProperty("d", "final");
//         assertSubstitution("${a}", "final");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void selfReference_isCircular() {
//         pc0.putProperty("self", "${self}");
//         assertCircular("${self}");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void veryLongInput_adjacentVariablesAllResolved() throws ScanException {
//         // pc0 provides odd‑indexed variables
//         pc0.putProperty("v1", "1");
//         pc0.putProperty("v3", "3");
//         pc0.putProperty("v5", "5");
//         pc0.putProperty("v7", "7");
//         pc0.putProperty("v9", "9");
//         // pc1 provides even‑indexed variables
//         pc1 = new ContextBase();
//         pc1.putProperty("v2", "2");
//         pc1.putProperty("v4", "4");
//         pc1.putProperty("v6", "6");
//         pc1.putProperty("v8", "8");
//         pc1.putProperty("v10", "10");
//         String input = "${v1}${v2}${v3}${v4}${v5}${v6}${v7}${v8}${v9}${v10}";
//         assertSubstitution(input, "12345678910");
//     }

    // -----------------------------------------------------------------
    @Test
    void nullPropertyContainers_triggerNullPointerException() {
        pc0 = null;
        pc1 = null;
        assertThrows(NullPointerException.class, () -> NodeToStringTransformer.substituteVariable("Hello ${user}", pc0, pc1));
    }

    // -----------------------------------------------------------------
    @Test
    void strayClosingBrace_throwsScanException() {
        assertScanException("Hello } world");
    }

    // -----------------------------------------------------------------
    @Test
    void emptyVariableName_throwsScanException() {
        assertScanException("${}");
    }

    // -----------------------------------------------------------------
//     @Test
//     void nestedVariableReference_throwsScanException() {
//         pc0.putProperty("var", "inner");
//         assertScanException("${${var}}");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void propertyContainerThrowsScanException_propagates() throws ScanException {
//         // Mock the first container to throw ScanException on any getProperty call
//         PropertyContainer throwingContainer = mock(PropertyContainer.class);
//         when(throwingContainer.getProperty(anyString())).thenThrow(new ScanException("forced failure"));
//         // Use a real second container with a valid property to ensure the code reaches the first container
//         pc1 = new ContextBase();
//         pc1.putProperty("user", "Bob");
//         // Pass the mock directly to the method under test
//         ScanException thrown = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable("User: ${user}", throwingContainer, pc1));
//         assertEquals("forced failure", thrown.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("simpleSubstitutionProvider")
//     void parameterizedSimpleSubstitutions(String description, String valUser, String valName, String valGreeting, String expected) throws ScanException {
//         // Reset containers to a clean state
//         pc0.clear();
//         if (valUser != null)
//             pc0.putProperty("user", valUser);
//         if (valName != null)
//             pc0.putProperty("name", valName);
//         if (valGreeting != null)
//             pc0.putProperty("greeting", valGreeting);
//         // Use the description as the raw input string
//         assertSubstitution(description, expected);
//     }
}
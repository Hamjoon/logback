package ch.qos.logback.core.subst;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_substituteVariable_Test {

    /**
     * primary property container used by most tests
     */
    private PropertyContainer pc0;

    /**
     * secondary property container – may stay {@code null} when not needed
     */
    private PropertyContainer pc1;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh ContextBase for every test guarantees isolation
        pc0 = new ContextBase();
        // most tests only need the first container
        pc1 = null;
        // common properties used across several test cases
//         pc0.putProperty("k0", "v0");
//         pc0.putProperty("zero", "0");
//         pc0.putProperty("v0.jdbc.url", "http://..");
//         pc0.putProperty("host", "local");
    }

    @AfterEach
    void teardownAfterEach() {
        // explicit null‑ing helps the GC and makes the intent clear
        pc0 = null;
        pc1 = null;
    }

    /**
     * Helper to create a {@link PropertyContainer} from a map; {@code null} map yields {@code null}.
     */
    private PropertyContainer buildContainer(Map<String, String> map) {
        if (map == null) {
            return null;
        }
        ContextBase cb = new ContextBase();
        map.forEach(cb::putProperty);
        return cb;
    }

    private static Stream<Arguments> simpleSubstitutionProvider() {
        return Stream.of(Arguments.of("Variable ${user} is resolved using the first PropertyContainer (pc0). No other variables present.", "Hello ${user}!", Map.of("user", "Alice"), Collections.emptyMap(), "Hello Alice!"), Arguments.of("Two variables; the first resolved from pc0, the second from pc1 because pc0 does not contain it.", "${greeting}, ${user}.", Map.of("greeting", "Hi"), Map.of("user", "Bob"), "Hi, Bob."));
    }

    private static Stream<Arguments> nullOrEmptyInputProvider() {
        return Stream.of(Arguments.of("Passing a null input string should cause a ScanException indicating that the input cannot be null.", null, Collections.emptyMap(), Collections.emptyMap(), "ScanException: input string is null"), Arguments.of("An empty input string should be returned unchanged.", "", Collections.emptyMap(), Collections.emptyMap(), ""));
    }

    private static Stream<Arguments> nullPropertyContainerProvider() {
        return Stream.of(Arguments.of("Passing a null first PropertyContainer (pc0) should result in a NullPointerException because the transformer tries to read from it.", "Hello ${user}", null, Collections.emptyMap(), "NullPointerException"), Arguments.of("Passing a null second PropertyContainer (pc1) should result in a NullPointerException.", "Hello ${user}", Collections.emptyMap(), null, "NullPointerException"), Arguments.of("Both PropertyContainer arguments are null; the method should fail with a NullPointerException before any parsing occurs.", "Hello ${user}", null, null, "NullPointerException"));
    }

    @Test
    void literal() throws ScanException {
        String input = "abv";
        assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void variable() throws ScanException {
        String input = "${k0}";
        assertEquals("v0", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void withDefaultValue() throws ScanException {
        String input = "${k67:-b}c";
        assertEquals("bc", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void defaultValueNestedAsVar() throws ScanException {
        String input = "a${k67:-x${k0}}c";
        assertEquals("axv0c", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

//     @Test
//     void definedAsEmpty() throws ScanException {
//         pc0.putProperty("empty", "");
//         String input = "a=${empty}";
//         assertEquals("a=", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void emptyDefault() throws ScanException {
//         pc0.putProperty("empty", "");
//         String input = "a=${undef:-${empty}}";
//         assertEquals("a=", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void cascadedTransformation() throws ScanException {
//         pc0.putProperty("x", "${a}");
//         pc0.putProperty("a", "b");
//         pc0.putProperty("b", "c");
//         String input = "${${x}}";
//         assertEquals("c", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

    @Test
    void loneColonShouldBeTreatedAsLiteral() throws ScanException {
        String input = "java:comp/env/jdbc/datasource";
        assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

//     @Test
//     void circularReferenceDetected() {
//         // set up a two‑step cycle: k -> ${a}, a -> ${k}
//         pc0.putProperty("k", "${a}");
//         pc0.putProperty("a", "${k}");
//         String input = "${k}";
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED), "Exception message should contain the circular‑reference marker");
//     }

    @Test
    void malformedNestedBracesShouldNotCauseInfiniteLoop() {
        // this mirrors the original test's "assumeCycle" scenario
        String input = "${nested:-${nested}}";
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("simpleSubstitutionProvider")
    void simpleSubstitutionFromFirstPc(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected) throws Exception {
        pc0 = buildContainer(pc0Map);
        pc1 = buildContainer(pc1Map);
        assertEquals(expected, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullOrEmptyInputProvider")
    void nullOrEmptyInputHandling(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected) {
        pc0 = buildContainer(pc0Map);
        pc1 = buildContainer(pc1Map);
        if (expected.startsWith("ScanException:")) {
            String expectedMsg = expected.substring("ScanException:".length()).trim();
            ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
            assertTrue(ex.getMessage().contains(expectedMsg), "Expected ScanException message to contain: " + expectedMsg);
        } else {
            // expected is a normal string (including empty string)
            try {
                assertEquals(expected, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
            } catch (Exception e) {
                fail("Did not expect an exception, but got: " + e);
            }
        }
    }

    @Test
    void noPlaceholderPresent() throws Exception {
        String input = "Just a plain string with no placeholders.";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Collections.emptyMap());
        assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void variableResolutionPrecedence() throws Exception {
        String input = "${var}";
        pc0 = buildContainer(Map.of("var", "First"));
        pc1 = buildContainer(Map.of("var", "Second"));
        assertEquals("First", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void variableNotFoundLeavesPlaceholderIntact() throws Exception {
        String input = "Hello ${unknown}!";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Collections.emptyMap());
        assertEquals("Hello ${unknown}!", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void variableResolvedFromSecondContainer() throws Exception {
        String input = "Value is ${onlyInPc1}";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Map.of("onlyInPc1", "Second"));
        assertEquals("Value is Second", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void variableWithEmptyStringDisappears() throws Exception {
        String input = "Start${empty}End";
        pc0 = buildContainer(Map.of("empty", ""));
        pc1 = buildContainer(Collections.emptyMap());
        assertEquals("StartEnd", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void multipleOccurrencesSameVariable() throws Exception {
        String input = "${x}-${x}";
        pc0 = buildContainer(Map.of("x", "Y"));
        pc1 = buildContainer(Collections.emptyMap());
        assertEquals("Y-Y", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void nestedVariableRecursiveResolution() throws Exception {
        String input = "${var1}";
        pc0 = buildContainer(Map.of("var1", "${var2}"));
        pc1 = buildContainer(Map.of("var2", "Resolved"));
        assertEquals("Resolved", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void circularReferenceDetectedViaJsonCase() {
        String input = "${a}";
        pc0 = buildContainer(Map.of("a", "${b}"));
        pc1 = buildContainer(Map.of("b", "${a}"));
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }

    @Test
    void escapedPlaceholderIsLiteral() throws Exception {
        String input = "Literal \\${var}";
        pc0 = buildContainer(Map.of("var", "Ignored"));
        pc1 = buildContainer(Collections.emptyMap());
        assertEquals("Literal ${var}", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
    }

    @Test
    void malformedPlaceholderThrowsException() {
        String input = "Bad ${var";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Collections.emptyMap());
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains("Unclosed variable reference"), "Message should indicate an unclosed variable reference");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullPropertyContainerProvider")
    void nullPropertyContainerArguments(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expectedException) {
        pc0 = buildContainer(pc0Map);
        pc1 = buildContainer(pc1Map);
        assertThrows(NullPointerException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1), description);
    }

    @Test
    void emptyVariableNameThrowsException() {
        String input = "Start ${} End";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Collections.emptyMap());
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains("Empty variable name"));
    }

    @Test
    void unexpectedClosingBraceThrowsException() {
        String input = "Hello } world";
        pc0 = buildContainer(Collections.emptyMap());
        pc1 = buildContainer(Collections.emptyMap());
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains("Unexpected closing brace"));
    }

    @Test
    void directSelfReferenceDetected() {
        String input = "${a}";
        pc0 = buildContainer(Map.of("a", "${a}"));
        pc1 = buildContainer(Collections.emptyMap());
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
        assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
    }
}
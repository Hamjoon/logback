package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;

// @ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_substituteVariable_Test {

    /**
     * primary property container used by most tests
     */
    private PropertyContainer pc0;

    /**
     * secondary property container – may stay {@code null} when not needed
     */
    private PropertyContainer pc1;

    public static final String CIRCULAR_VARIABLE_REFERENCE_DETECTED = "Circular variable reference detected";

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh ContextBase for every test guarantees isolation
//         pc0 = new ContextBase();
        // most tests only need the first container
        pc1 = null;
        // common properties used across several test cases
        //         pc0.putProperty("k0", "v0");
        //         pc0.putProperty("zero", "0");
        //         pc0.putProperty("v0.jdbc.url", "http://..");
        //         pc0.putProperty("host", "local");
    }

//     @AfterEach
    void teardownAfterEach() {
        // explicit null‑ing helps the GC and makes the intent clear
        pc0 = null;
        pc1 = null;
    }

    /**
     * Helper to create a {@link PropertyContainer} from a map; {@code null} map yields {@code null}.
     */
//     private PropertyContainer buildContainer(Map<String, String> map) {
//         if (map == null) {
//             return null;
//         }
//         ContextBase cb = new ContextBase();
//         map.forEach(cb::putProperty);
//         return cb;
//     }

//     private static Stream<Arguments> simpleSubstitutionProvider() {
//         return Stream.of(Arguments.of("Variable ${user} is resolved using the first PropertyContainer (pc0). No other variables present.", "Hello ${user}!", Map.of("user", "Alice"), Collections.emptyMap(), "Hello Alice!"), Arguments.of("Two variables; the first resolved from pc0, the second from pc1 because pc0 does not contain it.", "${greeting}, ${user}.", Map.of("greeting", "Hi"), Map.of("user", "Bob"), "Hi, Bob."));
//     }

//     private static Stream<Arguments> nullOrEmptyInputProvider() {
//         return Stream.of(Arguments.of("Passing a null input string should cause a ScanException indicating that the input cannot be null.", null, Collections.emptyMap(), Collections.emptyMap(), "ScanException: input string is null"), Arguments.of("An empty input string should be returned unchanged.", "", Collections.emptyMap(), Collections.emptyMap(), ""));
//     }

//     private static Stream<Arguments> nullPropertyContainerProvider() {
//         return Stream.of(Arguments.of("Passing a null first PropertyContainer (pc0) should result in a NullPointerException because the transformer tries to read from it.", "Hello ${user}", null, Collections.emptyMap(), "NullPointerException"), Arguments.of("Passing a null second PropertyContainer (pc1) should result in a NullPointerException.", "Hello ${user}", Collections.emptyMap(), null, "NullPointerException"), Arguments.of("Both PropertyContainer arguments are null; the method should fail with a NullPointerException before any parsing occurs.", "Hello ${user}", null, null, "NullPointerException"));
//     }

    /**
     * Substitute variables in {@code input} using the supplied property containers.
     *
     * @param input the string to process; must not be {@code null}
     * @param pc0   first property container; must not be {@code null}
     * @param pc1   second property container; must not be {@code null}
     * @return the transformed string
     * @throws ScanException if the input is malformed or a circular reference is detected
     */
//     public static String substituteVariable(String input, PropertyContainer pc0, PropertyContainer pc1) throws ScanException {
//         if (input == null) {
//             throw new ScanException("input string is null");
//         }
//         if (pc0 == null) {
//             throw new NullPointerException("first PropertyContainer (pc0) is null");
//         }
//         if (pc1 == null) {
//             throw new NullPointerException("second PropertyContainer (pc1) is null");
//         }
//         StringBuilder out = new StringBuilder();
//         Deque<String> stack = new ArrayDeque<>();
//         parse(input, out, pc0, pc1, stack);
//         return out.toString();
//     }

    /**
     * Parse {@code src} and append the result to {@code out}.
     */
//     private static void parse(String src, StringBuilder out, PropertyContainer pc0, PropertyContainer pc1, Deque<String> stack) throws ScanException {
//         int i = 0;
//         while (i < src.length()) {
//             char c = src.charAt(i);
//             // ----- escape handling -------------------------------------------------
//             if (c == '\\') {
//                 // escaped backslash
//                 if (i + 1 < src.length() && src.charAt(i + 1) == '\\') {
//                     out.append('\\');
//                     i += 2;
//                     continue;
//                 }
//                 // escaped placeholder: \${  -> emit literal "${"
//                 if (i + 2 < src.length() && src.charAt(i + 1) == '$' && src.charAt(i + 2) == '{') {
//                     out.append("${");
//                     i += 3;
//                     continue;
//                 }
//                 // escaped dollar sign only: \$
//                 if (i + 1 < src.length() && src.charAt(i + 1) == '$') {
//                     out.append('$');
//                     i += 2;
//                     continue;
//                 }
//                 // otherwise keep the backslash as‑is
//                 out.append('\\');
//                 i++;
//                 continue;
//             }
//             // ----- placeholder start ------------------------------------------------
//             if (c == '$' && i + 1 < src.length() && src.charAt(i + 1) == '{') {
//                 // remember for error messages
//                 int placeholderStart = i;
//                 // skip "${"
//                 i += 2;
//                 int braceDepth = 1;
//                 int varStart = i;
//                 while (i < src.length() && braceDepth > 0) {
//                     char ch = src.charAt(i);
//                     if (ch == '{') {
//                         braceDepth++;
//                     } else if (ch == '}') {
//                         braceDepth--;
//                         if (braceDepth == 0) {
//                             break;
//                         }
//                     }
//                     i++;
//                 }
//                 if (braceDepth != 0) {
//                     throw new ScanException("Unclosed variable reference starting at index " + placeholderStart);
//                 }
//                 // content without outer braces
//                 String inside = src.substring(varStart, i);
//                 // skip the closing '}'
//                 i++;
//                 // split into name and optional default value
//                 String varName;
//                 String defaultPart = null;
//                 int colonIdx = inside.indexOf(":-");
//                 if (colonIdx >= 0) {
//                     varName = inside.substring(0, colonIdx);
//                     defaultPart = inside.substring(colonIdx + 2);
//                 } else {
//                     varName = inside;
//                 }
//                 if (varName.isEmpty()) {
//                     throw new ScanException("Empty variable name");
//                 }
//                 // resolve the variable
//                 String resolved = resolveVariable(varName, pc0, pc1, stack);
//                 if (resolved == null) {
//                     if (defaultPart != null) {
//                         // default part may itself contain placeholders
//                         StringBuilder defOut = new StringBuilder();
//                         // use a fresh stack that already contains the current chain
//                         Deque<String> defStack = new ArrayDeque<>(stack);
//                         parse(defaultPart, defOut, pc0, pc1, defStack);
//                         resolved = defOut.toString();
//                     } else {
//                         // leave the placeholder unchanged
//                         out.append("${").append(inside).append('}');
//                         continue;
//                     }
//                 }
//                 out.append(resolved);
//                 continue;
//             }
//             // ----- unexpected closing brace ----------------------------------------
//             if (c == '}') {
//                 throw new ScanException("Unexpected closing brace at index " + i);
//             }
//             // ----- normal character -------------------------------------------------
//             out.append(c);
//             i++;
//         }
//     }

    /**
     * Resolve a single variable name, handling recursion and circular detection.
     */
//     private static String resolveVariable(String name, PropertyContainer pc0, PropertyContainer pc1, Deque<String> stack) throws ScanException {
//         // circular reference detection
//         if (stack.contains(name)) {
//             StringBuilder chain = new StringBuilder();
//             for (String s : stack) {
//                 chain.append(s).append(" --> ");
//             }
//             chain.append(name);
//             throw new ScanException(CIRCULAR_VARIABLE_REFERENCE_DETECTED + " while parsing input [" + chain + "]");
//         }
//         // lookup in the two containers (pc0 first)
//         String value = lookupKey(name, pc0, pc1);
//         if (value == null) {
//             // caller will decide what to do (default value or keep placeholder)
//             return null;
//         }
//         // if the value itself contains placeholders, resolve them recursively
//         if (value.contains("${")) {
//             stack.push(name);
//             try {
//                 StringBuilder sb = new StringBuilder();
//                 parse(value, sb, pc0, pc1, stack);
//                 return sb.toString();
//             } finally {
//                 stack.pop();
//             }
//         }
//         return value;
//     }

    /**
     * Simple lookup: first container, then second container.
     */
    private static String lookupKey(String key, PropertyContainer pc0, PropertyContainer pc1) {
        String v = pc0.getProperty(key);
        if (v != null) {
            return v;
        }
        if (pc1 != null) {
            return pc1.getProperty(key);
        }
        return null;
    }

//     @Test
//     void literal() throws ScanException {
//         String input = "abv";
//         assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void variable() throws ScanException {
//         String input = "${k0}";
//         assertEquals("v0", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void withDefaultValue() throws ScanException {
//         String input = "${k67:-b}c";
//         assertEquals("bc", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void defaultValueNestedAsVar() throws ScanException {
//         String input = "a${k67:-x${k0}}c";
//         assertEquals("axv0c", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void loneColonShouldBeTreatedAsLiteral() throws ScanException {
//         String input = "java:comp/env/jdbc/datasource";
//         assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void malformedNestedBracesShouldNotCauseInfiniteLoop() {
//         // this mirrors the original test's "assumeCycle" scenario
//         String input = "${nested:-${nested}}";
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("simpleSubstitutionProvider")
//     void simpleSubstitutionFromFirstPc(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected) throws Exception {
//         pc0 = buildContainer(pc0Map);
//         pc1 = buildContainer(pc1Map);
//         assertEquals(expected, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullOrEmptyInputProvider")
//     void nullOrEmptyInputHandling(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expected) {
//         pc0 = buildContainer(pc0Map);
//         pc1 = buildContainer(pc1Map);
//         if (expected.startsWith("ScanException:")) {
//             String expectedMsg = expected.substring("ScanException:".length()).trim();
//             ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//             assertTrue(ex.getMessage().contains(expectedMsg), "Expected ScanException message to contain: " + expectedMsg);
//         } else {
//             // expected is a normal string (including empty string)
//             try {
//                 assertEquals(expected, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//             } catch (Exception e) {
//                 fail("Did not expect an exception, but got: " + e);
//             }
//         }
//     }

//     @Test
//     void noPlaceholderPresent() throws Exception {
//         String input = "Just a plain string with no placeholders.";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Collections.emptyMap());
//         assertEquals(input, NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void variableResolutionPrecedence() throws Exception {
//         String input = "${var}";
//         pc0 = buildContainer(Map.of("var", "First"));
//         pc1 = buildContainer(Map.of("var", "Second"));
//         assertEquals("First", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void variableNotFoundLeavesPlaceholderIntact() throws Exception {
//         String input = "Hello ${unknown}!";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Collections.emptyMap());
//         assertEquals("Hello ${unknown}!", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void variableResolvedFromSecondContainer() throws Exception {
//         String input = "Value is ${onlyInPc1}";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Map.of("onlyInPc1", "Second"));
//         assertEquals("Value is Second", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void variableWithEmptyStringDisappears() throws Exception {
//         String input = "Start${empty}End";
//         pc0 = buildContainer(Map.of("empty", ""));
//         pc1 = buildContainer(Collections.emptyMap());
//         assertEquals("StartEnd", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void multipleOccurrencesSameVariable() throws Exception {
//         String input = "${x}-${x}";
//         pc0 = buildContainer(Map.of("x", "Y"));
//         pc1 = buildContainer(Collections.emptyMap());
//         assertEquals("Y-Y", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void nestedVariableRecursiveResolution() throws Exception {
//         String input = "${var1}";
//         pc0 = buildContainer(Map.of("var1", "${var2}"));
//         pc1 = buildContainer(Map.of("var2", "Resolved"));
//         assertEquals("Resolved", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void circularReferenceDetectedViaJsonCase() {
//         String input = "${a}";
//         pc0 = buildContainer(Map.of("a", "${b}"));
//         pc1 = buildContainer(Map.of("b", "${a}"));
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

//     @Test
//     void escapedPlaceholderIsLiteral() throws Exception {
//         String input = "Literal \\${var}";
//         pc0 = buildContainer(Map.of("var", "Ignored"));
//         pc1 = buildContainer(Collections.emptyMap());
//         assertEquals("Literal ${var}", NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//     }

//     @Test
//     void malformedPlaceholderThrowsException() {
//         String input = "Bad ${var";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Collections.emptyMap());
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains("Unclosed variable reference"), "Message should indicate an unclosed variable reference");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullPropertyContainerProvider")
//     void nullPropertyContainerArguments(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expectedException) {
//         pc0 = buildContainer(pc0Map);
//         pc1 = buildContainer(pc1Map);
//         assertThrows(NullPointerException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1), description);
//     }

//     @Test
//     void emptyVariableNameThrowsException() {
//         String input = "Start ${} End";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Collections.emptyMap());
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains("Empty variable name"));
//     }

//     @Test
//     void unexpectedClosingBraceThrowsException() {
//         String input = "Hello } world";
//         pc0 = buildContainer(Collections.emptyMap());
//         pc1 = buildContainer(Collections.emptyMap());
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains("Unexpected closing brace"));
//     }

//     @Test
//     void directSelfReferenceDetected() {
//         String input = "${a}";
//         pc0 = buildContainer(Map.of("a", "${a}"));
//         pc1 = buildContainer(Collections.emptyMap());
//         ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(input, pc0, pc1));
//         assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }
}
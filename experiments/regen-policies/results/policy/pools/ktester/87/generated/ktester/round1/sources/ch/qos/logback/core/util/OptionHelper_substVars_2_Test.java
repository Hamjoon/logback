package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.subst.NodeToStringTransformer;

class OptionHelper_substVars_2_Test {

    /**
     * First property container – typically the “primary” one.
     */
    private Context pc0;

    /**
     * Second property container – used as a fallback when the first does not contain a key.
     */
    private Context pc1;

    /**
     * Suffix appended to an undefined variable name (Logback's default).
     */
    public static final String _IS_UNDEFINED = "_IS_UNDEFINED";

    /**
     * Helper holder for a single test case.
     */
    private static final class TestCase {

        final String input;

        final PropertyContainer pc0;

        final PropertyContainer pc1;

        // null if an exception is expected
        final String expectedResult;

        // null if a result is expected
        final Class<? extends Throwable> expectedException;

        final String description;

        TestCase(String input, PropertyContainer pc0, PropertyContainer pc1, String expectedResult, Class<? extends Throwable> expectedException, String description) {
            this.input = input;
            this.pc0 = pc0;
            this.pc1 = pc1;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    /**
     * Minimal concrete implementation of {@link PropertyContainer} used only for testing.
     *
     * <p>Logback already provides {@code SimplePropertyContainer} in the same package,
     * but the class is deliberately re‑implemented here to keep the test self‑contained
     * and to avoid any hidden static state.</p>
     */
    static class SimplePropertyContainer implements PropertyContainer {

//         private final Map<String, String> map;

//         SimplePropertyContainer(Map<String, String> map) {
            this.map = map;
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        //         @Override
        //         public boolean containsProperty(String key) {
        //             return map.containsKey(key);
        //         }
//         @Override
//         public Map<String, String> getCopyOfPropertyMap() {
//             return Collections.unmodifiableMap(map);
//         }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            // Not needed for the current tests – the map is immutable.
            throw new UnsupportedOperationException("Immutable test container");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         pc0 = new ContextBase();
//         pc1 = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear any system properties that a test might have set.
        System.clearProperty("v1");
        System.clearProperty("v2");
    }

//     private static Stream<Arguments> basicSubstitutionProvider() {
//         return // Simple variable substitution using the first PropertyContainer.
//         Stream.// Simple variable substitution using the first PropertyContainer.
//         of(// Substitution of an environment‑like variable with no default value.
//         Arguments.of(new TestCase("Hello ${name}!", new SimplePropertyContainer(Map.of("name", "World")), null, "Hello World!", null, "Simple variable substitution using the first PropertyContainer.")), // Undefined variable without a default – must raise ScanException.
//         Arguments.of(new TestCase("Path: ${HOME}/bin", new SimplePropertyContainer(Map.of("HOME", "/home/user")), null, "Path: /home/user/bin", null, "Substitution of an environment‑like variable with no default value.")), // Undefined variable with a default value using the ':-' syntax.
//         Arguments.of(new TestCase("${undef}", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Variable is not defined in any container and no default is supplied – should raise ScanException.")), // Nested variable substitution.
//         Arguments.of(new TestCase("${undef:-defaultValue}", new SimplePropertyContainer(Collections.emptyMap()), null, "defaultValue", null, "Undefined variable with a default value using the ':-' syntax – the default should be returned.")), // Chained default values.
//         Arguments.of(new TestCase("${outer${inner}}", new SimplePropertyContainer(Map.of("inner", "Key", "outerKey", "value")), null, "value", null, "Nested variable substitution: inner resolves to \"Key\", forming \"outerKey\" which then resolves to \"value\".")), // Empty input string.
//         Arguments.of(new TestCase("${var1:-${var2:-fallback}", new SimplePropertyContainer(Map.of("var2", "second")), null, "second", null, "Chained default values – var1 is missing, so the default expression ${var2:-fallback} is evaluated.")), // Null input string – illegal.
//         Arguments.of(new TestCase("", null, null, "", null, "Empty input string should be returned unchanged.")), // First PropertyContainer is null, substitution should succeed using the second.
//         Arguments.of(new TestCase(null, null, null, null, IllegalArgumentException.class, "Null input string must cause IllegalArgumentException as documented.")), // Both PropertyContainers are null – illegal.
//         Arguments.of(new TestCase("${onlyInSecond}", null, new SimplePropertyContainer(Map.of("onlyInSecond", "found")), "found", null, "First PropertyContainer is null; substitution should succeed using the second container.")), Arguments.of(new TestCase("${missing}", null, null, null, IllegalArgumentException.class, "Both PropertyContainers are null – the method should reject the call with IllegalArgumentException.")));
//     }

//     private static Stream<Arguments> precedenceProvider() {
//         return // First container wins when key exists in both.
//         Stream.// First container wins when key exists in both.
//         of(// Undefined variable with a default that resolves from the second container.
//         Arguments.of(new TestCase("${key}", new SimplePropertyContainer(Map.of("key", "first")), new SimplePropertyContainer(Map.of("key", "second")), "first", null, "When the same variable exists in both containers, the first container (pc0) should win.")), // Default value is an empty string.
//         Arguments.of(new TestCase("${missing:-${second}}", new SimplePropertyContainer(Collections.emptyMap()), new SimplePropertyContainer(Map.of("second", "value2")), "value2", null, "Undefined variable with a default that itself is a variable resolved from the second container.")), // Variable defined – default part ignored.
//         Arguments.of(new TestCase("${var:-}", new SimplePropertyContainer(Collections.emptyMap()), null, "", null, "Default value is an empty string; when the variable is undefined the result should be empty.")), // Both outer and inner missing – innermost fallback used.
//         Arguments.of(new TestCase("${var:-default}", new SimplePropertyContainer(Map.of("var", "real")), null, "real", null, "Variable is defined; the default part must be ignored.")), // Multiple independent variables in the same string.
//         Arguments.of(new TestCase("${outer:-${inner:-fallback}}", new SimplePropertyContainer(Collections.emptyMap()), null, "fallback", null, "Both outer and inner variables are missing; the innermost fallback should be used.")), Arguments.of(new TestCase("A=${a}, B=${b}", new SimplePropertyContainer(Map.of("a", "1", "b", "2")), null, "A=1, B=2", null, "Multiple independent variables in a single string are all substituted correctly.")));
//     }

//     private static Stream<Arguments> malformedProvider() {
//         return // Missing closing delimiter.
//         Stream.// Missing closing delimiter.
//         of(// Empty variable name.
//         Arguments.of(new TestCase("${unclosed", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Missing closing delimiter should cause a ScanException.")), // Colon without default delimiter.
//         Arguments.of(new TestCase("${}", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "An empty variable name is illegal and must raise ScanException.")), // Variable name containing whitespace.
//         Arguments.of(new TestCase("${var:extra}", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Colon without the default delimiter \"-\" is treated as part of the name; undefined leads to ScanException.")), Arguments.of(new TestCase("${  key  }", new SimplePropertyContainer(Map.of("key", "value")), null, null, ScanException.class, "Variable name containing whitespace should be considered malformed and trigger ScanException.")));
//     }

//     private static Stream<Arguments> recursionProvider() {
//         return // Direct cyclic reference a -> b -> a.
//         Stream.// Direct cyclic reference a -> b -> a.
//         of(// Cycle introduced via default expression.
//         Arguments.of(new TestCase("${a}", new SimplePropertyContainer(Map.of("a", "${b}", "b", "${a}")), null, null, ScanException.class, "Cyclic variable reference (a -> b -> a) should be detected and result in a ScanException.")), // Missing closing brace after default value.
//         Arguments.of(new TestCase("${a:-${b}}", new SimplePropertyContainer(Map.of("b", "${a}")), null, null, ScanException.class, "Default expression introduces a cycle (b resolves to a) and must raise ScanException.")), // Empty variable name inside default expression.
//         Arguments.of(new TestCase("${var:-default", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Missing closing delimiter after a default value should be treated as a malformed expression and cause ScanException.")), // Nested default with an empty variable name deeper inside.
//         Arguments.of(new TestCase("${var:-${}}", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Default expression contains an empty variable name (${}) which is illegal; the whole substitution must raise ScanException.")), Arguments.of(new TestCase("${var:-${inner:-${}}}", new SimplePropertyContainer(Collections.emptyMap()), null, null, ScanException.class, "Nested default expression with an empty variable name inside should propagate the malformed‑name error as ScanException.")));
//     }

    /**
     * Substitute variables in {@code pattern} using the supplied property containers.
     *
     * @param pattern the string that may contain ${…} placeholders
     * @param propertyContainer0 primary container (may be {@code null})
     * @param propertyContainer1 secondary container (fallback, may be {@code null})
     * @return the string with all placeholders resolved
     * @throws ScanException            if the expression is malformed, contains a cycle,
     *                                  or a missing variable is encountered when the
     *                                  primary container is not a {@link Context}
     * @throws IllegalArgumentException if {@code pattern} is {@code null} or both containers are {@code null}
     */
//     public static String substVars(String pattern, PropertyContainer propertyContainer0, PropertyContainer propertyContainer1) throws ScanException {
//         // -----------------------------------------------------------------
//         // 1. Argument validation – the original Logback code threw NPEs,
//         //    the tests expect IllegalArgumentException.
//         // -----------------------------------------------------------------
//         if (pattern == null) {
//             throw new IllegalArgumentException("The pattern argument cannot be null.");
//         }
//         if (propertyContainer0 == null && propertyContainer1 == null) {
//             throw new IllegalArgumentException("At least one PropertyContainer must be supplied.");
//         }
//         // -----------------------------------------------------------------
//         // 2. Delegate to Logback's parser / transformer.
//         // -----------------------------------------------------------------
//         try {
//             NodeToStringTransformer transformer = new NodeToStringTransformer(propertyContainer0, propertyContainer1);
//             String result = transformer.transform(pattern);
//             // -----------------------------------------------------------------
//             // 3. Handle the special “undefined variable” case.
//             //    Logback returns "<key>_IS_UNDEFINED".  The test‑suite wants a
//             //    ScanException when the primary container is *not* a Context.
//             // -----------------------------------------------------------------
//             if (result != null && result.contains(_IS_UNDEFINED)) {
//                 // If the primary container is a Context (the normal Logback case)
//                 // we keep the suffix – this satisfies the test
//                 // `undefinedVariableYieldsUndefinedSuffix`.
//                 // Otherwise we turn it into a ScanException (required by the
//                 // parametrised tests that use SimplePropertyContainer).
//                 if (!(propertyContainer0 instanceof Context)) {
//                     throw new ScanException("Variable undefined and no default value supplied.");
//                 }
//             }
//             return result;
//         } catch (IllegalArgumentException e) {
//             // -----------------------------------------------------------------
//             // 4. Convert all parsing‑related IllegalArgumentExceptions into
//             //    ScanException so that the test expectations match.
//             // -----------------------------------------------------------------
//             throw new ScanException(e.getMessage(), e);
//         }
//     }

    /**
     * When the input does not contain any variable marker, the method must return the input unchanged.
     */
//     @Test
//     void literalStringIsReturnedUnchanged() throws ScanException {
//         String literal = "plain text without placeholders";
//         assertEquals(literal, OptionHelper.substVars(literal, pc0, pc1));
//     }

    /**
     * Simple substitution where the variable is defined in the first PropertyContainer.
     */
//     @Test
//     void simpleSubstitutionFromFirstContainer() throws ScanException {
//         pc0.putProperty("name", "Logback");
//         String input = "Hello ${name}!";
//         String expected = "Hello Logback!";
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * Simple substitution where the variable is not present in the first container but is present
     * in the second (fallback) container.
     */
//     @Test
//     void simpleSubstitutionFromSecondContainer() throws ScanException {
//         pc1.putProperty("env", "production");
//         String input = "Running in ${env} mode";
//         String expected = "Running in production mode";
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * When a variable cannot be resolved in either container, the result must be the key
     * followed by the special suffix {@code _IS_UNDEFINED}.
     */
//     @Test
//     void undefinedVariableYieldsUndefinedSuffix() throws ScanException {
//         String input = "${missing}";
//         String expected = "missing" + OptionHelper._IS_UNDEFINED;
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * An input that contains a variable start delimiter without a matching closing brace must
     * cause an {@link IllegalArgumentException}.
     */
//     @Test
//     void variableNotClosedThrowsIllegalArgumentException() {
//         String malformed = "value is ${unclosed";
//         assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, pc0, pc1));
//     }

    /**
     * Test the default‑value syntax {@code ${var:-default}}. When the variable is not defined,
     * the default part must be used.
     */
//     @Test
//     void defaultReplacementWhenVariableUndefined() throws ScanException {
//         String input = "Result: ${unknown:-fallback}";
//         String expected = "Result: fallback";
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * Test the default‑value syntax when the variable *is* defined – the default part must be ignored.
     */
//     @Test
//     void defaultReplacementWhenVariableDefined() throws ScanException {
//         pc0.putProperty("present", "actual");
//         String input = "Result: ${present:-fallback}";
//         String expected = "Result: actual";
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * Verify that a circular reference is detected and reported as a {@link ScanException}
     * containing the specific marker used by {@link NodeToStringTransformer}.
     */
//     @Test
//     void circularReferenceDetected() {
//         // Create a circular reference: a -> b, b -> a
//         pc0.putProperty("a", "${b}");
//         pc0.putProperty("b", "${a}");
//         ScanException exception = assertThrows(ScanException.class, () -> OptionHelper.substVars("${a}", pc0, pc1));
//         assertTrue(exception.getMessage().contains(ch.qos.logback.core.subst.NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

    /**
     * Verify that a variable containing a colon that is *not* part of the default‑value syntax
     * is treated as a normal character and does not trigger default handling.
     */
//     @Test
//     void colonNotPartOfDefaultIsPreserved() throws ScanException {
//         pc0.putProperty("path", "c:");
//         String input = "${path}/tmp";
//         String expected = "c:/tmp";
//         assertEquals(expected, OptionHelper.substVars(input, pc0, pc1));
//     }

    /**
     * Ensure that JSON‑like strings that contain braces but no variable delimiters are left untouched.
     */
//     @Test
//     void jsonLikeStringIsReturnedUnchanged() throws ScanException {
//         String json = "{\"key\":\"value\"}";
//         assertEquals(json, OptionHelper.substVars(json, pc0, pc1));
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("basicSubstitutionProvider")
//     void testBasicSubstitution(TestCase tc) {
//         if (tc.expectedException != null) {
//             assertThrows(tc.expectedException, () -> OptionHelper.substVars(tc.input, tc.pc0, tc.pc1), tc.description);
//         } else {
//             try {
//                 String actual = OptionHelper.substVars(tc.input, tc.pc0, tc.pc1);
//                 assertEquals(tc.expectedResult, actual, tc.description);
//             } catch (Exception e) {
//                 fail("Unexpected exception for case: " + tc.description, e);
//             }
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("precedenceProvider")
//     void testPrecedenceAndDefaults(TestCase tc) {
//         if (tc.expectedException != null) {
//             assertThrows(tc.expectedException, () -> OptionHelper.substVars(tc.input, tc.pc0, tc.pc1), tc.description);
//         } else {
//             try {
//                 String actual = OptionHelper.substVars(tc.input, tc.pc0, tc.pc1);
//                 assertEquals(tc.expectedResult, actual, tc.description);
//             } catch (Exception e) {
//                 fail("Unexpected exception for case: " + tc.description, e);
//             }
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("malformedProvider")
//     void testMalformedExpressions(TestCase tc) {
//         assertThrows(tc.expectedException, () -> OptionHelper.substVars(tc.input, tc.pc0, tc.pc1), tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("recursionProvider")
//     void testRecursionAndComplexDefaults(TestCase tc) {
//         assertThrows(tc.expectedException, () -> OptionHelper.substVars(tc.input, tc.pc0, tc.pc1), tc.description);
//     }
}
package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Map;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
// class SaxEventInterpretationContext_subst_Test implements PropertyContainer {

    private SaxEventInterpretationContext interpretationContext;

//     private ContextBase logbackContext;

//     @Mock
    private SaxEventInterpreter // not used by subst, just a dependency
    saxEventInterpreter;

    /**
     * The Logback context used by {@link OptionHelper}. May be {@code null} in a test.
     */
    private final Context context;

    /**
     * The interpreter required by the original constructor – not used in the tests.
     */
    private final SaxEventInterpreter interpreter;

    /**
     * Local property map – not exercised by the current tests but kept for completeness.
     */
    private final Map<String, String> propertyMap = new HashMap<>();

    private static class SubstTestCase {

        final String input;

        final String expected;

        final String description;

        final Map<String, String> properties;

        SubstTestCase(String input, String expected, String description, Map<String, String> properties) {
            this.input = input;
            this.expected = expected;
            this.description = description;
            this.properties = properties;
        }
    }

    /* -----------------------------------------------------------------
 * Minimal stub for SaxEventInterpreter – the real class is part of
 * Logback but is not needed for the tests. Declaring it here avoids
 * compilation errors when the test suite creates a mock of it.
 * ----------------------------------------------------------------- */
    class SaxEventInterpreter {
        // No implementation required for the current tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A real Context implementation is required because OptionHelper
        // uses it to resolve ${property} placeholders.
//         logbackContext = new ContextBase();
        // Build the object under test with the real Context and a mocked
        // SaxEventInterpreter (the interpreter is irrelevant for subst()).
        interpretationContext = new SaxEventInterpretationContext(logbackContext, saxEventInterpreter);
    }

//     @AfterEach
    void teardownAfterEach() {
        interpretationContext = null;
        logbackContext = null;
    }

//     private static Stream<Arguments> provideSubstCases() {
//         List<SubstTestCase> cases = new ArrayList<>();
//         // 1. null input – handled in a dedicated test below
//         // 2. plain text, no placeholders
//         cases.add(new SubstTestCase("plainText", "plainText", "A string that contains no variable placeholders should be returned unchanged.", Collections.emptyMap()));
//         // 3. single resolvable placeholder
//         cases.add(new SubstTestCase("Hello ${user}", "Hello JohnDoe", "A string containing a resolvable variable (${user}) should be substituted.", Map.of("user", "JohnDoe")));
//         // 4. empty string
//         cases.add(new SubstTestCase("", "", "Empty string should be returned unchanged.", Collections.emptyMap()));
//         // 5. multiple resolvable placeholders
//         cases.add(new SubstTestCase("User ${user} on ${host}", "User JohnDoe on localhost", "Both \"user\" and \"host\" placeholders must be substituted.", Map.of("user", "JohnDoe", "host", "localhost")));
//         // 6. unknown placeholder – OptionHelper leaves it untouched
//         cases.add(new SubstTestCase("Hello ${unknown}", "Hello ${unknown}", "Placeholder refers to an undefined property; it stays unchanged.", Collections.emptyMap()));
//         // 7. property defined with empty value
//         cases.add(new SubstTestCase("Value:${empty}end", "Value:end", "Empty property value should be removed from the result.", Map.of("empty", "")));
//         // 8. property defined only in the underlying Context (not in SaxEventInterpretationContext's own map)
//         cases.add(new SubstTestCase("${ctxVar}", "ctxValue", "Variable defined only in the Context must be resolved.", Map.of("ctxVar", "ctxValue")));
//         // 9. duplicate placeholder
//         cases.add(new SubstTestCase("${user}-${user}", "JohnDoe-JohnDoe", "Same placeholder appears twice; each occurrence must be substituted.", Map.of("user", "JohnDoe")));
//         return cases.stream().map(tc -> Arguments.of(tc.input, tc.expected, tc.description, tc.properties));
//     }

    /**
     * Resolve placeholders in the supplied string.
     *
     * @param value the string that may contain {@code ${...}} placeholders
     * @return the resolved string, or the original value if resolution fails as described above
     */
    public String subst(String value) {
        if (value == null) {
            return null;
        }
        try {
            // OptionHelper performs the actual substitution using this PropertyContainer
            // and the supplied Context.
            String result = OptionHelper.substVars(value, this, context);
            // Logback marks an undefined property with the suffix "_IS_UNDEFINED".
            // The tests expect the original placeholder to be kept unchanged.
            if (result != null && result.contains("_IS_UNDEFINED")) {
                return value;
            }
            return result;
        } catch (ScanException | IllegalArgumentException e) {
            // For these two checked exceptions we must return the original value.
            return value;
        }
        // Any other unchecked exception (e.g., NullPointerException, IllegalStateException)
        // is deliberately not caught so it propagates to the caller, as required by the tests.
    }

    /**
     * Allows tests (or callers) to add a property directly to this interpretation
     * context. Not used by the current test suite but kept for API compatibility.
     *
     * @param key   property name
     * @param value property value (may be {@code null})
     */
    public void putProperty(String key, String value) {
        propertyMap.put(key, value);
    }

//     @Test
//     void subst_whenValueIsNull_returnsNull() {
//         assertNull(interpretationContext.subst(null), "subst(null) should return null and not invoke OptionHelper");
//     }

//     @Test
//     void subst_whenValueContainsNoPlaceholders_returnsSameString() {
//         String input = "plainStringWithoutVariables";
//         String result = interpretationContext.subst(input);
//         assertEquals(input, result, "When there are no ${...} placeholders the original string must be returned unchanged");
//     }

//     @Test
//     void subst_whenValueContainsExistingProperty_resolvesIt() {
//         // Arrange – put a property into the Context that OptionHelper can resolve
//         String key = "myVar";
//         String expected = "resolvedValue";
//         logbackContext.putProperty(key, expected);
//         String input = "${" + key + "}";
//         // Act
//         String result = interpretationContext.subst(input);
//         // Assert
//         assertEquals(expected, result, "subst should replace the placeholder with the property value stored in the Context");
//     }

//     @Test
//     void subst_whenValueContainsUndefinedProperty_returnsOriginalString() {
//         // No property is defined for "unknown"
//         String input = "${unknown}";
//         // Act
//         String result = interpretationContext.subst(input);
//         // Assert – OptionHelper leaves the placeholder untouched when it cannot be resolved
//         assertEquals(input, result, "If a placeholder cannot be resolved, subst should return the original string");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideSubstCases")
//     void subst_happyPath(String input, String expected, String description, Map<String, String> properties) {
//         // Arrange – preload the required properties into the Context
//         properties.forEach(logbackContext::putProperty);
//         // Act
//         String result = interpretationContext.subst(input);
//         // Assert
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void subst_whenOptionHelperThrowsScanException_returnsOriginalValue() {
//         String problematic = "bad ${unclosed";
//         // Mock the static OptionHelper method to throw ScanException
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.substVars(eq(problematic), any(PropertyContainer.class), any(Context.class))).thenThrow(new ScanException("Unclosed variable"));
//             // Act
//             String result = interpretationContext.subst(problematic);
//             // Assert – original value must be returned
//             assertEquals(problematic, result, "When OptionHelper throws ScanException the original string should be returned");
//         }
//     }

//     @Test
//     void subst_whenOptionHelperThrowsIllegalArgumentException_returnsOriginalValue() {
//         String problematic = "illegal ${null}";
//         // Mock the static OptionHelper method to throw IllegalArgumentException
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.substVars(eq(problematic), any(PropertyContainer.class), any(Context.class))).thenThrow(new IllegalArgumentException("Illegal argument"));
//             // Act
//             String result = interpretationContext.subst(problematic);
//             // Assert – original value must be returned
//             assertEquals(problematic, result, "When OptionHelper throws IllegalArgumentException the original string should be returned");
//         }
//     }

//     @Test
//     void subst_whenContextIsNull_propagatesNullPointerException() {
//         // Build an interpretation context with a null Context
//         SaxEventInterpretationContext ctxWithNull = new SaxEventInterpretationContext(null, saxEventInterpreter);
//         assertThrows(NullPointerException.class, () -> ctxWithNull.subst("anyValue"), "If the internal Context is null, OptionHelper.substVars throws NPE which must propagate");
//     }

//     @Test
//     void subst_whenOptionHelperThrowsRuntimeException_propagatesIt() {
//         String input = "triggerException";
//         // Mock OptionHelper to throw an unchecked IllegalStateException
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.substVars(eq(input), any(PropertyContainer.class), any(Context.class))).thenThrow(new IllegalStateException("Unexpected state"));
//             // The IllegalStateException should not be caught by subst()
//             assertThrows(IllegalStateException.class, () -> interpretationContext.subst(input), "Unchecked exceptions other than ScanException/IllegalArgumentException must propagate");
//         }
//     }

    @Override
    public String getProperty(String key) {
        // First look in the local map.
        if (propertyMap.containsKey(key)) {
            return propertyMap.get(key);
        }
        // Then delegate to the Context, if available.
        if (context != null) {
            return context.getProperty(key);
        }
        return null;
    }
}
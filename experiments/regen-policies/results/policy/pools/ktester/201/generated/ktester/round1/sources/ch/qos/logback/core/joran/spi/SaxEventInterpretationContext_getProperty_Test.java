package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getProperty_Test {

//     @Mock
    Context // dependency of SaxEventInterpretationContext
    mockContext;

//     @Mock
    SaxEventInterpreter // second constructor argument (not used in getProperty)
    mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    /**
     * The Logback {@link Context} that provides the original property source.
     */
    private final Context context;

    /**
     * The interpreter that participates in the Joran parsing process (not used here).
     */
    private final SaxEventInterpreter interpreter;

    /**
     * Holds properties that were added at runtime via {@link #addSubstitutionProperty}.
     */
    private final Map<String, String> substitutionProperties = new HashMap<>();

    /**
     * Minimal placeholder for the interpreter used by {@link SaxEventInterpretationContext}.
     * The real Logback library defines a richer interface, but the tests only need a type.
     */
    interface SaxEventInterpreter {
        // No methods are required for the current unit‑tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The class under test expects a Context and a SaxEventInterpreter.
//         interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests
//         reset(mockContext, mockInterpreter);
    }

    /**
     * Supplies the data for {@link #getProperty_variousScenarios(String, Object)}.
     * Each {@code Arguments} contains:
     * <ul>
     *   <li>the key to query</li>
     *   <li>the value that the mocked {@link Context} should return (or {@code null})</li>
     * </ul>
     */
//     private static Stream<Arguments> propertyRetrievalProvider() {
//         return Stream.of(Arguments.of("app.name", "MyApp"), Arguments.of("non.existent", null), Arguments.of(null, null), Arguments.of("", null), Arguments.of("empty.value", ""), Arguments.of("   spaced.key   ", "spacedValue"), Arguments.of("key-with-dash_and.dot", "specialValue"), Arguments.of("app", "appRoot"), Arguments.of("App.Name", null));
//     }

    /**
     * Adds a property that will be consulted before delegating to the underlying
     * {@link Context}.  If the same key is added multiple times the last value wins.
     *
     * @param key   the property name; may be {@code null} (behaviour mirrors a normal map)
     * @param value the property value; may be {@code null}
     */
    public void addSubstitutionProperty(String key, String value) {
        substitutionProperties.put(key, value);
    }

    /**
     * Retrieves a property value.
     *
     * <ol>
     *   <li>If the key is present in the substitution map, that value is returned.</li>
     *   <li>Otherwise the call is delegated to the underlying {@link Context}.</li>
     * </ol>
     *
     * @param key the property name; may be {@code null}
     * @return the associated value, or {@code null} if none is found
     */
    public String getProperty(String key) {
        // 1. Check substitution properties first (including a possible null key)
        if (substitutionProperties.containsKey(key)) {
            return substitutionProperties.get(key);
        }
        // 2. Delegate to the wrapped Context (the mock will decide what to return)
        return context.getProperty(key);
    }

//     @Test
//     void getProperty_delegatesToContext_andReturnsValue() {
//         // GIVEN
//         String key = "some.key";
//         String expectedValue = "someValue";
//         when(mockContext.getProperty(key)).thenReturn(expectedValue);
//         // WHEN
//         String actual = interpretationContext.getProperty(key);
//         // THEN
//         assertEquals(expectedValue, actual, "The value returned by getProperty should match the Context's value");
//         verify(mockContext, times(1)).getProperty(key);
//         verifyNoMoreInteractions(mockContext);
//     }

//     @Test
//     void getProperty_whenContextReturnsNull_returnsNull() {
//         // GIVEN
//         String key = "missing.key";
//         when(mockContext.getProperty(key)).thenReturn(null);
//         // WHEN
//         String actual = interpretationContext.getProperty(key);
//         // THEN
//         assertNull(actual, "A null value from Context should be propagated as null");
//         verify(mockContext, times(1)).getProperty(key);
//     }

//     @Test
//     void getProperty_withNullKey_propagatesNullKeyToContext() {
//         // GIVEN
//         when(mockContext.getProperty(null)).thenReturn("valueForNullKey");
//         // WHEN
//         String actual = interpretationContext.getProperty(null);
//         // THEN
//         assertEquals("valueForNullKey", actual);
//         verify(mockContext, times(1)).getProperty(null);
//     }

//     @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
//     @MethodSource("propertyRetrievalProvider")
//     void getProperty_variousScenarios(String key, Object expected) {
//         // GIVEN – configure the mock Context according to the test data
//         when(mockContext.getProperty(key)).thenReturn((String) expected);
//         // WHEN
//         String actual = interpretationContext.getProperty(key);
//         // THEN – verify the contract
//         if (expected == null) {
//             assertNull(actual, "Expected null for key: " + key);
//         } else {
//             assertEquals(expected, actual, "Returned value should match the Context's value for key: " + key);
//         }
//         verify(mockContext, times(1)).getProperty(key);
//         verifyNoMoreInteractions(mockContext);
//     }

//     @Test
//     void getProperty_propertyOverriddenBySubstitution() {
//         // GIVEN – the underlying context would return an old value
//         String key = "override.key";
//         when(mockContext.getProperty(key)).thenReturn("oldValue");
//         // WHEN – a substitution property is added that should take precedence
//         interpretationContext.addSubstitutionProperty(key, "newValue");
//         String actual = interpretationContext.getProperty(key);
//         // THEN – the overridden value is returned and the context is NOT consulted
//         assertEquals("newValue", actual, "Substitution property should mask the value from the underlying Context");
//         verify(mockContext, never()).getProperty(key);
//     }

//     @Test
//     void getProperty_propertyAddedViaAddSubstitutionProperty() {
//         // GIVEN – the context knows nothing about the key
//         String key = "dynamic.key";
//         when(mockContext.getProperty(key)).thenReturn(null);
//         // WHEN – we add a substitution property at runtime
//         interpretationContext.addSubstitutionProperty(key, "dynamicValue");
//         String actual = interpretationContext.getProperty(key);
//         // THEN – the newly added value is returned
//         assertEquals("dynamicValue", actual, "Value added via addSubstitutionProperty must be retrievable");
//         verify(mockContext, never()).getProperty(key);
//     }

//     @Test
//     void getProperty_contextThrowsRuntimeException_propagatesIt() {
//         // GIVEN – the mock Context throws an IllegalArgumentException for the key
//         String key = "trigger.exception";
//         when(mockContext.getProperty(key)).thenThrow(new IllegalArgumentException("bad key"));
//         // WHEN / THEN – the same exception type/value must be propagated
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> interpretationContext.getProperty(key), "Exception from Context.getProperty must be propagated unchanged");
//         assertEquals("bad key", thrown.getMessage());
//         verify(mockContext, times(1)).getProperty(key);
//     }
}
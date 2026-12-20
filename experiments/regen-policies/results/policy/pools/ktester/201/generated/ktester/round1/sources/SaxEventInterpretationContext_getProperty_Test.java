package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getProperty_Test {

    @Mock
    Context mockContext;               // dependency of SaxEventInterpretationContext

    @Mock
    SaxEventInterpreter mockInterpreter; // second constructor argument (not used in getProperty)

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test expects a Context and a SaxEventInterpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests
        reset(mockContext, mockInterpreter);
    }

    /**
     * Supplies the data for {@link #getProperty_variousScenarios(String, Object)}.
     * Each {@code Arguments} contains:
     * <ul>
     *   <li>the key to query</li>
     *   <li>the value that the mocked {@link Context} should return (or {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> propertyRetrievalProvider() {
        return Stream.of(
                Arguments.of("app.name", "MyApp"),
                Arguments.of("non.existent", null),
                Arguments.of(null, null),
                Arguments.of("", null),
                Arguments.of("empty.value", ""),
                Arguments.of("   spaced.key   ", "spacedValue"),
                Arguments.of("key-with-dash_and.dot", "specialValue"),
                Arguments.of("app", "appRoot"),
                Arguments.of("App.Name", null)
        );
    }

    @Test
    void getProperty_delegatesToContext_andReturnsValue() {
        // GIVEN
        String key = "some.key";
        String expectedValue = "someValue";
        when(mockContext.getProperty(key)).thenReturn(expectedValue);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertEquals(expectedValue, actual, "The value returned by getProperty should match the Context's value");
        verify(mockContext, times(1)).getProperty(key);
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void getProperty_whenContextReturnsNull_returnsNull() {
        // GIVEN
        String key = "missing.key";
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertNull(actual, "A null value from Context should be propagated as null");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_withNullKey_propagatesNullKeyToContext() {
        // GIVEN
        when(mockContext.getProperty(null)).thenReturn("valueForNullKey");
        // WHEN
        String actual = interpretationContext.getProperty(null);
        // THEN
        assertEquals("valueForNullKey", actual);
        verify(mockContext, times(1)).getProperty(null);
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("propertyRetrievalProvider")
    void getProperty_variousScenarios(String key, Object expected) {
        // GIVEN – configure the mock Context according to the test data
        when(mockContext.getProperty(key)).thenReturn((String) expected);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN – verify the contract
        if (expected == null) {
            assertNull(actual, "Expected null for key: " + key);
        } else {
            assertEquals(expected, actual, "Returned value should match the Context's value for key: " + key);
        }
        verify(mockContext, times(1)).getProperty(key);
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void getProperty_propertyOverriddenBySubstitution() {
        // GIVEN – the underlying context would return an old value
        String key = "override.key";
        when(mockContext.getProperty(key)).thenReturn("oldValue");
        // WHEN – a substitution property is added that should take precedence
        interpretationContext.addSubstitutionProperty(key, "newValue");
        String actual = interpretationContext.getProperty(key);
        // THEN – the overridden value is returned and the context is NOT consulted
        assertEquals("newValue", actual, "Substitution property should mask the value from the underlying Context");
        verify(mockContext, never()).getProperty(key);
    }

    @Test
    void getProperty_propertyAddedViaAddSubstitutionProperty() {
        // GIVEN – the context knows nothing about the key
        String key = "dynamic.key";
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN – we add a substitution property at runtime
        interpretationContext.addSubstitutionProperty(key, "dynamicValue");
        String actual = interpretationContext.getProperty(key);
        // THEN – the newly added value is returned
        assertEquals("dynamicValue", actual, "Value added via addSubstitutionProperty must be retrievable");
        verify(mockContext, never()).getProperty(key);
    }

//     @Test
//     void getProperty_nullInternalContext_throwsNPE() throws Exception {
//         // GIVEN – force the protected 'context' field in ContextAwareBase to null
//         Field ctxField = ContextAwareBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(interpretationContext, null);
//         // WHEN / THEN – a NullPointerException is expected regardless of the key
//         assertThrows(NullPointerException.class,
//                 () -> interpretationContext.getProperty("anyKey"),
//                 "Calling getProperty with a null internal Context should throw NPE");
//     }

    @Test
    void getProperty_contextThrowsRuntimeException_propagatesIt() {
        // GIVEN – the mock Context throws an IllegalArgumentException for the key
        String key = "trigger.exception";
        when(mockContext.getProperty(key)).thenThrow(new IllegalArgumentException("bad key"));
        // WHEN / THEN – the same exception type/value must be propagated
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> interpretationContext.getProperty(key),
                "Exception from Context.getProperty must be propagated unchanged");
        assertEquals("bad key", thrown.getMessage());
        verify(mockContext, times(1)).getProperty(key);
    }
}
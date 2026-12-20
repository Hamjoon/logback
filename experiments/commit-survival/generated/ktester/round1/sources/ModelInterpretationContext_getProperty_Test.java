package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getProperty_Test {

    @Mock
    Context // mocked Context used by ModelInterpretationContext
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ModelInterpretationContext that accepts a Context is used.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test contamination
        reset(mockContext);
    }

    /* --------------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> branchCoverageProvider() {
        return Stream.of(// key exists locally
        org.junit.jupiter.params.provider.Arguments.of("app.name", "IGNORED", "MyApp"), // key not local, present in Context
        org.junit.jupiter.params.provider.Arguments.of("log.level", "DEBUG", "DEBUG"), // key absent everywhere → null
        org.junit.jupiter.params.provider.Arguments.of("unknown.key", null, null), // null key → Context returns null (as stubbed above)
        org.junit.jupiter.params.provider.Arguments.of(null, null, null));
    }

    @Test
    void getProperty_returnsValueFromLocalPropertiesMap_whenKeyExists() {
        // GIVEN
        String key = "localKey";
        String expectedValue = "localValue";
        // populates propertiesMap
        mic.addSubstitutionProperty(key, expectedValue);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals(expectedValue, actual, "Should return the value stored in the local properties map");
        // The context should not be consulted for this key
        verifyNoInteractions(mockContext);
    }

    @Test
    void getProperty_fallsBackToContext_whenKeyNotInLocalMap() {
        // GIVEN
        String key = "missingKey";
        String expectedFromContext = "contextValue";
        // No entry is added to the local properties map, so it will be empty for this key
        when(mockContext.getProperty(key)).thenReturn(expectedFromContext);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals(expectedFromContext, actual, "Should delegate to the Context when the key is not present in the local map");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_returnsEmptyString_whenValueIsEmpty() {
        // GIVEN
        String key = "empty.value";
        // empty string as value
        mic.addSubstitutionProperty(key, "");
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals("", actual, "Empty string stored locally must be returned unchanged");
        verifyNoInteractions(mockContext);
    }

    @Test
    void getProperty_delegatesToContext_whenLocalValueIsNull() {
        // GIVEN
        String key = "null.value";
        // explicit null in local map
        mic.addSubstitutionProperty(key, null);
        String contextValue = "CONTEXT_VAL";
        when(mockContext.getProperty(key)).thenReturn(contextValue);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals(contextValue, actual, "When the local map contains a null value, the method should fall back to the Context");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_fallsBackWhenLocalMapIsEmpty() {
        // GIVEN
        String key = "only.in.context";
        String contextValue = "CTX_ONLY";
        when(mockContext.getProperty(key)).thenReturn(contextValue);
        // No local entry added – propertiesMap stays empty
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals(contextValue, actual, "With an empty local map the method must delegate to the Context");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_prefersLocalOverContext_whenBothContainKey() {
        // GIVEN
        String key = "conflict.key";
        String localValue = "LOCAL_VAL";
        String contextValue = "CONTEXT_VAL";
        mic.addSubstitutionProperty(key, localValue);
        when(mockContext.getProperty(key)).thenReturn(contextValue);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertEquals(localValue, actual, "Local propertiesMap should take precedence over the Context");
        // Context must not be consulted because the local value is non‑null
        verifyNoInteractions(mockContext);
    }

    @Test
    void getProperty_returnsNull_whenKeyAbsentEverywhere() {
        // GIVEN
        String key = "unknown.key";
        // explicit null from Context
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertNull(actual, "When key is missing in both maps the result must be null");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_delegatesToContext_whenKeyIsNull() {
        // GIVEN
        String key = null;
        // Context returns null for null key
        when(mockContext.getProperty(null)).thenReturn(null);
        // WHEN
        String actual = mic.getProperty(key);
        // THEN
        assertNull(actual, "Null key should be passed through to Context and return null");
        verify(mockContext, times(1)).getProperty(null);
    }

    @Test
    void getProperty_throws_NullPointerException_whenContextIsNull_andKeyNotLocal() {
        // GIVEN
        String key = "missing.key";
        // Force the inherited 'context' field to null via reflection
        setField(mic, "context", null);
        // Ensure the local map does NOT contain the key
        // (no need to touch propertiesMap – it is already non‑null)
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mic.getProperty(key), "If the Context is null and the key is not found locally, a NPE is expected");
    }

    @Test
    void getProperty_throws_NullPointerException_whenPropertiesMapIsNull() {
        // GIVEN
        String key = "some.key";
        // Set the internal propertiesMap to null
        setField(mic, "propertiesMap", null);
        // Context is present but should never be reached because the NPE occurs first
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mic.getProperty(key), "Calling getProperty with a null propertiesMap must throw NPE before any fallback");
    }

    @Test
    void getProperty_throws_NullPointerException_whenPropertiesMapAndKeyAreNull() {
        // GIVEN
        setField(mic, "propertiesMap", null);
        // key is null
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mic.getProperty(null), "Null propertiesMap together with a null key must result in NPE");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: key={0} → expected={2}")
    @MethodSource("branchCoverageProvider")
    void getProperty_branchCoverage(String key, String contextReturn, Object expected) {
        // Setup: populate local map only when the test case requires it
        if ("app.name".equals(key)) {
            mic.addSubstitutionProperty(key, "MyApp");
        } else if ("null.value".equals(key)) {
            mic.addSubstitutionProperty(key, null);
        }
        // other keys are left absent locally
        // Mock Context according to the scenario
        when(mockContext.getProperty(key)).thenReturn(contextReturn);
        // Execute
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> mic.getProperty(key));
        } else {
            String actual = mic.getProperty(key);
            assertEquals(expected, actual);
        }
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getBeanDescriptionCache_Test {

    @Mock
    Context // Mockito will provide a mock Context
    mockContext;

    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
        // Each test gets a brand‑new context instance.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void getBeanDescriptionCache_returnsNonNullInstance() {
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        assertNotNull(cache, "BeanDescriptionCache should not be null");
        assertTrue(cache instanceof BeanDescriptionCache, "Returned object should be an instance of BeanDescriptionCache");
    }

    @Test
    void getBeanDescriptionCache_returnsSameInstanceOnRepeatedCalls() {
        BeanDescriptionCache firstCall = mic.getBeanDescriptionCache();
        BeanDescriptionCache secondCall = mic.getBeanDescriptionCache();
        assertSame(firstCall, secondCall, "Repeated calls to getBeanDescriptionCache should return the same instance");
    }

    @Test
    void copyConstructorCreatesDistinctBeanDescriptionCache() {
        // Original instance
        BeanDescriptionCache originalCache = mic.getBeanDescriptionCache();
        // Copy via the copy‑constructor
        ModelInterpretationContext copyMic = new ModelInterpretationContext(mic);
        BeanDescriptionCache copyCache = copyMic.getBeanDescriptionCache();
        assertNotNull(copyCache, "BeanDescriptionCache of the copied context should not be null");
        assertNotSame(originalCache, copyCache, "Copy constructor should create a new BeanDescriptionCache, not reuse the original");
    }

    @Test
    @DisplayName("Cache remains mutable – external mutation is visible on subsequent calls")
    void getBeanDescriptionCache_mutationIsVisible() throws Exception {
        // Obtain the cache instance.
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();
        // --------------------------------------------------------------------
        // Use reflection to reach the internal mutable map of BeanDescriptionCache.
        // The actual field name in Logback is "cache", but we fall back to any
        // Map‑typed field if the name differs, keeping the test robust.
        // --------------------------------------------------------------------
        Field mapField = null;
        for (Field f : cache.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull(mapField, "Unable to locate internal Map field in BeanDescriptionCache");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(cache);
        assertNotNull(internalMap, "Internal map should not be null");
        // Perform a harmless mutation: put a dummy entry.
        String dummyKey = "dummyKey";
        String dummyValue = "dummyValue";
        internalMap.put(dummyKey, dummyValue);
        // Retrieve the cache again and verify the mutation persists.
        BeanDescriptionCache cacheAfterMutation = mic.getBeanDescriptionCache();
        assertSame(cache, cacheAfterMutation, "Cache reference must stay the same after external mutation");
        // Re‑access the internal map of the second reference.
        @SuppressWarnings("unchecked")
        Map<Object, Object> mapAfter = (Map<Object, Object>) mapField.get(cacheAfterMutation);
        assertTrue(mapAfter.containsKey(dummyKey), "Mutated entry should be present in the cache after a second call");
        assertEquals(dummyValue, mapAfter.get(dummyKey), "Mutated entry should retain the correct value");
    }
}

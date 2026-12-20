package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Unit tests for {@link BeanDescriptionCache}.
 *
 * The tests focus on the caching behaviour, lazy initialisation of the
 * {@link BeanDescriptionFactory} and that different classes receive different
 * {@link BeanDescription} instances while the same class receives the same
 * instance on subsequent calls.
 *
 * No external libraries (e.g. Mockito) are used – only the public API that is
 * listed in the problem statement.
 */
public class BeanDescriptionCacheTest {

    /**
     * Helper method to obtain the value of a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper method to set a private field to a known value via reflection.
     * Used only for sanity‑checking that the field is initially {@code null}.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Verify that the {@link BeanDescriptionFactory} is created lazily – i.e.
     * it is {@code null} before the first call to {@code getBeanDescription}
     * and becomes non‑null afterwards.
     */
    @Test
    public void testFactoryIsCreatedLazily() throws Exception {
        // Pass {@code null} as the Context – the cache does not need a real context
        BeanDescriptionCache cache = new BeanDescriptionCache(null);

        // The factory should be null before any operation
        Object factoryBefore = getPrivateField(cache, "beanDescriptionFactory");
        assertNull("Factory must be null before first use", factoryBefore);

        // Trigger creation by requesting a description
        BeanDescription bd = cache.getBeanDescription(String.class);
        assertNotNull("BeanDescription must not be null", bd);

        // Now the factory must have been instantiated
        Object factoryAfter = getPrivateField(cache, "beanDescriptionFactory");
        assertNotNull("Factory must be instantiated after first use", factoryAfter);
    }

    /**
     * The cache must return the *same* {@link BeanDescription} instance for
     * subsequent requests of the *same* class.
     */
    @Test
    public void testSameClassReturnsSameBeanDescription() {
        BeanDescriptionCache cache = new BeanDescriptionCache(null);

        BeanDescription first = cache.getBeanDescription(Integer.class);
        BeanDescription second = cache.getBeanDescription(Integer.class);

        assertSame("Repeated calls for the same class must return the same BeanDescription instance",
                first, second);
    }

    /**
     * Different classes must receive different {@link BeanDescription}
     * objects – the cache stores one entry per class.
     */
    @Test
    public void testDifferentClassesReturnDifferentBeanDescriptions() {
        BeanDescriptionCache cache = new BeanDescriptionCache(null);

        BeanDescription stringDesc = cache.getBeanDescription(String.class);
        BeanDescription intDesc    = cache.getBeanDescription(Integer.class);

        assertNotSame("Different classes must not share the same BeanDescription instance",
                stringDesc, intDesc);
    }

    /**
     * Verify that the internal map grows exactly as many entries as distinct
     * classes for which a description has been requested.
     */
    @Test
    public void testCacheMapSizeMatchesDistinctClasses() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(null);

        // Initially the map must be empty
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> mapBefore = (Map<Class<?>, BeanDescription>) getPrivateField(cache, "classToBeanDescription");
        assertTrue("Cache map should be empty before any request", mapBefore.isEmpty());

        // Request descriptions for three distinct classes
        cache.getBeanDescription(String.class);
        cache.getBeanDescription(Integer.class);
        cache.getBeanDescription(Double.class);

        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> mapAfter = (Map<Class<?>, BeanDescription>) getPrivateField(cache, "classToBeanDescription");
        assertEquals("Cache map must contain exactly three entries", 3, mapAfter.size());

        // Request again a class that is already cached; size must stay unchanged
        cache.getBeanDescription(Integer.class);
        assertEquals("Cache map size must not increase when requesting an already cached class",
                3, mapAfter.size());
    }

    /**
     * Ensure that the cache can handle a {@code null} class argument gracefully.
     * The implementation uses {@link HashMap} which accepts {@code null} keys,
     * but the factory will be called with {@code null} – we expect a
     * {@link NullPointerException} from the factory (as per typical behaviour)
     * and we verify that the exception is propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testNullClassThrowsException() {
        BeanDescriptionCache cache = new BeanDescriptionCache(null);
        // This should throw because the underlying factory cannot create a description for null
        cache.getBeanDescription(null);
    }
}

package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------- */

    /** Simple concrete BeanDescription that can be instantiated. */
    private static class TestBeanDescription extends BeanDescription {
        public TestBeanDescription(Class<?> clazz) {
            super(clazz,
                  Collections.<String, Method>emptyMap(),
                  Collections.<String, Method>emptyMap(),
                  Collections.<String, Method>emptyMap());
        }
    }

    /** BeanDescriptionFactory that creates a TestBeanDescription.
     *  It deliberately throws NullPointerException when the supplied class is null
     *  to make the edge‑case test deterministic. */
    private static class TestBeanDescriptionFactory extends BeanDescriptionFactory {
        public TestBeanDescriptionFactory(Context context) {
            super();
            setContext(context);
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            if (clazz == null) {
                throw new NullPointerException("Class argument is null");
            }
            return new TestBeanDescription(clazz);
        }
    }

    /** -----------------------------------------------------------------------
     *  Test fixture
     * ----------------------------------------------------------------------- */
    private BeanDescriptionCache cache;

    @Before
    public void setUp() throws Exception {
        // Pass null as Context – the test factories do not need a real Context.
        cache = new BeanDescriptionCache(null);

        // Replace the internal BeanDescriptionFactory with our deterministic test factory.
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        factoryField.set(cache, new TestBeanDescriptionFactory(null));
    }

    /** -----------------------------------------------------------------------
     *  Public method list (extracted from the source)
     *
     *  1. BeanDescriptionCache(Context context)               – constructor
     *  2. BeanDescription getBeanDescription(Class<?> clazz)
     * ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetBeanDescriptionReturnsSameInstanceForSameClass() {
        Class<?> clazz = String.class;

        BeanDescription first = cache.getBeanDescription(clazz);
        BeanDescription second = cache.getBeanDescription(clazz);

        // The cache must return the exact same instance on subsequent calls.
        assertSame("Cache should return the same BeanDescription instance for the same class",
                   first, second);
    }

    @Test
    public void testGetBeanDescriptionReturnsDifferentInstancesForDifferentClasses() {
        BeanDescription desc1 = cache.getBeanDescription(Integer.class);
        BeanDescription desc2 = cache.getBeanDescription(Double.class);

        // Different classes must result in different BeanDescription objects.
        assertNotSame("Different classes should produce different BeanDescription instances",
                      desc1, desc2);
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrowsException() {
        // Our TestBeanDescriptionFactory throws NPE when clazz is null.
        cache.getBeanDescription(null);
    }

    @Test
    public void testCachePopulationAfterFirstCall() throws Exception {
        // Verify that after the first call the internal map contains the entry.
        Class<?> target = Boolean.class;
        cache.getBeanDescription(target);

        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);

        assertTrue("Internal cache map should contain the class after getBeanDescription",
                   internalMap.containsKey(target));
        assertEquals("The cached BeanDescription should be the one returned by the factory",
                     internalMap.get(target), cache.getBeanDescription(target));
    }

    /** -----------------------------------------------------------------------
     *  Additional sanity test – ensure that the cache is initially empty.
     * ----------------------------------------------------------------------- */
    @Test
    public void testCacheIsInitiallyEmpty() throws Exception {
        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);

        assertTrue("Cache map should be empty upon construction", internalMap.isEmpty());
    }
}

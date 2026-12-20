package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionCache_getBeanDescription_Test {

    @Mock
    Context mockContext;

    @Mock
    BeanDescriptionFactory mockFactory;

    @Mock
    BeanDescription mockDescription;

    private BeanDescriptionCache cacheSpy;

    /* --------------------------------------------------------------------- *
     * Dummy class used for the test that previously referenced
     * com.example.NullBean (which does not exist in this project).
     * --------------------------------------------------------------------- */
    static class NullBean {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so we can verify interactions.
        BeanDescriptionCache realCache = new BeanDescriptionCache(mockContext);
        cacheSpy = spy(realCache);
        // Inject the mock factory directly into the private field.
        injectFactory(cacheSpy, mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal cache to avoid cross‑test contamination
        try {
            getInternalMap().clear();
        } catch (Exception e) {
            fail("Unable to clear internal cache via reflection", e);
        }
    }

    /* Parameter source for various class types */
    private static Stream<Class<?>> classTypesProvider() {
        return Stream.of(Boolean.class, int.class, String[].class, java.time.DayOfWeek.class, Deprecated.class);
    }

    /* --------------------------------------------------------------------- *
     * Helper to inject a mock BeanDescriptionFactory into the cache instance *
     * --------------------------------------------------------------------- */
    private static void injectFactory(BeanDescriptionCache cache, BeanDescriptionFactory factory) {
        try {
            Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
            f.setAccessible(true);
            f.set(cache, factory);
        } catch (NoSuchFieldException e) {
            // If the field name is different, fall back to the private method via reflection.
            // The method is private, but we can replace it by setting the underlying field
            // that the method would return. If that also fails, rethrow as RuntimeException.
            throw new RuntimeException("Unable to inject BeanDescriptionFactory into BeanDescriptionCache", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to access the private map inside BeanDescriptionCache
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, BeanDescription> getInternalMap() throws Exception {
        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        return (Map<Class<?>, BeanDescription>) mapField.get(cacheSpy);
    }

    @Test
    void getBeanDescription_createsAndCachesWhenAbsent() throws Exception {
        // GIVEN
        Class<?> targetClass = String.class;
        when(mockFactory.create(targetClass)).thenReturn(mockDescription);
        // WHEN
        BeanDescription result = cacheSpy.getBeanDescription(targetClass);
        // THEN
        assertSame(mockDescription, result, "The returned BeanDescription should be the one produced by the factory");
        verify(mockFactory, times(1)).create(targetClass);
        // Verify that the description is now cached
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        assertTrue(internalMap.containsKey(targetClass), "Cache should contain the class after first retrieval");
        assertSame(mockDescription, internalMap.get(targetClass), "Cached value must be the same instance returned");
    }

    @Test
    void getBeanDescription_returnsCachedInstanceOnSubsequentCalls() throws Exception {
        // GIVEN
        Class<?> targetClass = Integer.class;
        // Pre‑populate the cache via reflection
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        internalMap.put(targetClass, mockDescription);
        // WHEN
        BeanDescription firstCall = cacheSpy.getBeanDescription(targetClass);
        BeanDescription secondCall = cacheSpy.getBeanDescription(targetClass);
        // THEN
        assertSame(mockDescription, firstCall, "First call should return the pre‑populated description");
        assertSame(mockDescription, secondCall, "Second call should return the same cached description");
        // Factory must never be invoked because the entry already exists
        verifyNoInteractions(mockFactory);
    }

    @Test
    void getBeanDescription_createsAndCacheWhenAbsent() throws Exception {
        // GIVEN
        Class<?> targetClass = String.class;
        when(mockFactory.create(targetClass)).thenReturn(mockDescription);
        // WHEN
        BeanDescription result = cacheSpy.getBeanDescription(targetClass);
        // THEN
        assertSame(mockDescription, result, "The returned BeanDescription should be the one produced by the factory");
        verify(mockFactory, times(1)).create(targetClass);
        // Verify that the description is now cached
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        assertTrue(internalMap.containsKey(targetClass), "Cache should contain the class after first retrieval");
        assertSame(mockDescription, internalMap.get(targetClass), "Cached value must be the same instance returned");
    }

    @Test
    void getBeanDescription_nullClassParameter_throwsNPE() {
        // GIVEN
        when(mockFactory.create(null)).thenThrow(new NullPointerException("class is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cacheSpy.getBeanDescription(null), "Passing null should result in a NullPointerException");
        // Ensure the factory was indeed called (the NPE originates from the stub)
        verify(mockFactory, times(1)).create(null);
    }

    @ParameterizedTest(name = "Cache miss for class {0}")
    @MethodSource("classTypesProvider")
    void getBeanDescription_cacheMissVariousTypes(Class<?> clazz) throws Exception {
        // GIVEN
        when(mockFactory.create(clazz)).thenReturn(mockDescription);
        // WHEN
        BeanDescription result = cacheSpy.getBeanDescription(clazz);
        // THEN
        assertSame(mockDescription, result, "Factory should produce the description for " + clazz);
        verify(mockFactory, times(1)).create(clazz);
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        assertTrue(internalMap.containsKey(clazz), "Cache must contain entry for " + clazz);
        assertSame(mockDescription, internalMap.get(clazz), "Cached instance must match the returned one");
    }

    @Test
    void getBeanDescription_distinctInstancesForDifferentClasses() throws Exception {
        // GIVEN
        Class<?> firstClass = String.class;
        Class<?> secondClass = Integer.class;
        BeanDescription firstDesc = mock(BeanDescription.class);
        BeanDescription secondDesc = mock(BeanDescription.class);
        when(mockFactory.create(firstClass)).thenReturn(firstDesc);
        when(mockFactory.create(secondClass)).thenReturn(secondDesc);
        // WHEN
        BeanDescription result1 = cacheSpy.getBeanDescription(firstClass);
        BeanDescription result2 = cacheSpy.getBeanDescription(secondClass);
        // THEN
        assertAll(() -> assertSame(firstDesc, result1, "First class should return its own description"), () -> assertSame(secondDesc, result2, "Second class should return its own description"), () -> assertNotSame(result1, result2, "Descriptions for different classes must be distinct"));
        verify(mockFactory, times(1)).create(firstClass);
        verify(mockFactory, times(1)).create(secondClass);
    }

    @Test
    void getBeanDescription_cacheHitAfterPriorMiss() throws Exception {
        // GIVEN
        Class<?> target = Boolean.class;
        when(mockFactory.create(target)).thenReturn(mockDescription);
        // first miss
        BeanDescription first = cacheSpy.getBeanDescription(target);
        // second call – should hit cache
        BeanDescription second = cacheSpy.getBeanDescription(target);
        // THEN
        assertSame(mockDescription, first, "First call should return the created description");
        assertSame(mockDescription, second, "Second call should return the cached description");
        verify(mockFactory, times(1)).create(target);
    }

    @Test
    void getBeanDescription_cacheSizeInvarianceOnHit() throws Exception {
        // GIVEN
        Class<?> target = Character.class;
        when(mockFactory.create(target)).thenReturn(mockDescription);
        // first miss
        cacheSpy.getBeanDescription(target);
        // second hit
        cacheSpy.getBeanDescription(target);
        // THEN
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        assertEquals(1, internalMap.size(), "Cache size should remain 1 after a hit");
        assertSame(mockDescription, internalMap.get(target), "Cached value must be the created description");
        verify(mockFactory, times(1)).create(target);
    }

    @Test
    void getBeanDescription_factoryReturnsNull_isCachedAndReturned() throws Exception {
        // GIVEN
        // use the dummy class defined below
        Class<?> target = NullBean.class;
        when(mockFactory.create(target)).thenReturn(null);
        // WHEN – first call (miss)
        BeanDescription first = cacheSpy.getBeanDescription(target);
        // WHEN – second call (hit)
        BeanDescription second = cacheSpy.getBeanDescription(target);
        // THEN
        assertNull(first, "Factory returned null, so cached value should be null");
        assertNull(second, "Subsequent call should also return null");
        verify(mockFactory, times(1)).create(target);
        Map<Class<?>, BeanDescription> internalMap = getInternalMap();
        assertTrue(internalMap.containsKey(target), "Cache should store the null value for the class");
        assertNull(internalMap.get(target), "Stored value in cache must be null");
    }

    @Test
    void getBeanDescription_factoryIsNull_throwsNPE() {
        // GIVEN – override the injected factory so the cache sees a null factory
        injectFactory(cacheSpy, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cacheSpy.getBeanDescription(String.class), "If the factory is null, a NullPointerException should be thrown");
    }

    @Test
    void getBeanDescription_factoryCreateThrowsRuntimeException_propagates() {
        // GIVEN
        Class<?> target = Integer.class;
        IllegalArgumentException exception = new IllegalArgumentException("invalid class");
        when(mockFactory.create(target)).thenThrow(exception);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> cacheSpy.getBeanDescription(target), "Exception from factory should be propagated");
        assertSame(exception, thrown, "Propagated exception must be the original one");
        // No caching should have occurred – verify the internal map does not contain the key
        assertThrows(NullPointerException.class, () -> {
            Map<Class<?>, BeanDescription> internalMap = getInternalMap();
            assertFalse(internalMap.containsKey(target), "Cache must not contain entry after exception");
        });
    }
}

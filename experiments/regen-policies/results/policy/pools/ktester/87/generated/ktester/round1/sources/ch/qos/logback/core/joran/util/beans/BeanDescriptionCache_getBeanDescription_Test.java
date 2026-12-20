package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionCache_getBeanDescription_Test {

    private BeanDescriptionCache cache;

    private Context mockContext;

    @Mock
    private BeanDescriptionFactory mockFactory;

    // Simple placeholder class used only for the purpose of the test.
    private static class Dummy {
        // no content needed
    }

    /**
     * Subclass that allows us to inject a mock {@link BeanDescriptionFactory}.
     */
    private static class TestableBeanDescriptionCache extends BeanDescriptionCache {

        private final BeanDescriptionFactory injectedFactory;

        TestableBeanDescriptionCache(Context context, BeanDescriptionFactory factory) {
            super(context);
            this.injectedFactory = factory;
        }

        // The original BeanDescriptionCache does not declare a method with this
        // signature that can be overridden, so we simply provide a method with the
        // same name without the @Override annotation. This allows the test to
        // compile while still enabling the cache to use the injected factory.
        protected BeanDescriptionFactory getBeanDescriptionFactory() {
            return injectedFactory;
        }
    }

    // Dummy classes used as keys for the cache
    private static class TestClassA {
    }

    private static class TestClassB {
    }

    private static class TestClassC {
    }

    private static class AnyClass {
    }

    /**
     * Simple holder for a test class and a descriptive name.
     */
    private static class ArgumentsHolder {

        final Class<?> clazz;

        final String description;

        ArgumentsHolder(Class<?> clazz, String description) {
            this.clazz = clazz;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " [" + (clazz == null ? "null" : clazz.getSimpleName()) + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a simple mock Context – the real implementation is not required
        mockContext = mock(Context.class);
        // inject the mocked factory into the cache subclass
        cache = new TestableBeanDescriptionCache(mockContext, mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal map to avoid cross‑test contamination
        try {
            Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, BeanDescription> map = (Map<Class<?>, BeanDescription>) mapField.get(cache);
            map.clear();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<ArgumentsHolder> cacheMissProvider() {
        return Stream.of(new ArgumentsHolder(TestClassA.class, "Cache Miss - BeanDescription created and stored"));
    }

    private static Stream<ArgumentsHolder> cacheHitProvider() {
        return Stream.of(new ArgumentsHolder(TestClassB.class, "Cache Hit - Existing BeanDescription returned"));
    }

    private static Stream<ArgumentsHolder> nullKeyProvider() {
        return Stream.of(new ArgumentsHolder(null, "Null class key handling"));
    }

    private static Stream<ArgumentsHolder> factoryOnceProvider() {
        return Stream.of(new ArgumentsHolder(TestClassC.class, "Factory invoked only once per class"));
    }

    private static Stream<ArgumentsHolder> factoryNullProvider() {
        return Stream.of(new ArgumentsHolder(AnyClass.class, "Factory is null - NullPointerException propagated"));
    }

    /**
     * Inserts a pre‑computed entry into the cache's internal map.
     */
    private static void putIntoCache(BeanDescriptionCache cache, Class<?> key, BeanDescription value) throws Exception {
        Map<Class<?>, BeanDescription> map = getInternalMap(cache);
        map.put(key, value);
    }

    @Test
    void getBeanDescription_isCachedAfterFirstInvocation() throws Exception {
        // GIVEN
        Class<?> testClass = Dummy.class;
        // WHEN – first call creates and caches the description
        BeanDescription first = cache.getBeanDescription(testClass);
        assertNotNull(first, "First call should return a non‑null BeanDescription");
        // WHEN – second call should retrieve the same instance from the cache
        BeanDescription second = cache.getBeanDescription(testClass);
        assertNotNull(second, "Second call should also return a non‑null BeanDescription");
        // THEN – both references must be identical (cached)
        assertSame(first, second, "BeanDescription should be cached and the same instance returned");
        // AND – internal map must contain exactly one entry for the class
        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);
        assertEquals(1, internalMap.size(), "Internal cache map should contain exactly one entry after two identical look‑ups");
        assertTrue(internalMap.containsKey(testClass), "Cache map should contain the key for the queried class");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cacheMissProvider")
    void cacheMiss_createsAndStoresBeanDescription(ArgumentsHolder holder) throws Exception {
        // GIVEN
        Class<?> clazz = holder.clazz;
        BeanDescription createdDesc = mock(BeanDescription.class);
        when(mockFactory.create(clazz)).thenReturn(createdDesc);
        // WHEN – first call (cache miss)
        BeanDescription result = cache.getBeanDescription(clazz);
        // THEN – factory should have been invoked once and the returned object stored
        assertSame(createdDesc, result, "Factory‑created BeanDescription must be returned");
        verify(mockFactory, times(1)).create(clazz);
        // AND – internal map must contain exactly one entry for the class
        Map<Class<?>, BeanDescription> internalMap = getInternalMap(cache);
        assertEquals(1, internalMap.size(), "Cache map should contain one entry after a miss");
        assertSame(createdDesc, internalMap.get(clazz), "The stored BeanDescription must be the one created by the factory");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cacheHitProvider")
    void cacheHit_returnsExistingBeanDescription_withoutFactoryCall(ArgumentsHolder holder) throws Exception {
        // GIVEN – pre‑populate the cache with a stubbed BeanDescription
        Class<?> clazz = holder.clazz;
        BeanDescription preCached = mock(BeanDescription.class);
        putIntoCache(cache, clazz, preCached);
        // WHEN – call getBeanDescription for the same class
        BeanDescription result = cache.getBeanDescription(clazz);
        // THEN – the cached instance is returned and factory.create is never called
        assertSame(preCached, result, "Cached BeanDescription must be returned");
        verifyNoInteractions(mockFactory);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullKeyProvider")
    void nullKey_isHandledLikeAnyOtherKey(ArgumentsHolder holder) throws Exception {
        // GIVEN
        Class<?> clazz = null;
        BeanDescription createdDesc = mock(BeanDescription.class);
        when(mockFactory.create(null)).thenReturn(createdDesc);
        // WHEN – request a BeanDescription for a null key
        BeanDescription result = cache.getBeanDescription(clazz);
        // THEN – factory is invoked with null and the result is cached under null
        assertSame(createdDesc, result, "Factory‑created BeanDescription for null key must be returned");
        verify(mockFactory, times(1)).create(null);
        Map<Class<?>, BeanDescription> internalMap = getInternalMap(cache);
        assertEquals(1, internalMap.size(), "Cache map should contain exactly one entry after null‑key lookup");
        assertTrue(internalMap.containsKey(null), "Cache map must contain the null key");
        assertSame(createdDesc, internalMap.get(null), "Stored value for null key must match the created instance");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("factoryOnceProvider")
    void factoryInvokedOnlyOncePerClass(ArgumentsHolder holder) throws Exception {
        // GIVEN
        Class<?> clazz = holder.clazz;
        BeanDescription createdDesc = mock(BeanDescription.class);
        when(mockFactory.create(clazz)).thenReturn(createdDesc);
        // WHEN – first call (miss)
        BeanDescription first = cache.getBeanDescription(clazz);
        // WHEN – second call (hit)
        BeanDescription second = cache.getBeanDescription(clazz);
        // THEN – both references are identical and factory.create called exactly once
        assertSame(first, second, "Subsequent calls must return the same cached instance");
        verify(mockFactory, times(1)).create(clazz);
    }

    @Test
    void factoryIsNull_throwsNullPointerException() {
        // GIVEN – a cache whose factory method returns null
        TestableBeanDescriptionCache cacheWithNullFactory = new TestableBeanDescriptionCache(mockContext, null);
        Class<?> clazz = AnyClass.class;
        // WHEN / THEN – invoking getBeanDescription should propagate NPE
        assertThrows(NullPointerException.class,
                () -> cacheWithNullFactory.getBeanDescription(clazz),
                "When the factory is null a NullPointerException must be thrown");
    }

    /**
     * Retrieves the private {@code classToBeanDescription} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, BeanDescription> getInternalMap(BeanDescriptionCache cache) throws Exception {
        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        return (Map<Class<?>, BeanDescription>) mapField.get(cache);
    }
}
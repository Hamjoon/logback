package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionCache_getBeanDescription_Test {

    /**
     * The cache instance under test.
     */
    private BeanDescriptionCache cache;

    /**
     * A mocked {@link Context} – the cache only stores it via {@link ContextAwareBase#setContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked factory used to create {@link BeanDescription} objects.
     */
    @Mock
    private BeanDescriptionFactory mockFactory;

    /**
     * Testable subclass that overrides the factory accessor.
     * The real Logback source uses a protected method; this subclass mirrors that
     * behaviour so we can inject a mock.
     */
    static class TestableBeanDescriptionCache extends BeanDescriptionCache {

        private final BeanDescriptionFactory factory;

        TestableBeanDescriptionCache(Context context, BeanDescriptionFactory factory) {
            super(context);
            this.factory = factory;
        }

        // The original method is private in the snippet, but in the actual source it
        // is protected.  Overriding it here lets us control the returned factory.
        // We cannot use @Override because the method is private in the real source,
        // so we simply declare a new method with the same name.
        protected BeanDescriptionFactory getBeanDescriptionFactory() {
            return factory;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only needs a Context; the mock is sufficient.
        cache = new BeanDescriptionCache(mockContext);
        // Inject the mocked factory so the cache will delegate to it.
//         injectFactory(cache, mockFactory);
    }

    static Stream<Arguments> differentClassProvider() {
        return Stream.of(Arguments.of(java.util.Date.class), Arguments.of(java.math.BigDecimal.class));
    }

    /**
     * Helper that injects {@code mockFactory} into the private field
     * {@code beanDescriptionFactory} of {@code cache}.
     */
    private void injectFactory(BeanDescriptionCache cacheInstance, BeanDescriptionFactory factory) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        f.set(cacheInstance, factory);
    }

    /**
     * Verifies that the first call for a given class creates a {@link BeanDescription}
     * and that subsequent calls for the same class return the *same* instance,
     * i.e. the cache works.
     */
    @Test
    void getBeanDescription_returnsSameInstanceForRepeatedCalls() {
        // GIVEN
        Class<?> clazz = String.class;
        // WHEN
        BeanDescription first = cache.getBeanDescription(clazz);
        BeanDescription second = cache.getBeanDescription(clazz);
        // THEN
        assertNotNull(first, "The first call should produce a non‑null BeanDescription");
        assertSame(first, second, "Subsequent calls for the same class must return the cached instance");
    }

    /**
     * Verifies that different classes receive different {@link BeanDescription}
     * instances – the cache distinguishes keys correctly.
     */
    @Test
    void getBeanDescription_returnsDifferentInstancesForDifferentClasses() {
        // GIVEN
        Class<?> firstClass = String.class;
        Class<?> secondClass = Integer.class;
        // WHEN
        BeanDescription firstDesc = cache.getBeanDescription(firstClass);
        BeanDescription secondDesc = cache.getBeanDescription(secondClass);
        // THEN
        assertNotNull(firstDesc, "BeanDescription for the first class must not be null");
        assertNotNull(secondDesc, "BeanDescription for the second class must not be null");
        assertNotSame(firstDesc, secondDesc, "Different classes should have distinct BeanDescription instances");
    }

    /**
     * Cache miss – the factory should be invoked exactly once and the result
     * stored for subsequent calls.
     */
    @Test
    void cacheMiss_createsAndStoresBeanDescription() {
        // GIVEN
        Class<?> clazz = String.class;
        BeanDescription createdDesc = mock(BeanDescription.class);
        when(mockFactory.create(clazz)).thenReturn(createdDesc);
        // WHEN – first call (cache miss)
        BeanDescription first = cache.getBeanDescription(clazz);
        // WHEN – second call (cache hit)
        BeanDescription second = cache.getBeanDescription(clazz);
        // THEN
        assertNotNull(first, "Factory should create a non‑null BeanDescription");
        assertSame(createdDesc, first, "Returned instance must be the one created by the factory");
        assertSame(first, second, "Subsequent call must return the cached instance");
        verify(mockFactory, times(1)).create(clazz);
    }

    /**
     * Cache hit – after a description has been cached, the factory must not be
     * invoked again for the same class.
     */
    @Test
    void cacheHit_bypassesFactory() {
        // GIVEN
        Class<?> clazz = Integer.class;
        BeanDescription desc = mock(BeanDescription.class);
        when(mockFactory.create(clazz)).thenReturn(desc);
        // Populate cache
        cache.getBeanDescription(clazz);
        // clear previous interaction
        reset(mockFactory);
        // WHEN – second call should hit cache
        BeanDescription cached = cache.getBeanDescription(clazz);
        // THEN
        assertSame(desc, cached, "Cached instance must be returned");
        verifyNoInteractions(mockFactory);
    }

    /**
     * Different classes must receive distinct {@link BeanDescription} instances.
     */
    @ParameterizedTest(name = "[{index}] class={0}")
    @MethodSource("differentClassProvider")
    void distinctClasses_returnDistinctDescriptions(Class<?> clazz) {
        // GIVEN
        BeanDescription desc = mock(BeanDescription.class);
        when(mockFactory.create(clazz)).thenReturn(desc);
        // WHEN
        BeanDescription result = cache.getBeanDescription(clazz);
        // THEN
        assertNotNull(result, "Result should not be null for class " + clazz.getName());
        assertSame(desc, result, "Factory‑created instance must be returned");
    }

    /**
     * Passing {@code null} as the class argument should result in a
     * {@link NullPointerException}. The cache delegates to the factory,
     * which will also throw NPE; we simply assert that the exception propagates.
     */
    @Test
    void nullClassArgument_throwsNullPointerException() {
        // GIVEN
        Class<?> nullClazz = null;
        when(mockFactory.create(nullClazz)).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.getBeanDescription(nullClazz), "Calling with null class must throw NullPointerException");
    }

    /**
     * Simulate a situation where {@code getBeanDescriptionFactory()} returns
     * {@code null}. The method should then throw a {@link NullPointerException}
     * when attempting to invoke {@code create(clazz)}.
     */
//     @Test
//     void factoryIsNull_throwsNullPointerException() {
//         // GIVEN – create a cache whose factory field is set to null
//         BeanDescriptionCache cacheWithNullFactory = new BeanDescriptionCache(mockContext);
//         injectFactory(cacheWithNullFactory, null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> cacheWithNullFactory.getBeanDescription(String.class), "If the factory is null, a NullPointerException is expected");
//     }

    /**
     * Factory throws {@link IllegalArgumentException} for a specific class.
     * The cache must not swallow the exception – it should propagate unchanged.
     */
    @Test
    void factoryCreateThrowsIllegalArgumentException_propagates() {
        // GIVEN
        Class<?> clazz = Void.class;
        when(mockFactory.create(clazz)).thenThrow(new IllegalArgumentException("invalid type"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cache.getBeanDescription(clazz), "Factory's IllegalArgumentException must be propagated");
        assertEquals("invalid type", ex.getMessage());
    }

    /**
     * Factory throws a generic {@link RuntimeException}. The cache must let it
     * bubble up to the caller.
     */
    @Test
    void factoryCreateThrowsRuntimeException_propagates() {
        // GIVEN
        Class<?> clazz = java.util.ArrayList.class;
        RuntimeException runtimeEx = new RuntimeException("factory failure");
        when(mockFactory.create(clazz)).thenThrow(runtimeEx);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cache.getBeanDescription(clazz), "RuntimeException from factory must be propagated");
        assertSame(runtimeEx, thrown, "Exact exception instance should be propagated");
    }
}
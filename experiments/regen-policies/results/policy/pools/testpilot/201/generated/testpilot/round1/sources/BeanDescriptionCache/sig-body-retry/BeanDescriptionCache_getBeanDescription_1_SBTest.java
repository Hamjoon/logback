package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescriptionCache
// public BeanDescription getBeanDescription(Class<?> clazz)
// public BeanDescription getBeanDescription(Class<?> clazz) {
//         if (!classToBeanDescription.containsKey(clazz)) {
//             BeanDescription beanDescription = getBeanDescriptionFactory().create(clazz);
//             classToBeanDescription.put(clazz, beanDescription);
//         }
//         return classToBeanDescription.get(clazz);
//     }

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BeanDescriptionCache#getBeanDescription(Class)}.
 * The test verifies that the cache creates a {@link BeanDescription}
 * via the {@link BeanDescriptionFactory} on the first request and
 * returns the same instance on subsequent requests without invoking
 * the factory again.
 */
public class BeanDescriptionCache_getBeanDescription_1_SBTest {

    /** Simple dummy bean class used as the key for the cache. */
    private static class DummyBean {
        // no members needed
    }

    @Test
    public void testGetBeanDescription() {
        // Arrange: mock the factory and the bean description it should produce.
        BeanDescriptionFactory mockFactory = Mockito.mock(BeanDescriptionFactory.class);
        BeanDescription mockDescription = Mockito.mock(BeanDescription.class);
        Class<?> beanClass = DummyBean.class;

        Mockito.when(mockFactory.create(beanClass)).thenReturn(mockDescription);

        // Mock a Context required by BeanDescriptionCache's constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Create a cache that returns our mock factory.
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext) {
            @Override
            protected BeanDescriptionFactory getBeanDescriptionFactory() {
                return mockFactory;
            }
        };

        // Act: first retrieval – should trigger factory.create(...)
        BeanDescription first = cache.getBeanDescription(beanClass);

        // Assert: factory was called exactly once and the returned description matches the mock.
        Mockito.verify(mockFactory, Mockito.times(1)).create(beanClass);
        assertSame("First call should return the description produced by the factory",
                mockDescription, first);

        // Act: second retrieval – should fetch from cache, not call factory again.
        BeanDescription second = cache.getBeanDescription(beanClass);

        // Assert: factory still called only once and both results are the same instance.
        Mockito.verify(mockFactory, Mockito.times(1)).create(beanClass);
        assertSame("Second call should return the same cached description", first, second);
    }
}

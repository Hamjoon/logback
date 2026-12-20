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

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BeanDescriptionCache_getBeanDescription_1_SBTest {

    @Test
    public void testGetBeanDescription() {
        // Arrange: mock the factory and the bean description it should produce
        BeanDescriptionFactory mockFactory = mock(BeanDescriptionFactory.class);
        BeanDescription mockDescription = mock(BeanDescription.class);
        when(mockFactory.create(String.class)).thenReturn(mockDescription);

        // Create a cache that uses the mocked factory
        BeanDescriptionCache cache = new BeanDescriptionCache() {
            @Override
            protected BeanDescriptionFactory getBeanDescriptionFactory() {
                return mockFactory;
            }
        };

        // Act: first call – should trigger factory.create(...)
        BeanDescription first = cache.getBeanDescription(String.class);
        // Assert: the returned description is the mock and factory was invoked once
        assertSame("First call should return the description created by the factory", mockDescription, first);
        verify(mockFactory, times(1)).create(String.class);

        // Act: second call – should return the cached instance without invoking the factory again
        BeanDescription second = cache.getBeanDescription(String.class);
        // Assert: the same instance is returned and no additional factory calls occurred
        assertSame("Second call should return the cached description", mockDescription, second);
        verify(mockFactory, times(1)).create(String.class); // still only one invocation
    }
}

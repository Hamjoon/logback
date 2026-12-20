package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the caching behaviour of {@link BeanDescriptionCache#getBeanDescription(Class)}.
 * The test verifies that:
 * <ul>
 *   <li>The {@link BeanDescriptionFactory} is invoked only once for a given class.</li>
 *   <li>The same {@link BeanDescription} instance is returned on subsequent calls.</li>
 * </ul>
 */
public class BeanDescriptionCache_getBeanDescription_1_SBTest {

    @Test
    public void testGetBeanDescription() {
        // Arrange: create mocks for the factory, the bean description and the Logback context.
        BeanDescriptionFactory mockFactory = Mockito.mock(BeanDescriptionFactory.class);
        BeanDescription mockDescription = Mockito.mock(BeanDescription.class);
        Context mockContext = Mockito.mock(Context.class);
        Class<?> targetClass = String.class; // any concrete class works

        // The factory should return the mock description when asked to create one for targetClass.
        Mockito.when(mockFactory.create(targetClass)).thenReturn(mockDescription);
        // The context must return our mocked factory when asked for it.
        Mockito.when(mockContext.getObject(BeanDescriptionFactory.class)).thenReturn(mockFactory);

        // Create a BeanDescriptionCache that uses the mocked context (and thus the mocked factory).
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);

        // Act: invoke getBeanDescription twice.
        BeanDescription firstCall = cache.getBeanDescription(targetClass);
        BeanDescription secondCall = cache.getBeanDescription(targetClass);

        // Assert: the factory's create method was called exactly once.
        Mockito.verify(mockFactory, Mockito.times(1)).create(targetClass);

        // The returned descriptions should be the same instance (cached).
        assertSame("First call should return the mock description", mockDescription, firstCall);
        assertSame("Second call should return the same cached description", firstCall, secondCall);
    }
}

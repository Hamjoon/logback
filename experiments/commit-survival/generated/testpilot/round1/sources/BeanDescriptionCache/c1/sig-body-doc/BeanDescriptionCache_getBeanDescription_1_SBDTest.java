package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache.BeanDescriptionFactory;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    // a simple class to be used as a key for the cache
    private static class Dummy {}

    @Test
    public void testGetBeanDescription() {
        // ------------------------------------------------------------
        // Arrange – create mocks for the factory and the bean description
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BeanDescriptionFactory mockFactory = Mockito.mock(BeanDescriptionFactory.class);
        BeanDescription mockBeanDesc = Mockito.mock(BeanDescription.class);

        // the factory should return the mock bean description for Dummy.class
        Mockito.when(mockFactory.create(Dummy.class)).thenReturn(mockBeanDesc);

        // ------------------------------------------------------------
        // Create a BeanDescriptionCache that uses the mocked factory
        // ------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache() {
            @Override
            protected BeanDescriptionFactory getBeanDescriptionFactory() {
                return mockFactory;
            }
        };

        // ------------------------------------------------------------
        // Act – invoke getBeanDescription twice
        // ------------------------------------------------------------
        BeanDescription firstCall = cache.getBeanDescription(Dummy.class);
        BeanDescription secondCall = cache.getBeanDescription(Dummy.class);

        // ------------------------------------------------------------
        // Assert – the factory is called only once and the same instance is returned
        // ------------------------------------------------------------
        // verify that the factory's create method was invoked exactly once
        Mockito.verify(mockFactory, Mockito.times(1)).create(Dummy.class);

        // both calls should return the same (mock) bean description
        assertSame("Cache should return the same BeanDescription instance", mockBeanDesc, firstCall);
        assertSame("Subsequent call should return the cached instance", mockBeanDesc, secondCall);

        // additionally, use Hamcrest to demonstrate the returned object matches expectations
        assertThat(firstCall, is(sameInstance(mockBeanDesc)));
        assertThat(secondCall, is(sameInstance(mockBeanDesc)));
    }
}

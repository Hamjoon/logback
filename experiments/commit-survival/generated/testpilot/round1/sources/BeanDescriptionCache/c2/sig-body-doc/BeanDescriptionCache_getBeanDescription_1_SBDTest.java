package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the caching behaviour of {@link BeanDescriptionCache#getBeanDescription(Class)}.
 */
public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    /**
     * Simple class used as a key for the cache.
     */
    private static class Dummy {}

    /**
     * A testable subclass that allows us to inject a mock {@link BeanDescriptionCache.BeanDescriptionFactory}.
     */
    private static class TestableBeanDescriptionCache extends BeanDescriptionCache {
        private final BeanDescriptionCache.BeanDescriptionFactory factory;

        TestableBeanDescriptionCache(BeanDescriptionCache.BeanDescriptionFactory factory) {
            this.factory = factory;
        }

        @Override
        protected BeanDescriptionCache.BeanDescriptionFactory getBeanDescriptionFactory() {
            return factory;
        }
    }

    @Test
    public void testGetBeanDescription() {
        // Arrange – create a mock factory and a mock bean description
        @SuppressWarnings("unchecked")
        BeanDescriptionCache.BeanDescriptionFactory mockFactory =
                (BeanDescriptionCache.BeanDescriptionFactory) Mockito.mock(BeanDescriptionCache.BeanDescriptionFactory.class);
        BeanDescriptionCache.BeanDescription mockDesc = Mockito.mock(BeanDescriptionCache.BeanDescription.class);

        // The factory should return the mock description for Dummy.class
        when(mockFactory.create(Dummy.class)).thenReturn(mockDesc);

        // Use the testable cache that delegates to the mock factory
        BeanDescriptionCache cache = new TestableBeanDescriptionCache(mockFactory);

        // Act – request the description twice
        BeanDescriptionCache.BeanDescription firstCall = cache.getBeanDescription(Dummy.class);
        BeanDescriptionCache.BeanDescription secondCall = cache.getBeanDescription(Dummy.class);

        // Assert – both calls return the same instance (cached)
        assertSame("The second call should return the cached instance", firstCall, secondCall);

        // Verify that the factory was invoked exactly once
        verify(mockFactory, times(1)).create(Dummy.class);
    }
}

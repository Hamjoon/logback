package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    // a simple class used as the key for the cache
    private static class DummyBean {}

    @Test
    public void testGetBeanDescription() {
        // ----- arrange -------------------------------------------------------
        // mock the factory that creates BeanDescription instances
        BeanDescriptionCache.BeanDescriptionFactory mockFactory =
                mock(BeanDescriptionCache.BeanDescriptionFactory.class);

        // mock a BeanDescription that the factory will return
        BeanDescription mockDescription = mock(BeanDescription.class);

        // configure the factory mock
        when(mockFactory.create(DummyBean.class)).thenReturn(mockDescription);

        // create a cache that returns our mock factory instead of the real one
        BeanDescriptionCache cache = new BeanDescriptionCache() {
            @Override
            protected BeanDescriptionFactory getBeanDescriptionFactory() {
                return mockFactory;
            }
        };

        // ----- act -----------------------------------------------------------
        BeanDescription firstCall = cache.getBeanDescription(DummyBean.class);
        BeanDescription secondCall = cache.getBeanDescription(DummyBean.class);

        // ----- assert ---------------------------------------------------------
        // the factory should have been invoked exactly once
        verify(mockFactory, times(1)).create(DummyBean.class);

        // both calls must return the same (cached) instance
        assertSame("Second call should return the cached BeanDescription",
                firstCall, secondCall);

        // the returned instance must be the one produced by the factory
        assertSame("Returned BeanDescription must be the mock created by the factory",
                mockDescription, firstCall);
    }
}

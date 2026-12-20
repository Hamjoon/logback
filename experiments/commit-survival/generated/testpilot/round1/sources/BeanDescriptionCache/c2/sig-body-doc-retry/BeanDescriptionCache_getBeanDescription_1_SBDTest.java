package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

/**
 * Tests the caching behaviour of {@link BeanDescriptionCache#getBeanDescription(Class)}.
 */
public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    /**
     * Simple class used as a key for the cache.
     */
    private static class Dummy {}

    @Test
    public void testGetBeanDescription_isCached() {
        // Arrange – create a cache with a (mocked) Context
        Context mockContext = mock(Context.class);
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);

        // Act – request the description twice
        BeanDescription firstCall = cache.getBeanDescription(Dummy.class);
        BeanDescription secondCall = cache.getBeanDescription(Dummy.class);

        // Assert – both calls return the same instance (cached)
        assertSame("The second call should return the cached instance", firstCall, secondCall);
    }
}

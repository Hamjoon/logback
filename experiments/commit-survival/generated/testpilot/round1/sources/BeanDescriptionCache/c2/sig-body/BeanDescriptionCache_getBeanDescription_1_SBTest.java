package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the caching behaviour of {@link BeanDescriptionCache#getBeanDescription(Class)}.
 */
public class BeanDescriptionCache_getBeanDescription_1_SBTest {

    // Simple classes used as keys for the cache
    private static class TestBean {}
    private static class AnotherBean {}

    /**
     * A {@link BeanDescriptionCache} that returns a supplied {@link BeanDescriptionFactory}
     * instead of creating its own. This allows us to verify how many times the factory
     * is invoked.
     */
    private static class TestableCache extends BeanDescriptionCache {
        private final BeanDescriptionFactory factory;

        TestableCache(BeanDescriptionFactory factory) {
            this.factory = factory;
        }

        @Override
        protected BeanDescriptionFactory getBeanDescriptionFactory() {
            return factory;
        }
    }

    @Test
    public void testGetBeanDescription() {
        // Arrange – create mocks for the factory and the bean descriptions
        BeanDescriptionFactory factory = Mockito.mock(BeanDescriptionFactory.class);
        BeanDescription descForTestBean = Mockito.mock(BeanDescription.class);
        BeanDescription descForAnotherBean = Mockito.mock(BeanDescription.class);

        Mockito.when(factory.create(TestBean.class)).thenReturn(descForTestBean);
        Mockito.when(factory.create(AnotherBean.class)).thenReturn(descForAnotherBean);

        TestableCache cache = new TestableCache(factory);

        // Act – request the description for the same class twice
        BeanDescription firstCall = cache.getBeanDescription(TestBean.class);
        BeanDescription secondCall = cache.getBeanDescription(TestBean.class);

        // Assert – the same instance is returned and the factory was called only once
        assertSame("Cache should return the same BeanDescription instance for repeated calls",
                firstCall, secondCall);
        Mockito.verify(factory, Mockito.times(1)).create(TestBean.class);

        // Act – request a description for a different class
        BeanDescription thirdCall = cache.getBeanDescription(AnotherBean.class);

        // Assert – a different BeanDescription is returned and the factory is invoked for the new class
        assertNotSame("Different classes must yield different BeanDescription instances",
                firstCall, thirdCall);
        Mockito.verify(factory, Mockito.times(1)).create(AnotherBean.class);
    }
}

package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionCache_getBeanDescription_1_SBDTest {

    /** Simple class used as a cache key. */
    private static class Dummy {}

    /**
     * A test‑specific {@link BeanDescriptionCache.BeanDescriptionFactory} that returns a
     * pre‑created {@link BeanDescription} and counts how many times {@code create(..)} is
     * invoked.  The class is package‑private, therefore it can be subclassed from the test
     * (which lives in the same package).
     */
    private static class CountingFactory extends BeanDescriptionCache.BeanDescriptionFactory {
        private final BeanDescription beanDescription;
        private int createCalls = 0;

        CountingFactory(BeanDescription beanDescription) {
            this.beanDescription = beanDescription;
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            createCalls++;
            return beanDescription;
        }

        int getCreateCalls() {
            return createCalls;
        }
    }

    @Test
    public void testGetBeanDescription() {
        // ------------------------------------------------------------
        // Arrange – create a mock Context and a mock BeanDescription
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BeanDescription mockBeanDesc = Mockito.mock(BeanDescription.class);

        // our factory will always return the mock bean description
        CountingFactory countingFactory = new CountingFactory(mockBeanDesc);

        // ------------------------------------------------------------
        // Create a BeanDescriptionCache that uses the test factory
        // ------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext) {
            @Override
            protected BeanDescriptionFactory getBeanDescriptionFactory() {
                return countingFactory;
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
        assertEquals("Factory should be invoked exactly once", 1, countingFactory.getCreateCalls());

        // both calls should return the same (mock) bean description
        assertSame("Cache should return the same BeanDescription instance", mockBeanDesc, firstCall);
        assertSame("Subsequent call should return the cached instance", mockBeanDesc, secondCall);

        // additionally, use Hamcrest to demonstrate the returned object matches expectations
        assertThat(firstCall, is(sameInstance(mockBeanDesc)));
        assertThat(secondCall, is(sameInstance(mockBeanDesc)));
    }
}

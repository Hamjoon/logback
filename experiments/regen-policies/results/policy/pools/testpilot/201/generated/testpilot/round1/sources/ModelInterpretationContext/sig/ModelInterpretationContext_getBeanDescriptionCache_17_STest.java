package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ModelInterpretationContext_getBeanDescriptionCache_17_STest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the class under test and retrieve the cache twice
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        BeanDescriptionCache cacheFirst = mic.getBeanDescriptionCache();
        BeanDescriptionCache cacheSecond = mic.getBeanDescriptionCache();

        // Assert: the cache is non‑null, of the correct type, and the same instance is returned each call
        assertNotNull("BeanDescriptionCache should not be null", cacheFirst);
        assertThat("Returned object should be a BeanDescriptionCache",
                cacheFirst, Matchers.instanceOf(BeanDescriptionCache.class));
        assertSame("Subsequent calls should return the same cache instance", cacheFirst, cacheSecond);
    }
}

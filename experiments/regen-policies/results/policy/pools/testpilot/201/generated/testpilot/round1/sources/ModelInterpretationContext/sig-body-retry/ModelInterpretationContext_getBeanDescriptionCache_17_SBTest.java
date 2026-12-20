package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create a mock Context (the real Context is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate ModelInterpretationContext and retrieve the cache
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        BeanDescriptionCache firstCache = mic.getBeanDescriptionCache();

        // Assert: the cache should be non‑null and of the expected type
        assertNotNull("BeanDescriptionCache should not be null", firstCache);
        assertTrue("Returned object should be a BeanDescriptionCache",
                firstCache instanceof BeanDescriptionCache);

        // Act again: retrieve the cache a second time
        BeanDescriptionCache secondCache = mic.getBeanDescriptionCache();

        // Assert: both calls must return the same instance (cached)
        assertSame("Subsequent calls must return the same BeanDescriptionCache instance",
                firstCache, secondCache);
    }
}

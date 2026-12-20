package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getBeanDescriptionCache_17_SBTest {

    @Test
    public void testGetBeanDescriptionCache() {
        // Arrange: create the minimal collaborators required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act: instantiate the class under test using the available constructor
        // and initialise the remaining fields via the public setters.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        mic.setModel(mockModel);
        mic.setDefaultNestedComponentRegistry(registry);

        BeanDescriptionCache firstCache = mic.getBeanDescriptionCache();

        // Assert: the cache should be non‑null and the same instance on subsequent calls.
        assertNotNull("BeanDescriptionCache should not be null", firstCache);
        BeanDescriptionCache secondCache = mic.getBeanDescriptionCache();
        assertSame("Subsequent calls should return the same BeanDescriptionCache instance",
                firstCache, secondCache);
        assertTrue("Returned object must be an instance of BeanDescriptionCache",
                firstCache instanceof BeanDescriptionCache);
    }
}

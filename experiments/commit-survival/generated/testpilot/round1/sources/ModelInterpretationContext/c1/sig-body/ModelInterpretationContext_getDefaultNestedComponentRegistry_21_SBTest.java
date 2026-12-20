package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ModelInterpretationContext_getDefaultNestedComponentRegistry_21_SBTest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create mocks for the constructor dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Act: instantiate the class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel, mockCache);

        // Retrieve the registry twice
        DefaultNestedComponentRegistry registryFirst = mic.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registrySecond = mic.getDefaultNestedComponentRegistry();

        // Assert: the registry is not null
        assertNotNull("DefaultNestedComponentRegistry should not be null", registryFirst);
        // Assert: the returned object is of the expected type
        assertThat(registryFirst, instanceOf(DefaultNestedComponentRegistry.class));
        // Assert: subsequent calls return the same instance (cached)
        assertSame("Subsequent calls should return the same DefaultNestedComponentRegistry instance",
                registryFirst, registrySecond);
    }
}

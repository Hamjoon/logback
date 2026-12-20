package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ModelInterpretationContext_getDefaultNestedComponentRegistry_21_STest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create mocks for all constructor dependencies
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockBeanCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Act: instantiate the class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockModel,
                mockContext,
                mockBeanCache,
                mockRegistry
        );

        // Retrieve the registry via the method under test
        DefaultNestedComponentRegistry result = mic.getDefaultNestedComponentRegistry();

        // Assert: the returned instance is the same one supplied to the constructor
        assertSame("The returned registry should be the same instance that was injected",
                mockRegistry, result);
        // Additionally, verify it is not null (defensive check)
        assertThat(result, Matchers.notNullValue());
    }
}

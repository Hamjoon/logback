package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getDefaultNestedComponentRegistry()}.
 */
public class ModelInterpretationContext_getDefaultNestedComponentRegistry_21_STest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create mocks for the required constructor arguments.
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the class under test and retrieve the registry.
        // Note: the constructor expects (Context, Model) order.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        DefaultNestedComponentRegistry registryFirstCall = mic.getDefaultNestedComponentRegistry();

        // Assert: the returned object should be non‑null and of the expected type.
        assertNotNull("The registry should not be null", registryFirstCall);
        assertThat(registryFirstCall, instanceOf(DefaultNestedComponentRegistry.class));

        // Act again: call the method a second time to verify caching / identity semantics.
        DefaultNestedComponentRegistry registrySecondCall = mic.getDefaultNestedComponentRegistry();

        // Assert: both calls should return the same instance (the context caches it).
        assertSame("Subsequent calls should return the same registry instance",
                registryFirstCall, registrySecondCall);
    }
}

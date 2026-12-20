package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getDefaultNestedComponentRegistry()}.
 */
public class ModelInterpretationContext_getDefaultNestedComponentRegistry_19_SBTest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create the minimal collaborators required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        JoranConfiguratorBase mockConfigurator = Mockito.mock(JoranConfiguratorBase.class);

        // Act: instantiate the class under test and retrieve the registry.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel, mockConfigurator);
        DefaultNestedComponentRegistry registryFirstCall = mic.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registrySecondCall = mic.getDefaultNestedComponentRegistry();

        // Assert: the returned object is non‑null, of the correct type, and the same instance on repeated calls.
        assertNotNull("The registry should not be null", registryFirstCall);
        assertThat("The registry should be an instance of DefaultNestedComponentRegistry",
                registryFirstCall, instanceOf(DefaultNestedComponentRegistry.class));
        assertSame("Subsequent calls should return the same registry instance",
                registryFirstCall, registrySecondCall);
    }
}

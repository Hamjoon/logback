package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ModelInterpretationContext#getDefaultNestedComponentRegistry()}.
 */
public class ModelInterpretationContext_getDefaultNestedComponentRegistry_19_STest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: obtain the registry twice
        DefaultNestedComponentRegistry registryFirst = mic.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registrySecond = mic.getDefaultNestedComponentRegistry();

        // Assert: the registry is not null, is of the expected type, and the same instance is returned each call
        assertNotNull("The DefaultNestedComponentRegistry should not be null", registryFirst);
        assertThat("The returned object should be a DefaultNestedComponentRegistry",
                registryFirst, instanceOf(DefaultNestedComponentRegistry.class));
        assertSame("Subsequent calls should return the same registry instance",
                registryFirst, registrySecond);
    }
}

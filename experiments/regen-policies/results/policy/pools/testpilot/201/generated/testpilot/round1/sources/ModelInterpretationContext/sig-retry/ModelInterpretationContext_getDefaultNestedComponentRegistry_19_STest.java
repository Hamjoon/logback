package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.Context;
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
        // Arrange – create a ModelInterpretationContext with a mocked Context.
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act – retrieve the registry.
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();

        // Assert – the registry must be non‑null and of the expected type.
        assertNotNull("The DefaultNestedComponentRegistry should not be null", registry);
        assertThat("The returned object should be a DefaultNestedComponentRegistry",
                registry, instanceOf(DefaultNestedComponentRegistry.class));

        // The same instance should be returned on subsequent calls (cached value).
        DefaultNestedComponentRegistry secondCall = mic.getDefaultNestedComponentRegistry();
        assertSame("Subsequent calls should return the same instance", registry, secondCall);
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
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

        // Act: instantiate the class under test using the (Context, Object) constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Assert: the getter returns a non‑null DefaultNestedComponentRegistry instance.
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("The registry should not be null", registry);
        assertTrue("The registry should be an instance of DefaultNestedComponentRegistry",
                registry instanceof DefaultNestedComponentRegistry);

        // Assert: repeated calls return the same instance (i.e., the field is not recreated).
        DefaultNestedComponentRegistry secondCall = mic.getDefaultNestedComponentRegistry();
        assertSame("Subsequent calls should return the same registry instance", registry, secondCall);
    }
}

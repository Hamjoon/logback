package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekModel()}.
 */
public class ModelInterpretationContext_peekModel_6_STest {

    @Test
    public void testPeekModel() {
        // Arrange: create a ModelInterpretationContext with mocked collaborators
        Context context = Mockito.mock(Context.class);
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context, registry, cache);

        // Act & Assert: when the internal stack is empty, peekModel should return null
        assertNull("peekModel() should return null when no model has been pushed", mic.peekModel());

        // Arrange: push a mock Model onto the context's stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);   // package‑private method, accessible because the test is in the same package

        // Act & Assert: peekModel should now return the model that was just pushed
        assertSame("peekModel() should return the most recently pushed model", mockModel, mic.peekModel());
    }
}

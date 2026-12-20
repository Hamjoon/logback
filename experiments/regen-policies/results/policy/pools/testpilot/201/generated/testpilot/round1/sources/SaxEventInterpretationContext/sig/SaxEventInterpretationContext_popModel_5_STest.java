package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#popModel()}.
 */
public class SaxEventInterpretationContext_popModel_5_STest {

    @Test
    public void testPopModel() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // 1. Popping from an empty stack should return null
        assertNull("popModel() on empty stack should return null", ic.popModel());

        // 2. Push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Verify that the depth is now 1
        assertEquals("Model depth should be 1 after push", 1, ic.getModelDepth());

        // 3. popModel() should return the same instance that was pushed
        Model popped = ic.popModel();
        assertSame("popModel() should return the model that was pushed", mockModel, popped);

        // 4. After popping, the stack should be empty again
        assertEquals("Model depth should be 0 after pop", 0, ic.getModelDepth());
        assertNull("popModel() after removing the only element should return null", ic.popModel());
    }
}

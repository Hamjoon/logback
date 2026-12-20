package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a context and a property container (both can be mocks)
        Context mockContext = Mockito.mock(Context.class);
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);

        // SaxEventInterpretationContext requires a Context and a PropertyContainer
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext, mockContainer);

        // Create a mock Model and push it onto the internal stack
        Model mockModel = Mockito.mock(Model.class);
        interpretationContext.pushModel(mockModel);

        // Act: pop the model
        Model poppedModel = interpretationContext.popModel();

        // Assert: the popped model is the same instance that was pushed
        assertSame("popModel should return the model that was pushed", mockModel, poppedModel);

        // Additional sanity check: the stack should now be empty, so another pop should fail
        try {
            interpretationContext.popModel();
            fail("Expected EmptyStackException when popping from an empty model stack");
        } catch (EmptyStackException expected) {
            // Expected exception – test passes
        }
    }
}

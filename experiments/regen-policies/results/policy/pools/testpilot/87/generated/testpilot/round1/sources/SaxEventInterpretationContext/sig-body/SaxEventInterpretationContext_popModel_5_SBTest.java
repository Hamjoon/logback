package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#popModel()}.
 */
public class SaxEventInterpretationContext_popModel_5_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, null);

        // Create a mock Model to push onto the internal stack
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the model and then pop it
        ic.pushModel(mockModel);
        Model poppedModel = ic.popModel();

        // Assert: the popped model should be the same instance that was pushed
        assertSame("popModel should return the model that was pushed", mockModel, poppedModel);

        // Additionally, the internal stack should now be empty; a second pop should throw
        try {
            ic.popModel();
            fail("Expected an EmptyStackException when popping from an empty model stack");
        } catch (java.util.EmptyStackException expected) {
            // success
        }
    }
}

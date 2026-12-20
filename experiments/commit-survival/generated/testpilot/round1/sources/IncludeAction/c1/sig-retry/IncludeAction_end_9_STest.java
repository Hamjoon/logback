package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNull;

/**
 * Unit test for {@link IncludeAction#end(SaxEventInterpretationContext, String)}.
 *
 * The test verifies that the {@code end} method correctly removes the
 * {@link IncludeModel} object from the {@link SaxEventInterpretationContext}
 * stack (i.e. it calls {@code popObject()} exactly once). The test supplies a
 * minimal {@link IncludeModel} instance with no {@code file} or {@code url}
 * attributes, which forces the implementation to take the early‑exit path
 * after popping the object.
 */
public class IncludeAction_end_9_STest {

    @Test
    public void testEndPopsIncludeModelFromContext() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real interpretation context and a minimal model
        // -----------------------------------------------------------------
        IncludeModel includeModel = new IncludeModel();
        // setOptional expects a String value (the XML attribute value)
        includeModel.setOptional("true");

        // a mock Logback Context – the action only needs it for logging
        Context mockContext = Mockito.mock(Context.class);

        // use a real SaxEventInterpretationContext so we can inspect its stack
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext();
        seic.setContext(mockContext);
        seic.pushObject(includeModel); // push the model onto the stack

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        IncludeAction action = new IncludeAction();
        action.end(seic, "include");

        // -----------------------------------------------------------------
        // Assert – the model should have been popped from the stack
        // -----------------------------------------------------------------
        assertNull("The IncludeModel should have been removed from the stack",
                seic.peekObject());
    }
}

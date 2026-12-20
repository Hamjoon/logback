package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link IncludeAction#end(SaxEventInterpretationContext, String)}.
 *
 * The test verifies that the {@code end} method correctly removes the
 * {@link IncludeModel} object from the {@link SaxEventInterpretationContext}
 * stack (i.e. it calls {@code popObject()} exactly once).  The test does not
 * depend on any external configuration files – it supplies a minimal
 * {@link IncludeModel} instance with no {@code file} or {@code url}
 * attributes, which forces the implementation to take the early‑exit path
 * after popping the object.
 */
public class IncludeAction_end_9_STest {

    @Test
    public void testEndPopsIncludeModelFromContext() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock interpretation context and a minimal model
        // -----------------------------------------------------------------
        IncludeModel includeModel = new IncludeModel(); // no file / url set
        includeModel.setOptional(true);                // optional flag does not matter here

        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);

        // The context should return the model when peekObject() is called
        Mockito.when(seic.peekObject()).thenReturn(includeModel);
        // The action may query the Logback context; provide a mock for it
        Mockito.when(seic.getContext()).thenReturn(mockContext);
        // popObject() is a void method – we just let it do nothing
        Mockito.doNothing().when(seic).popObject();

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        IncludeAction action = new IncludeAction();
        action.end(seic, "include");

        // -----------------------------------------------------------------
        // Assert – verify that popObject() was invoked exactly once
        // -----------------------------------------------------------------
        Mockito.verify(seic, Mockito.times(1)).popObject();
    }
}

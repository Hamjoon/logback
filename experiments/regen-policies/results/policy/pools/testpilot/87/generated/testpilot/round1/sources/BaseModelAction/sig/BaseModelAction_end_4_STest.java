package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link BaseModelAction#end(SaxEventInterpretationContext, String)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The top object (the model created by the corresponding {@code begin}) is popped from the
 *       {@link SaxEventInterpretationContext}.</li>
 *   <li>The popped model is added as a child to the next model on the stack (the parent model).</li>
 * </ul>
 */
public class BaseModelAction_end_4_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange – create mocks for the interpretation context and the two model objects.
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        Model childModel = Mockito.mock(Model.class);
        Model parentModel = Mockito.mock(Model.class);

        // The first call to peekObject() should return the child (top of the stack),
        // the second call (after pop) should return the parent.
        Mockito.when(context.peekObject()).thenReturn(childModel, parentModel);
        // popObject() is a void method – we just verify that it is invoked.
        Mockito.doNothing().when(context).popObject();

        // Create a concrete instance of the abstract BaseModelAction.
        BaseModelAction action = new BaseModelAction() {};

        // Act – invoke the method under test.
        action.end(context, "someElement");

        // Assert – verify the expected interactions.
        // 1. The top model is popped.
        Mockito.verify(context).popObject();

        // 2. The parent model receives the child via addChild().
        Mockito.verify(parentModel).addChild(childModel);

        // 3. peekObject() is called exactly twice (once for child, once for parent).
        Mockito.verify(context, Mockito.times(2)).peekObject();
    }
}

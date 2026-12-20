package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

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
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real interpretation context and two mock models.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext context = new SaxEventInterpretationContext();

        // parentModel will be the model that remains on the stack after the child is popped.
        Model parentModel = Mockito.mock(Model.class);
        // childModel is the model that should be popped and added to the parent.
        Model childModel = Mockito.mock(Model.class);

        // Stack order: parent at the bottom, child on the top.
        context.pushObject(parentModel);
        context.pushObject(childModel);

        // Create a concrete (anonymous) instance of the abstract BaseModelAction.
        // The abstract method {@code buildCurrentModel} is never called by {@code end},
        // so we can provide a dummy implementation.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ic,
                                                String elementName,
                                                Attributes attributes) {
                // Not needed for this test.
                return null;
            }
        };

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        action.end(context, "someElement");

        // -----------------------------------------------------------------
        // Assert – verify the expected interactions and state.
        // -----------------------------------------------------------------
        // 1. The parent model should have received the child via addChild().
        Mockito.verify(parentModel).addChild(childModel);

        // 2. After the pop, the object now on top of the stack must be the parent.
        //    (peekObject returns the current top without removing it.)
        org.junit.Assert.assertSame("Parent model should be on top of the stack after end()",
                parentModel, context.peekObject());
    }
}

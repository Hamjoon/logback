package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class IncludeAction_end_9_SBTest {

    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the IncludeAction instance and inject the needed fields
        // -----------------------------------------------------------------
        IncludeAction action = new IncludeAction();

        // includeModel – the model that should be on the stack
        IncludeModel includeModel = mock(IncludeModel.class);
        // parentModel – a model that will receive the includeModel as a sub‑model
        Model parentModel = mock(Model.class);

        // Use reflection to set the private fields of IncludeAction
        Field includeModelField = IncludeAction.class.getDeclaredField("includeModel");
        includeModelField.setAccessible(true);
        includeModelField.set(action, includeModel);

        Field parentModelField = IncludeAction.class.getDeclaredField("parentModel");
        parentModelField.setAccessible(true);
        parentModelField.set(action, parentModel);

        Field inErrorField = IncludeAction.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(action, false);

        // -----------------------------------------------------------------
        // Mock the interpretation context – it must return the includeModel
        // when peekModel() is called.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext seic = mock(SaxEventInterpretationContext.class);
        when(seic.peekModel()).thenReturn(includeModel);

        // -----------------------------------------------------------------
        // 1) Normal case – parentModel is present.
        // -----------------------------------------------------------------
        try {
            action.end(seic, "dummy");
        } catch (ActionException e) {
            fail("ActionException should not be thrown in the normal case");
        }

        // Verify that the parent model received the include model and that the
        // context popped the model.
        InOrder inOrder = inOrder(parentModel, seic);
        inOrder.verify(parentModel).addSubModel(includeModel);
        inOrder.verify(seic).popModel();

        // -----------------------------------------------------------------
        // 2) Edge case – no parent model (parentModel == null).
        //    The method should simply return without interacting with the
        //    context or the parent.
        // -----------------------------------------------------------------
        // Reset interactions
        reset(parentModel, seic);
        // Set parentModel field to null
        parentModelField.set(action, null);

        try {
            action.end(seic, "dummy");
        } catch (ActionException e) {
            fail("ActionException should not be thrown when parentModel is null");
        }

        // Verify that no interaction with parentModel or popModel occurred
        verifyNoInteractions(parentModel);
        verify(seic, never()).popModel();
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful case – the object on the stack is an ImplicitModel.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ecSuccess = new SaxEventInterpretationContext(new ContextBase());
        ImplicitModel implicitModel = new ImplicitModel();
        ecSuccess.pushObject(implicitModel);

        ImplicitModelAction action = new ImplicitModelAction();
        String bodyText = "sample body text";

        // invoke the method under test
        action.body(ecSuccess, bodyText);

        // verify that the body text was stored in the model
        assertEquals("The body text should be set on the ImplicitModel", bodyText, implicitModel.getValue());

        // -----------------------------------------------------------------
        // 2. Failure case – the object on the stack is NOT an ImplicitModel.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ecFailure = new SaxEventInterpretationContext(new ContextBase());
        Model genericModel = new Model();          // a plain Model, not an ImplicitModel
        ecFailure.pushObject(genericModel);

        try {
            action.body(ecFailure, "any text");
            fail("Expected ActionException because the top object is not an ImplicitModel");
        } catch (ActionException e) {
            // the action should report the specific error code for an unexpected object type
            assertEquals("Error code should indicate unexpected object type",
                    ErrorCodes.UNEXPECTED_OBJECT_TYPE, e.getCode());
        }
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ImplicitModelAction_body_2_STest {

    /**
     * Minimal {@link SaxEventInterpreter} implementation – all methods are no‑ops.
     */
    private static class DummyInterpreter implements SaxEventInterpreter {
        @Override
        public void startElement(String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void endElement(String name) throws ActionException {
            // no‑op
        }

        @Override
        public void characters(String text) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testBody() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful case – the object on the stack is an ImplicitModel.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ecSuccess =
                new SaxEventInterpretationContext(new ContextBase(), new DummyInterpreter());

        ImplicitModel implicitModel = new ImplicitModel();

        // push the model onto the interpretation context's object stack
        Stack<Object> stackSuccess = ecSuccess.getObjectStack();
        stackSuccess.push(implicitModel);

        ImplicitModelAction action = new ImplicitModelAction();
        String bodyText = "sample body text";

        // invoke the method under test
        action.body(ecSuccess, bodyText);

        // verify that the body text was stored in the model
        // (use reflection in case the getter is not public in the used Logback version)
        Field valueField = ImplicitModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String actualValue = (String) valueField.get(implicitModel);
        assertEquals("The body text should be set on the ImplicitModel", bodyText, actualValue);

        // -----------------------------------------------------------------
        // 2. Failure case – the object on the stack is NOT an ImplicitModel.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ecFailure =
                new SaxEventInterpretationContext(new ContextBase(), new DummyInterpreter());

        Model genericModel = new Model();          // a plain Model, not an ImplicitModel
        Stack<Object> stackFailure = ecFailure.getObjectStack();
        stackFailure.push(genericModel);

        try {
            action.body(ecFailure, "any text");
            fail("Expected ActionException because the top object is not an ImplicitModel");
        } catch (ActionException e) {
            // The ActionException should carry a non‑zero error code indicating an unexpected object type.
            // We cannot rely on a specific constant name across Logback versions, so we just check that
            // an error code is present.
            assertTrue("Error code should be non‑zero for unexpected object type", e.getErrorCode() != 0);
        }
    }
}

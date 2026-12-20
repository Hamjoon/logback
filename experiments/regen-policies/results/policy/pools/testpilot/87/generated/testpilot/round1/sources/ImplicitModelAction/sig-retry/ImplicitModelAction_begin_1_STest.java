package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // a real parent Model that will receive the new ImplicitModel
        Model parentModel = new Model();               // Model has a public no‑arg ctor

        // the interpretation context works with a real stack; we pre‑populate it
        // with the parent model so that the action can retrieve it via peek().
        Stack<Object> objectStack = new Stack<>();
        objectStack.push(parentModel);

        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        when(ic.getObjectStack()).thenReturn(objectStack);

        // create the attribute list required by the action (only the "type" attribute)
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "type", "type", "CDATA", "my.custom.Type");

        // the action under test
        ImplicitModelAction action = new ImplicitModelAction();

        // ----- act -----------------------------------------------------------
        action.begin(ic, "implicitModel", attrs);

        // ----- assert --------------------------------------------------------
        // the stack must now contain the newly created ImplicitModel on top
        assertEquals("Stack size should have increased by one", 2, objectStack.size());

        Object top = objectStack.peek();
        assertTrue("Top of the stack must be an ImplicitModel", top instanceof ImplicitModel);
        ImplicitModel implicitModel = (ImplicitModel) top;

        // the type attribute must have been transferred to the model
        assertThat(implicitModel.getType(), is("my.custom.Type"));
    }
}

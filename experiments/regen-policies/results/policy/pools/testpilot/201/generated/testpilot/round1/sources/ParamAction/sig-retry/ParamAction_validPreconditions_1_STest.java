package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Stack;

import static org.junit.Assert.*;

public class ParamAction_validPreconditions_1_STest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method public
     * so that it can be invoked from the test.
     */
    private static class TestableParamAction extends ParamAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // 1. Happy path – parent model present and a non‑empty name attribute.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxHappy = Mockito.mock(SaxEventInterpretationContext.class);
        Model parentModel = Mockito.mock(Model.class);

        // The ParamAction implementation checks the object stack via getObjectStack()
        Stack<Object> stackHappy = new Stack<>();
        stackHappy.push(parentModel);
        Mockito.when(ctxHappy.getObjectStack()).thenReturn(stackHappy);

        Attributes attrsHappy = Mockito.mock(Attributes.class);
        Mockito.when(attrsHappy.getValue("name")).thenReturn("myParam");

        TestableParamAction action = new TestableParamAction();
        assertTrue("Expected validPreconditions to succeed when parent model and name are present",
                action.callValidPreconditions(ctxHappy, "param", attrsHappy));

        // --------------------------------------------------------------------
        // 2. No parent model – should fail.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxNoParent = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> stackNoParent = new Stack<>(); // empty stack → no parent
        Mockito.when(ctxNoParent.getObjectStack()).thenReturn(stackNoParent);

        // reuse the same attributes (they are irrelevant for this case)
        assertFalse("Expected validPreconditions to fail when there is no parent model",
                action.callValidPreconditions(ctxNoParent, "param", attrsHappy));

        // --------------------------------------------------------------------
        // 3. Missing name attribute – should fail.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxMissingName = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> stackMissingName = new Stack<>();
        stackMissingName.push(parentModel);
        Mockito.when(ctxMissingName.getObjectStack()).thenReturn(stackMissingName);

        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null); // name absent

        assertFalse("Expected validPreconditions to fail when the name attribute is missing",
                action.callValidPreconditions(ctxMissingName, "param", attrsMissingName));

        // --------------------------------------------------------------------
        // 4. Empty name attribute – should fail.
        // --------------------------------------------------------------------
        Attributes attrsEmptyName = Mockito.mock(Attributes.class);
        Mockito.when(attrsEmptyName.getValue("name")).thenReturn(""); // empty string

        assertFalse("Expected validPreconditions to fail when the name attribute is empty",
                action.callValidPreconditions(ctxMissingName, "param", attrsEmptyName));
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Stack;

import static org.junit.Assert.*;

public class SiftAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SiftAction action = new SiftAction();

        // Mock a SaxEventInterpretationContext that pretends to have a non‑empty object stack
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> fakeStack = new Stack<>();
        fakeStack.push(new Model());               // any non‑null object is enough
        Mockito.when(context.getObjectStack()).thenReturn(fakeStack);

        // --------- case 1: valid name and key attribute present ----------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("key")).thenReturn("myKey");
        boolean ok = action.validPreconditions(context, "sift", attrsValid);
        assertTrue("validPreconditions should return true when element name is 'sift' and a non‑null key attribute is supplied", ok);

        // --------- case 2: valid name but missing key attribute ----------
        Attributes attrsMissingKey = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingKey.getValue("key")).thenReturn(null);
        boolean missingKey = action.validPreconditions(context, "sift", attrsMissingKey);
        assertFalse("validPreconditions should return false when the required 'key' attribute is missing", missingKey);

        // --------- case 3: wrong element name ----------
        Attributes attrsAnother = Mockito.mock(Attributes.class);
        Mockito.when(attrsAnother.getValue("key")).thenReturn("myKey");
        boolean wrongName = action.validPreconditions(context, "notSift", attrsAnother);
        assertFalse("validPreconditions should return false when the element name is not 'sift'", wrongName);
    }
}

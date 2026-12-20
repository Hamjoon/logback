package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class SiftAction_validPreconditions_1_STest {

    /**
     * Helper subclass that exposes the protected {@code validPreconditions} method as public.
     */
    private static class TestableSiftAction extends SiftAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes atts) {
            return super.validPreconditions(ic, name, atts);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Scenario 1: the object on the context stack is a SiftModel → should be true
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxWithSift = Mockito.mock(SaxEventInterpretationContext.class);
        SiftModel siftModel = new SiftModel();                     // a proper SiftModel instance
        Mockito.when(ctxWithSift.peekObject()).thenReturn(siftModel);
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        TestableSiftAction action = new TestableSiftAction();
        boolean okWhenSift = action.callValidPreconditions(ctxWithSift, "sift", dummyAttributes);
        assertTrue("validPreconditions should return true when the current model is a SiftModel", okWhenSift);

        // --------------------------------------------------------------------
        // Scenario 2: the object on the context stack is NOT a SiftModel → should be false
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxWithOther = Mockito.mock(SaxEventInterpretationContext.class);
        Model otherModel = Mockito.mock(Model.class);               // any non‑SiftModel
        Mockito.when(ctxWithOther.peekObject()).thenReturn(otherModel);

        boolean okWhenOther = action.callValidPreconditions(ctxWithOther, "sift", dummyAttributes);
        assertFalse("validPreconditions should return false when the current model is not a SiftModel", okWhenOther);

        // --------------------------------------------------------------------
        // Scenario 3: the stack is empty (peekObject returns null) → should be false
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxEmpty = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxEmpty.peekObject()).thenReturn(null);

        boolean okWhenNull = action.callValidPreconditions(ctxEmpty, "sift", dummyAttributes);
        assertFalse("validPreconditions should return false when peekObject() returns null", okWhenNull);
    }
}

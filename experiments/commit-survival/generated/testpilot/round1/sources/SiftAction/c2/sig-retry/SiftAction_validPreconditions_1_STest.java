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

    /**
     * A thin wrapper around {@link SaxEventInterpretationContext} that gives us a
     * public way to manipulate the object stack used by {@code validPreconditions}.
     */
    private static class TestableInterpretationContext extends SaxEventInterpretationContext {
        public TestableInterpretationContext() {
            super();
        }

        /** Pushes an object onto the internal stack so that {@code peekObject()} will return it. */
        public void push(Object o) {
            this.pushObject(o);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Scenario 1: the object on the context stack is a SiftModel → should be true
        // --------------------------------------------------------------------
        TestableInterpretationContext ctxWithSift = new TestableInterpretationContext();
        SiftModel siftModel = new SiftModel();                     // a proper SiftModel instance
        ctxWithSift.push(siftModel);
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        TestableSiftAction action = new TestableSiftAction();
        boolean okWhenSift = action.callValidPreconditions(ctxWithSift, "sift", dummyAttributes);
        assertTrue("validPreconditions should return true when the current model is a SiftModel", okWhenSift);

        // --------------------------------------------------------------------
        // Scenario 2: the object on the context stack is NOT a SiftModel → should be false
        // --------------------------------------------------------------------
        TestableInterpretationContext ctxWithOther = new TestableInterpretationContext();
        Model otherModel = Mockito.mock(Model.class);               // any non‑SiftModel
        ctxWithOther.push(otherModel);

        boolean okWhenOther = action.callValidPreconditions(ctxWithOther, "sift", dummyAttributes);
        assertFalse("validPreconditions should return false when the current model is not a SiftModel", okWhenOther);

        // --------------------------------------------------------------------
        // Scenario 3: the stack is empty (peekObject returns null) → should be false
        // --------------------------------------------------------------------
        TestableInterpretationContext ctxEmpty = new TestableInterpretationContext();
        // No object is pushed, so the stack is empty.

        boolean okWhenNull = action.callValidPreconditions(ctxEmpty, "sift", dummyAttributes);
        assertFalse("validPreconditions should return false when peekObject() returns null", okWhenNull);
    }
}

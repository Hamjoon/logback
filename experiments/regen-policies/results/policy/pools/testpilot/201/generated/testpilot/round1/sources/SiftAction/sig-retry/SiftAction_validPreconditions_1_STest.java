package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SiftAction_validPreconditions_1_STest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method public
     * so that it can be invoked from the test.
     */
    private static class TestableSiftAction extends SiftAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} whose
     * {@code getModel()} method returns the supplied {@link Model}.  The method
     * is overridden as {@code public} so the test can compile without needing
     * access to the protected API of the real class.
     */
    private static SaxEventInterpretationContext contextWithModel(final Model model) {
        return new SaxEventInterpretationContext() {
            @Override
            public Model getModel() {
                return model;
            }
        };
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // 1. Happy path – model is a SiftModel and the element name is "sift".
        // --------------------------------------------------------------------
        TestableSiftAction action = new TestableSiftAction();

        SaxEventInterpretationContext ctxHappy = contextWithModel(new SiftModel());

        Attributes attrs = Mockito.mock(Attributes.class); // attributes are not inspected

        assertTrue("validPreconditions should return true for a proper SiftModel and tag name",
                action.callValidPreconditions(ctxHappy, "sift", attrs));

        // --------------------------------------------------------------------
        // 2. Wrong model – the context holds a generic Model, not a SiftModel.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxWrongModel = contextWithModel(new Model());

        assertFalse("validPreconditions should return false when the model is not a SiftModel",
                action.callValidPreconditions(ctxWrongModel, "sift", attrs));

        // --------------------------------------------------------------------
        // 3. Wrong element name – model is correct but the tag name is unexpected.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxWrongName = contextWithModel(new SiftModel());

        assertFalse("validPreconditions should return false when the element name is not \"sift\"",
                action.callValidPreconditions(ctxWrongName, "not-sift", attrs));
    }
}

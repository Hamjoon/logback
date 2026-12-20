package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the default implementation of {@link BaseModelAction#validPreconditions(
 * SaxEventInterpretationContext, String, Attributes)}.
 *
 * The method is {@code protected} and always returns {@code true} in the base class.
 * This test verifies that behaviour for both {@code null} and non‑null arguments.
 */
public class BaseModelAction_validPreconditions_2_SBDTest {

    /**
     * Simple concrete subclass that exposes the protected {@code validPreconditions}
     * method for testing.
     */
    private static class TestAction extends BaseModelAction {

        /** Exposes the protected method as public for the test. */
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        // -----------------------------------------------------------------
        // The abstract methods required by BaseModelAction are implemented as
        // no‑ops because they are irrelevant for this test.
        // -----------------------------------------------------------------
        @Override
        public void begin(SaxEventInterpretationContext context,
                          String name,
                          Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext context,
                        String name) throws ActionException {
            // no‑op
        }

        @Override
        protected Model buildModel() {
            return null; // not used in this test
        }

        @Override
        protected void buildCurrentModel(SaxEventInterpretationContext context,
                                         String name,
                                         Attributes attributes) {
            // no‑op – required to satisfy the abstract contract
        }
    }

    @Test
    public void testValidPreconditions() {
        TestAction action = new TestAction();

        // Mocked non‑null arguments
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String elementName = "someElement";

        // The default implementation must return true for any arguments
        assertTrue("validPreconditions should return true for non‑null arguments",
                action.callValidPreconditions(mockCtx, elementName, mockAttrs));

        // Also verify that null arguments do not affect the result
        assertTrue("validPreconditions should return true for null arguments",
                action.callValidPreconditions(null, null, null));
    }
}

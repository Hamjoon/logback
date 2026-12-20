package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SDTest {

    @Test
    public void testValidPreconditions() {
        // Arrange: mock the required parameters
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act & Assert: default implementation should return true
        DummyAction defaultAction = new DummyAction();
        boolean defaultResult = defaultAction.callValidPreconditions(ctx, "elementName", attrs);
        assertTrue("BaseModelAction should return true by default", defaultResult);

        // Act & Assert: overridden implementation should return false
        OverriddenAction overriddenAction = new OverriddenAction();
        boolean overriddenResult = overriddenAction.callValidPreconditions(ctx, "elementName", attrs);
        assertFalse("Overridden action should return false", overriddenResult);
    }

    // Concrete subclass that does NOT override validPreconditions – uses the BaseModelAction default.
    private static class DummyAction extends BaseModelAction<Model> {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for test
        }

        // Expose the protected method for testing
        public boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    // Concrete subclass that overrides validPreconditions to return false.
    private static class OverriddenAction extends BaseModelAction<Model> {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for test
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            return false; // custom precondition failure
        }

        // Expose the protected method for testing
        public boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }
}

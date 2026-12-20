package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * publicly accessible for testing.
     */
    private static class TestableElseAction extends ElseAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the tests do not exercise any functionality that requires them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should be true for zero attributes", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesPresent() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions should be false when attributes are supplied", result);
    }

    @Test
    public void buildCurrentModel_returnsElseModelInstance() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "else", emptyAttrs);
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of ElseModel", model, instanceOf(ElseModel.class));

        // Verify that the newly created ElseModel behaves like a fresh Model
        assertFalse("New ElseModel should not be marked as skipped", model.isSkipped());
        assertFalse("New ElseModel should not be marked as handled", model.isHandled());
        assertNull("Tag should be null by default", model.getTag());
    }

    @Test
    public void beginPushesElseModelOntoStackWhenPreconditionsValid() throws ActionException {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Preconditions are valid (zero attributes)
        assertTrue(action.validPreconditions(ctx, "else", emptyAttrs));

        // Invoke the public begin method defined in BaseModelAction (inherited)
        action.begin(ctx, "else", emptyAttrs);

        // After begin, the top of the model stack should be an ElseModel
        assertFalse("Model stack should not be empty after begin()", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertThat("Top model on stack should be ElseModel", top, instanceOf(ElseModel.class));
    }

    @Test(expected = ActionException.class)
    public void beginThrowsActionExceptionWhenPreconditionsInvalid() throws ActionException {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create attributes that violate the zero‑attribute rule
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        // Preconditions are expected to be false
        assertFalse(action.validPreconditions(ctx, "else", attrs));

        // The BaseModelAction.begin implementation should detect the invalid preconditions
        // and throw an ActionException. If it does not, the test will fail because the
        // expected exception is not thrown.
        action.begin(ctx, "else", attrs);
    }
}

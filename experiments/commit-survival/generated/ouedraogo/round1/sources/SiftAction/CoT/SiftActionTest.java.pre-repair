package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link SiftAction}.
 *
 * The tests focus on the two protected methods that {@code SiftAction}
 * overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks that the element has
 *       zero attributes.</li>
 *   <li>{@code buildCurrentModel(...)} – creates a new {@link SiftModel}
 *       instance.</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a small concrete subclass
 * {@link TestableSiftAction} is defined that simply exposes them as
 * {@code public} methods for testing purposes.
 *
 * The test suite covers:
 *
 * <ol>
 *   <li>Normal behaviour with an empty {@link Attributes} instance.</li>
 *   <li>Behaviour when at least one attribute is present (expecting the
 *       pre‑condition validation to fail).</li>
 *   <li>Null‑attribute handling – the underlying {@code PreconditionValidator}
 *       is expected to throw a {@link NullPointerException}.</li>
 *   <li>Correct type and non‑null return value from {@code buildCurrentModel}.</li>
 *   <li>Distinct instances are created on successive calls.</li>
 *   <li>Basic sanity checks on the freshly created {@link SiftModel}
 *       (e.g., tag is {@code null}, not marked as skipped).</li>
 * </ol>
 */
public class SiftActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link SiftAction}
     * publicly accessible for testing.
     */
    private static class TestableSiftAction extends SiftAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext intercon,
                                          String name,
                                          Attributes attributes) {
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String localName,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, localName, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} suitable for
     * invoking the protected methods.  The context itself is not used by the
     * overridden methods, therefore simple Mockito mocks are sufficient.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretContext(mockContext, mockInterpreter);
    }

    /** A concrete (non‑abstract) subclass of {@link SaxEventInterpretationContext}
     *  that simply forwards the constructor to the real class.  This avoids the
     *  need for a public constructor that the original class may not expose in
     *  older versions of Logback. */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        SaxEventInterpretContext(Context ctx, SaxEventInterpreter interpreter) {
            super(ctx, interpreter);
        }
    }

    // ------------------------------------------------------------------------
    //  Tests for validPreconditions(...)
    // ------------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.validPreconditions(ctx, "sift", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesPresent() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "value"); // one attribute

        boolean result = action.validPreconditions(ctx, "sift", attrs);
        assertFalse("validPreconditions should return false when attributes are supplied", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null should trigger a NullPointerException inside
        // PreconditionValidator (as it attempts to query the attribute count).
        action.validPreconditions(ctx, "sift", null);
    }

    // ------------------------------------------------------------------------
    //  Tests for buildCurrentModel(...)
    // ------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_returnsNonNullSiftModel() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.buildCurrentModel(ctx, "sift", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Returned model must be an instance of SiftModel",
                model, instanceOf(SiftModel.class));
    }

    @Test
    public void buildCurrentModel_returnsDifferentInstancesOnEachCall() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model first = action.buildCurrentModel(ctx, "sift", new AttributesImpl());
        Model second = action.buildCurrentModel(ctx, "sift", new AttributesImpl());

        assertNotSame("Each invocation should create a new SiftModel instance", first, second);
    }

    @Test
    public void newlyCreatedSiftModel_hasDefaultState() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SiftModel model = (SiftModel) action.buildCurrentModel(ctx, "sift", new AttributesImpl());

        // By default the tag is not set
        assertNull("Tag should be null for a freshly created SiftModel", model.getTag());

        // The model should not be marked as skipped or handled
        assertFalse("New model should not be marked as skipped", model.isSkipped());
        assertFalse("New model should not be marked as handled", model.isHandled());
    }

    // ------------------------------------------------------------------------
    //  Integration style test: using the public `begin` method from BaseModelAction
    // ------------------------------------------------------------------------

    @Test
    public void begin_callsValidPreconditionsAndBuildsModel() throws Exception {
        // This test exercises the public `begin` method defined in BaseModelAction.
        // It verifies that when the pre‑conditions are satisfied, a SiftModel is
        // pushed onto the interpretation context's model stack.

        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty attributes satisfy the pre‑condition
        Attributes emptyAttrs = new AttributesImpl();

        // Invoke the inherited `begin` method – it should not throw.
        action.begin(ctx, "sift", emptyAttrs);

        // After a successful begin, the context must contain a model on the stack.
        assertFalse("Model stack should not be empty after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertThat("Top model should be a SiftModel", top, instanceOf(SiftModel.class));
    }

    @Test(expected = ActionException.class)
    public void begin_throwsActionExceptionWhenPreconditionsFail() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute set that violates the zero‑attribute rule.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        // The `begin` method in BaseModelAction is expected to call
        // `validPreconditions`. When it returns false, BaseModelAction throws
        // an ActionException (the exact behaviour is defined in the superclass).
        action.begin(ctx, "sift", attrs);
    }
}

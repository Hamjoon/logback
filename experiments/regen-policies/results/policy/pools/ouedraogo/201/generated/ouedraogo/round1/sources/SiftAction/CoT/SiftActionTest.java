package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftActionTest {

    /**
     * Small concrete subclass that makes the protected methods of SiftAction
     * accessible for testing.
     */
    private static class TestableSiftAction extends SiftAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a minimal, functional SaxEventInterpretationContext.
     * The library allows a {@code null} Context and a {@code null}
     * SaxEventInterpreter for the purpose of unit testing the Action classes.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    // --------------------------------------------------------------------
    //  BASIC TESTS FOR THE PROTECTED HELPERS
    // --------------------------------------------------------------------
    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl(); // zero attributes
        boolean result = action.callValidPreconditions(ctx, "sift", emptyAttrs);
        assertTrue("validPreconditions should be true for zero attributes", result);
    }

    @Test
    public void validPreconditions_returnsTrueWhenAttributesIsNull() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.callValidPreconditions(ctx, "sift", null);
        assertTrue("validPreconditions should treat null attributes as zero attributes", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesNotEmpty() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value"); // one attribute
        boolean result = action.callValidPreconditions(ctx, "sift", attrs);
        assertFalse("validPreconditions must be false when there is at least one attribute", result);
    }

    @Test
    public void buildCurrentModel_returnsSiftModelInstance() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.callBuildCurrentModel(ctx, "sift", null);
        assertNotNull("buildCurrentModel must never return null", model);
        assertTrue("Returned model must be an instance of SiftModel",
                model instanceof SiftModel);
    }

    // --------------------------------------------------------------------
    //  INTEGRATION‑STYLE TESTS USING THE PUBLIC API (begin / end)
    // --------------------------------------------------------------------
    @Test
    public void beginPushesSiftModelWhenPreconditionsPass() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // zero attributes → preconditions pass
        Attributes emptyAttrs = new AttributesImpl();

        action.begin(ctx, "sift", emptyAttrs);

        // after begin the model stack must contain exactly one model of type SiftModel
        assertFalse("model stack should not be empty after successful begin", ctx.isModelStackEmpty());
        Model top = ctx.peekModel();
        assertNotNull("top model must not be null", top);
        assertTrue("top model must be a SiftModel", top instanceof SiftModel);
    }

    @Test
    public void beginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create an attribute set with one entry → preconditions fail
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        action.begin(ctx, "sift", attrs);

        assertTrue("model stack must stay empty when preconditions are not met",
                ctx.isModelStackEmpty());
    }

    @Test
    public void endPopsModelPushedByBegin() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // first, a successful begin
        action.begin(ctx, "sift", new AttributesImpl());

        // now end – this should pop the model
        action.end(ctx, "sift");

        assertTrue("model stack must be empty after matching end", ctx.isModelStackEmpty());
    }

    // --------------------------------------------------------------------
    //  EDGE CASES FOR begin / end WITH NULL PARAMETERS
    // --------------------------------------------------------------------
    @Test
    public void beginWithNullAttributesIsTreatedAsZeroAttributes() throws Exception {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        action.begin(ctx, "sift", null); // null attributes

        assertFalse("model stack must contain a model when attributes are null (treated as zero)",
                ctx.isModelStackEmpty());
        assertTrue("Pushed model must be a SiftModel",
                ctx.peekModel() instanceof SiftModel);
    }

    @Test
    public void beginWithNullContextDoesNotThrow() throws Exception {
        TestableSiftAction action = new TestableSiftAction();

        // Passing a null context should not cause a NPE inside begin;
        // the BaseModelAction implementation guards against it.
        // We simply verify that no exception propagates.
        try {
            action.begin(null, "sift", new AttributesImpl());
        } catch (Exception e) {
            fail("begin should not throw when SaxEventInterpretationContext is null, but got: " + e);
        }
    }

    @Test
    public void endWithNullContextDoesNotThrow() throws Exception {
        TestableSiftAction action = new TestableSiftAction();

        try {
            action.end(null, "sift");
        } catch (Exception e) {
            fail("end should not throw when SaxEventInterpretationContext is null, but got: " + e);
        }
    }

    // --------------------------------------------------------------------
    //  TOString sanity check (inherited from ContextAwareBase)
    // --------------------------------------------------------------------
    @Test
    public void toStringDoesNotReturnNullOrEmpty() {
        SiftAction action = new SiftAction();
        String s = action.toString();
        assertNotNull("toString must not return null", s);
        assertFalse("toString must not be empty", s.trim().isEmpty());
    }
}

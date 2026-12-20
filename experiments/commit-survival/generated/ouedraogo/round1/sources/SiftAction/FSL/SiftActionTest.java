package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;

/**
 * Unit tests for {@link SiftAction}.
 *
 * The tests focus on the two protected methods that contain the
 * custom logic of {@code SiftAction}:
 *
 * <ul>
 *   <li>{@code validPreconditions} – verifies that the action only accepts
 *       elements with zero attributes.</li>
 *   <li>{@code buildCurrentModel} – verifies that a {@link SiftModel}
 *       instance is created.</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a small test‑specific subclass
 * is used to expose them as {@code public} methods.
 */
public class SiftActionTest {

    /**
     * Helper subclass that exposes the protected methods of {@link SiftAction}
     * for direct testing.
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
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * of {@code SaxEventInterpretationContext} requires a {@link Context}
     * and a {@link SaxEventInterpreter}.  For the purpose of these unit tests
     * the actual implementations are irrelevant, therefore {@code null}
     * values are supplied – the class does not dereference them in the
     * code paths exercised by the tests.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Passing null is safe for the limited operations we perform
        // (pushModel / peekModel).  The real Logback implementation also
        // tolerates a null context when used in isolation.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenNoAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl(); // no attributes
        boolean result = action.callValidPreconditions(ctx, "sift", emptyAttrs);

        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenAttributesPresent() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "value"); // one attribute

        boolean result = action.callValidPreconditions(ctx, "sift", attrs);

        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    @Test
    public void buildCurrentModel_returnsSiftModelInstance() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(ctx, "sift", emptyAttrs);

        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Returned model should be an instance of SiftModel",
                model, instanceOf(SiftModel.class));
    }

    @Test
    public void beginPushesModelWhenPreconditionsAreMet() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl(); // zero attributes -> valid

        // The begin method is declared to throw ActionException, so we declare it.
        action.begin(ctx, "sift", emptyAttrs);

        // After a successful begin, the context should contain a SiftModel on top.
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertThat("Model on the stack must be a SiftModel", top, instanceOf(SiftModel.class));
    }

    @Test
    public void beginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar"); // non‑zero attributes -> invalid

        // According to BaseModelAction's contract, begin should abort silently
        // (i.e., not push a model) when preconditions are not satisfied.
        // We invoke it and then verify that the model stack is still empty.
        action.begin(ctx, "sift", attrs);

        assertTrue("Model stack must remain empty when preconditions are not met",
                ctx.isModelStackEmpty());
    }
}

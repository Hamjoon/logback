package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftAction}.
 *
 * <p>The tests focus on the two protected methods that
 * {@link SiftAction} overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – should accept only elements
 *       with **zero** attributes.</li>
 *   <li>{@code buildCurrentModel(...)} – must create a {@link SiftModel}
 *       instance.</li>
 * </ul>
 *
 * <p>In addition we verify the behaviour of the inherited {@code begin}
 * method (implemented in {@link BaseModelAction}) – when the pre‑conditions
 * are satisfied the model created by {@code buildCurrentModel} must be
 * pushed onto the {@link SaxEventInterpretationContext} stack.</p>
 *
 * <p>All objects are created through their public constructors; no
 * mocking of Logback library classes is performed, complying with the
 * exercise constraints.</p>
 */
public class SiftActionTest {

    /**
     * Helper that creates a {@link SaxEventInterpretationContext}
     * with a {@code null} {@link ch.qos.logback.core.Context}
     * and a {@code null} {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     *
     * <p>The {@code SiftAction} implementation does not depend on either
     * of those objects for the behaviour under test, so using {@code null}
     * keeps the test lightweight and avoids the need for heavy stubs.</p>
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * {@link SiftAction#validPreconditions(...)} must return {@code true}
     * when the element has **no** attributes.
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        SiftAction action = new SiftAction();
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        boolean result = action.validPreconditions(
                newInterpretationContext(),
                "sift",
                attrs);

        assertTrue("Pre‑conditions should be valid when there are no attributes", result);
    }

    /**
     * {@link SiftAction#validPreconditions(...)} must return {@code false}
     * when any attribute is present (the validator checks for zero attributes).
     */
    @Test
    public void testValidPreconditionsWithAttributes() {
        SiftAction action = new SiftAction();
        AttributesImpl attrs = new AttributesImpl();
        // add a dummy attribute: (uri, localName, qName, type, value)
        attrs.addAttribute("", "name", "name", "CDATA", "someValue");

        boolean result = action.validPreconditions(
                newInterpretationContext(),
                "sift",
                attrs);

        assertFalse("Pre‑conditions should be invalid when at least one attribute is present", result);
    }

    /**
     * {@link SiftAction#buildCurrentModel(...)} must always return a fresh
     * {@link SiftModel} instance.
     */
    @Test
    public void testBuildCurrentModelReturnsSiftModel() {
        SiftAction action = new SiftAction();
        AttributesImpl attrs = new AttributesImpl(); // attributes are irrelevant here

        Model model = action.buildCurrentModel(
                newInterpretationContext(),
                "sift",
                attrs);

        assertNotNull("The returned model must not be null", model);
        assertTrue("The returned model must be an instance of SiftModel",
                model instanceof SiftModel);
    }

    /**
     * The {@code begin} method (implemented in {@link BaseModelAction})
     * should push the model created by {@code buildCurrentModel} onto the
     * interpretation context stack **only** when pre‑conditions succeed.
     *
     * <p>This test verifies the *happy path* where pre‑conditions are met.</p>
     */
    @Test
    public void testBeginPushesModelWhenPreconditionsValid() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // zero attributes → valid

        // The begin method may throw ActionException; propagate if it does.
        action.begin(ctx, "sift", attrs);

        // After a successful begin the top of the stack must be a SiftModel.
        Model top = ctx.peekModel();
        assertNotNull("Model stack must contain a model after begin()", top);
        assertTrue("The pushed model must be a SiftModel", top instanceof SiftModel);
    }

    /**
     * The {@code begin} method must **not** push a model when pre‑conditions
     * fail. This complements the previous test and exercises the negative
     * branch.
     */
    @Test
    public void testBeginDoesNotPushModelWhenPreconditionsInvalid() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar"); // introduces an attribute → invalid

        // Calling begin should not throw, but must leave the model stack empty.
        action.begin(ctx, "sift", attrs);

        assertTrue("Model stack should remain empty when pre‑conditions are invalid",
                ctx.isModelStackEmpty());
    }
}

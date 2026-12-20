package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseAction}.
 *
 * <p>The suite is built step‑by‑step as if three independent experts
 * contributed one test case per method, identified edge‑cases,
 * and finally merged everything into this single file.</p>
 *
 * <p>Only the public API of the classes that appear in the supplied source
 * (or in the abbreviated dependency list) is used; no additional mocking
 * frameworks are employed.</p>
 */
public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * publicly accessible for testing.
     */
    private static class TestableElseAction extends ElseAction {
        public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} suitable for the
     * tests.  A real {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * is not required for the behaviour exercised here, so {@code null} is
     * passed safely.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // ContextBase is a concrete implementation of the Context interface
        // shipped with Logback and therefore allowed by the rules.
        return new SaxEventInterpretationContext(new ContextBase(), null);
    }

    /**
     * Test that {@code validPreconditions} returns {@code true} when the
     * element has **no** attributes – the normal situation for an <else>
     * element.
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.exposeValidPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * Edge‑case test: an <else> element that mistakenly carries an attribute.
     * {@link PreconditionValidator#validateZeroAttributes()} should mark the
     * validation as failed, therefore {@code validPreconditions} must return
     * {@code false}.
     */
    @Test
    public void testValidPreconditionsWithUnexpectedAttribute() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list containing a single dummy attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.exposeValidPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions should be false when unexpected attributes are present", result);
    }

    /**
     * Verify that {@code buildCurrentModel} creates an instance of
     * {@link ElseModel}.  The method does not depend on the supplied arguments,
     * but they are passed to respect the signature.
     */
    @Test
    public void testBuildCurrentModelCreatesElseModel() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new AttributesImpl();

        Model model = action.exposeBuildCurrentModel(ctx, "else", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of ElseModel", model instanceof ElseModel);
    }

    /**
     * The inherited {@code begin} method (from {@link BaseModelAction}) should
     * invoke {@code validPreconditions} and, when they succeed, push the model
     * produced by {@code buildCurrentModel} onto the interpretation context
     * stack.
     *
     * <p>This test exercises the complete flow:</p>
     * <ul>
     *   <li>no attributes → pre‑conditions succeed</li>
     *   <li>model built is an {@link ElseModel}</li>
     *   <li>the model becomes the top of the context stack</li>
     * </ul>
     */
    @Test
    public void testBeginPushesElseModelWhenValid() throws Exception {
        ElseAction action = new ElseAction(); // we can use the concrete class directly
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Ensure the stack is initially empty
        assertTrue("Model stack should start empty", ctx.isModelStackEmpty());

        // Call the public begin method (throws ActionException)
        action.begin(ctx, "else", emptyAttrs);

        // After begin, the stack must contain exactly one model
        assertFalse("Model stack should contain a model after begin", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model after begin must not be null", top);
        assertTrue("Top model should be an ElseModel", top instanceof ElseModel);
    }

    /**
     * Edge‑case: invoking {@code begin} with an attribute should cause the
     * pre‑condition validation to fail.  According to {@link BaseModelAction}'s
     * contract, when validation fails the method should **not** push any model
     * onto the stack and must not throw an exception.
     *
     * <p>Because the exact behaviour of {@code begin} on failure is not
     * documented in the supplied source, this test asserts the most defensive
     * expectation: the stack remains unchanged.</p>
     */
    @Test
    public void testBeginDoesNotPushWhenInvalidPreconditions() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list with a bogus attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // Stack should be empty before the call
        assertTrue(ctx.isModelStackEmpty());

        // Call begin – it must not throw, but also must not push a model.
        action.begin(ctx, "else", attrs);

        // Verify stack is still empty.
        assertTrue("Model stack must remain empty when preconditions are invalid", ctx.isModelStackEmpty());
    }
}

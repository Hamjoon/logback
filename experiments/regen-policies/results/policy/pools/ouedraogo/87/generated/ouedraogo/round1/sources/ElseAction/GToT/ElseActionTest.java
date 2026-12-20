package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseAction}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of the public (inherited) API.</li>
 *   <li>Basic functional tests for the two overridden protected methods.</li>
 *   <li>Edge‑case tests that exercise pre‑condition validation (zero vs non‑zero attributes).</li>
 *   <li>Integration‑style test of {@code begin(..)} to verify that a model is pushed only when
 *       pre‑conditions are satisfied.</li>
 * </ul>
 *
 * No external mocking frameworks are used for Logback classes – real objects are instantiated
 * through the public constructors that are part of the supplied API.  A tiny concrete subclass
 * {@link TestableElseAction} is created solely to expose the protected methods for direct testing.
 */
public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * visible for unit testing.  No behaviour is altered.
     */
    private static class TestableElseAction extends ElseAction {
        /** expose {@code validPreconditions} */
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }

        /** expose {@code buildCurrentModel} */
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ctx,
                                       String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ctx, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The {@code Context}
     * and {@code SaxEventInterpreter} arguments are not needed for the logic under test,
     * therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * -------------------------------------------------------------------------
     * 1.  Public API of {@link ElseAction}
     * -------------------------------------------------------------------------
     *
     * ElseAction does not declare its own public methods; it inherits the public
     * API from {@link BaseModelAction} (and ultimately from {@link Action}):
     *
     * <pre>
     *   void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     *   void body(SaxEventInterpretationContext, String) throws ActionException
     *   void end(SaxEventInterpretationContext, String) throws ActionException
     *   String toString()
     * </pre>
     *
     * The two methods that ElseAction overrides are protected:
     *
     * <pre>
     *   protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)
     *   protected Model    buildCurrentModel(SaxEventInterpretationContext, String, Attributes)
     * </pre>
     *
     * The test suite focuses on these overridden methods and on the behaviour
     * of {@code begin(...)} that relies on them.
     */

    /* ----------------------------------------------------------------------
       2. Basic functional tests
       ---------------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithNoAttributes_ReturnsTrue() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should succeed when there are no attributes", result);
    }

    @Test
    public void testValidPreconditions_WithOneAttribute_ReturnsFalse() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create an Attributes instance containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions should fail when any attribute is present", result);
    }

    @Test
    public void testBuildCurrentModel_ReturnsElseModelInstance() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // attributes are irrelevant here

        Model model = action.buildCurrentModel(ctx, "else", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ElseModel",
                model instanceof ElseModel);
    }

    /* ----------------------------------------------------------------------
       3. Edge‑case / integration tests (begin() uses the two protected methods)
       ---------------------------------------------------------------------- */

    @Test
    public void testBegin_PushesElseModelWhenPreconditionsAreMet() throws Exception {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl emptyAttrs = new AttributesImpl();

        // invoke the public begin() method defined in BaseModelAction
        action.begin(ctx, "else", emptyAttrs);

        // after a successful begin, the model stack must contain exactly one model
        assertFalse("Model stack should not be empty after successful begin", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertTrue("Top model must be an ElseModel", top instanceof ElseModel);
    }

    @Test
    public void testBegin_DoesNotPushModelWhenPreconditionsFail() throws Exception {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create a non‑empty attribute set to trigger pre‑condition failure
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // invoke begin(); according to BaseModelAction's contract it should return
        // early without pushing a model.
        action.begin(ctx, "else", attrs);

        assertTrue("Model stack must remain empty when preconditions are invalid",
                ctx.isModelStackEmpty());
    }
}

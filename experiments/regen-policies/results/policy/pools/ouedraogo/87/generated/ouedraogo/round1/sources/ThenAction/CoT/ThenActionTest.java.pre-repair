package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Unit tests for {@link ThenAction}.
 *
 * The tests cover:
 * 1. Public (inherited) methods {@code begin}, {@code body}, {@code end}.
 * 2. The protected overrides {@code validPreconditions} and {@code buildCurrentModel}.
 * 3. Edge‑case handling such as non‑zero attributes and {@code null} arguments.
 *
 * A small concrete subclass {@code TestableThenAction} is used to expose the
 * protected methods for direct testing.
 */
public class ThenActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ThenAction}
     * publicly accessible for unit‑testing.
     */
    private static class TestableThenAction extends ThenAction {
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
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * permits {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because the tests exercise only the stack‑management behaviour that does
     * not depend on those collaborators.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * ----------------------------------------------------------------------
     * 1.  List of public (inherited) methods of {@link ThenAction}
     * ----------------------------------------------------------------------
     *
     * From {@link BaseModelAction} (and its super‑class {@link Action}):
     *
     *   public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                     String name,
     *                     Attributes attributes) throws ActionException
     *
     *   public void body(SaxEventInterpretationContext ec,
     *                    String body) throws ActionException
     *
     *   public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name) throws ActionException
     *
     * The two protected overrides that we need to test directly are:
     *
     *   protected boolean validPreconditions(SaxEventInterpretationContext interpcont,
     *                                         String name,
     *                                         Attributes attributes)
     *
     *   protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                                     String name,
     *                                     Attributes attributes)
     */

    // ----------------------------------------------------------------------
    // 2. Basic tests for the overridden protected methods
    // ----------------------------------------------------------------------

    @Test
    public void validPreconditionsReturnsTrueWhenNoAttributes() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = action.callValidPreconditions(ctx, "then", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenAttributesPresent() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "dummy", "CDATA", "value");

        boolean result = action.callValidPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditionsThrowsNPEWhenAttributesIsNull() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // This call is expected to throw NPE because PreconditionValidator
        // dereferences the Attributes argument.
        action.callValidPreconditions(ctx, "then", null);
    }

    @Test
    public void buildCurrentModelCreatesThenModelInstance() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(ctx, "then", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Returned model should be an instance of ThenModel", model, instanceOf(ThenModel.class));
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case / exception tests for the public API (begin / end)
    // ----------------------------------------------------------------------

    @Test
    public void beginPushesThenModelWhenPreconditionsAreValid() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // No exception expected
        action.begin(ctx, "then", emptyAttrs);

        // After a successful begin the top of the model stack must be a ThenModel
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertThat("Model pushed by begin() must be a ThenModel", top, instanceOf(ThenModel.class));
    }

    @Test
    public void beginThrowsActionExceptionWhenPreconditionsAreInvalid() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "unexpected", "CDATA", "value");

        try {
            action.begin(ctx, "then", attrs);
            fail("Expected ActionException because preconditions are violated (attributes present)");
        } catch (ActionException ae) {
            // Expected path – the exception message typically contains location info.
            assertNotNull("ActionException should contain a message", ae.getMessage());
        }
    }

    @Test
    public void endPopsModelAndLeavesStackEmpty() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // First push a model using begin()
        action.begin(ctx, "then", emptyAttrs);
        assertFalse("Stack must not be empty after begin()", ctx.isModelStackEmpty());

        // Now call end() – it should pop the model
        action.end(ctx, "then");
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void beginThrowsNPEWhenAttributesIsNull() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // The BaseModelAction implementation forwards the attributes to
        // validPreconditions which will NPE on a null argument.
        action.begin(ctx, "then", null);
    }

    @Test
    public void bodyDoesNotThrowWhenCalled() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // The default implementation in Action simply does nothing, but we
        // verify that invoking it does not raise an exception.
        action.body(ctx, "any body text");
    }
}

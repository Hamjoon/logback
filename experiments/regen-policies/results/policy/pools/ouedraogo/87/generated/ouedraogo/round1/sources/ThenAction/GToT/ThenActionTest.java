package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ThenAction}.
 *
 * <p>This file follows the step‑by‑step plan described in the task:
 * <ol>
 *   <li>List the public methods (including inherited ones).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Write dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * <p>Only the classes, constructors and methods that appear in the supplied
 * source code or in the listed dependency signatures are used.  No mocking
 * frameworks are employed; a tiny concrete {@code SimpleContext} implementation
 * is provided solely for the purpose of constructing a {@code SaxEventInterpretationContext}
 * instance.
 */
public class ThenActionTest {

    /* -------------------------------------------------------------
     *  1. Public methods of ThenAction (including inherited ones)
     * -------------------------------------------------------------
     *
     * From {@code BaseModelAction} (which extends {@code Action}):
     *
     *   public void begin(SaxEventInterpretationContext ctx,
     *                     String name, Attributes attrs) throws ActionException
     *
     *   public void body(SaxEventInterpretationContext ctx,
     *                    String body) throws ActionException
     *
     *   public void end(SaxEventInterpretationContext ctx,
     *                   String name) throws ActionException
     *
     *   protected abstract Model buildCurrentModel(SaxEventInterpretationContext ic,
     *                                              String name, Attributes attrs)
     *
     *   protected boolean validPreconditions(SaxEventInterpretationContext ic,
     *                                         String name, Attributes attrs)
     *
     * The concrete class {@code ThenAction} overrides the two protected
     * methods above; the three public methods are inherited unchanged.
     */

    /* -------------------------------------------------------------
     *  Helper types
     * ------------------------------------------------------------- */

    /**
     * Minimal {@code Context} implementation required only so that we can
     * instantiate {@code SaxEventInterpretationContext}.  All methods are no‑ops.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.spi.StatusManager sm) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return this; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public boolean isResetResistant() { return false; }
    }

    /**
     * Subclass of {@link ThenAction} exposing the protected methods so that
     * they can be called directly from the test code.
     */
    private static class TestableThenAction extends ThenAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                          String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    private final TestableThenAction action = new TestableThenAction();
    private final SaxEventInterpretationContext ctx =
            new SaxEventInterpretationContext(new SimpleContext(), null);

    /* -------------------------------------------------------------
     *  2. Basic test cases for the two overridden methods
     * ------------------------------------------------------------- */

    /** Basic happy‑path test for {@code validPreconditions}: no attributes → valid. */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        Attributes emptyAttrs = new AttributesImpl();               // no attributes
        boolean result = action.callValidPreconditions(ctx, "then", emptyAttrs);
        assertTrue("validPreconditions should return true when there are no attributes", result);
    }

    /** Basic test for {@code buildCurrentModel}: should return a {@link ThenModel}. */
    @Test
    public void testBuildCurrentModelReturnsThenModel() {
        Attributes emptyAttrs = new AttributesImpl();
        Model model = action.callBuildCurrentModel(ctx, "then", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of ThenModel",
                model instanceof ThenModel);
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exception scenarios
     * -------------------------------------------------------------
     *
     *   a) Non‑empty attribute list – {@code PreconditionValidator.validateZeroAttributes()}
     *      should mark the pre‑condition as invalid, therefore {@code validPreconditions}
     *      must return false.
     *
     *   b) Null {@code Attributes} – the constructor of {@code PreconditionValidator}
     *      expects a non‑null {@code Attributes}. Passing {@code null} is therefore
     *      expected to raise a {@link NullPointerException}.
     *
     *   c) Null {@code SaxEventInterpretationContext} – similarly, a null context
     *      should cause an NPE when the validator tries to access it.
     */

    /** Edge case: an attribute is present – pre‑condition must be invalid (false). */
    @Test
    public void testValidPreconditionsWithUnexpectedAttribute() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "unexpected", "CDATA", "value");

        boolean result = action.callValidPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should return false when an attribute is present", result);
    }

    /** Edge case: passing {@code null} for Attributes should throw NPE. */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributes() {
        action.callValidPreconditions(ctx, "then", null);
    }

    /** Edge case: passing {@code null} for the interpretation context should throw NPE. */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullContext() {
        Attributes emptyAttrs = new AttributesImpl();
        action.callValidPreconditions(null, "then", emptyAttrs);
    }

    /** Edge case: buildCurrentModel should tolerate null name/attributes (they are unused). */
    @Test
    public void testBuildCurrentModelWithNullParameters() {
        Model model = action.callBuildCurrentModel(ctx, null, null);
        assertNotNull("buildCurrentModel must still create a ThenModel when name/attributes are null",
                model);
        assertTrue(model instanceof ThenModel);
    }

    /* -------------------------------------------------------------
     *  4. Tests for the inherited public API (begin / body / end)
     * -------------------------------------------------------------
     *
     * The inherited methods delegate to the protected hooks defined above.
     * For the purpose of this test suite we verify that they do not throw
     * unexpected exceptions when called with valid arguments.
     */

    @Test
    public void testBeginDoesNotThrow() throws Exception {
        // Using the real ThenAction (the public method is inherited from BaseModelAction)
        ThenAction realAction = new ThenAction();
        Attributes emptyAttrs = new AttributesImpl();
        realAction.begin(ctx, "then", emptyAttrs);   // should not throw
    }

    @Test
    public void testBodyDoesNotThrow() throws Exception {
        ThenAction realAction = new ThenAction();
        realAction.body(ctx, "some body text");      // body is a no‑op in BaseModelAction
    }

    @Test
    public void testEndDoesNotThrow() throws Exception {
        ThenAction realAction = new ThenAction();
        realAction.end(ctx, "then");                 // should not throw
    }
}

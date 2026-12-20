package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ThenAction}.
 *
 * <p>The suite is built in three logical steps as required by the task:</p>
 *
 * <ol>
 *   <li>Listing of all public methods (including inherited ones) together with their signatures.</li>
 *   <li>Basic tests that verify the normal behaviour of each method.</li>
 *   <li>Additional tests that target edge‑cases and exception handling.</li>
 * </ol>
 *
 * <p>Because the methods we need to test are <em>protected</em> in {@code ThenAction},
 * a small test‑only subclass is created that exposes them as {@code public} methods.
 * This approach avoids reflection and keeps the tests readable.</p>
 */
public class ThenActionTest {

    /* --------------------------------------------------------------------- *
     *  1. PUBLIC METHOD LIST (including inherited public methods)
     * --------------------------------------------------------------------- *
     *
     *   From BaseModelAction (the direct superclass):
     *
     *   - void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                String name,
     *                Attributes attributes) throws ActionException
     *
     *   - void body(SaxEventInterpretationContext ec,
     *               String body) throws ActionException
     *
     *   - void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *              String name) throws ActionException
     *
     *   From java.lang.Object (inherited):
     *
     *   - String toString()
     *
     *   --------------------------------------------------------------------- *
     *   The class itself does **not** declare any public method; it only
     *   overrides the two protected methods shown below.
     *   --------------------------------------------------------------------- *
     */

    /**
     * Helper subclass that makes the two protected methods of {@link ThenAction}
     * visible for testing.
     */
    private static class TestableThenAction extends ThenAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name,
                                            org.xml.sax.Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name,
                                       org.xml.sax.Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    /**
     * Utility method to create a minimal {@link SaxEventInterpretationContext}.
     * The constructor of {@code SaxEventInterpretationContext} accepts {@code null}
     * for both arguments – the context and the interpreter – because the
     * methods under test do not interact with them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* --------------------------------------------------------------------- *
     *  2. BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithNoAttributes_ShouldReturnTrue() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // an empty attribute list – this is the “happy path”
        AttributesImpl attrs = new AttributesImpl(); // zero attributes
        boolean result = action.validPreconditions(ic, "then", attrs);

        assertTrue("validPreconditions should return true when there are no attributes", result);
    }

    @Test
    public void testValidPreconditions_WithOneAttribute_ShouldReturnFalse() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // add a single (dummy) attribute – the validator expects zero attributes
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ic, "then", attrs);

        assertFalse("validPreconditions should return false when attributes are present", result);
    }

    @Test
    public void testBuildCurrentModel_ReturnsThenModelInstance() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // attributes are irrelevant for the current implementation
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ic, "then", attrs);

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ThenModel",
                model instanceof ThenModel);
    }

    /* --------------------------------------------------------------------- *
     *  3. EDGE‑CASE & EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ShouldThrowNPE() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Passing null for the Attributes argument – PreconditionValidator does not accept null.
        action.validPreconditions(ic, "then", null);
    }

    @Test
    public void testValidPreconditions_NullInterpretationContext_ShouldStillWork() {
        TestableThenAction action = new TestableThenAction();

        // Null interpretation context is tolerated because the validator only stores the reference.
        AttributesImpl attrs = new AttributesImpl(); // zero attributes
        boolean result = action.validPreconditions(null, "then", attrs);

        assertTrue("validPreconditions should still return true when the interpretation context is null", result);
    }

    @Test
    public void testValidPreconditions_EmptyStringName_ShouldReturnTrueWhenNoAttributes() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // zero attributes
        boolean result = action.validPreconditions(ic, "", attrs);

        assertTrue("validPreconditions should ignore the element name and return true when attributes are empty", result);
    }

    @Test
    public void testBuildCurrentModel_WithNullParameters_ShouldReturnThenModel() {
        TestableThenAction action = new TestableThenAction();

        // All parameters are null – the implementation does not use any of them.
        Model model = action.buildCurrentModel(null, null, null);

        assertNotNull("buildCurrentModel must not return null even when all arguments are null", model);
        assertTrue("Returned model must still be a ThenModel instance", model instanceof ThenModel);
    }

    @Test
    public void testBuildCurrentModel_WithAttributes_ShouldIgnoreAttributes() {
        TestableThenAction action = new TestableThenAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Populate attributes – the method does not inspect them.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        Model model = action.buildCurrentModel(ic, "then", attrs);

        assertNotNull("Model should not be null even when attributes are supplied", model);
        assertTrue("Model must be a ThenModel irrespective of supplied attributes", model instanceof ThenModel);
    }
}

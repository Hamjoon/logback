package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SiftAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (inherited) API – none are overridden, so the focus is on the
 *       protected methods introduced by {@code SiftAction}.</li>
 *   <li>Basic functionality of {@code validPreconditions} with zero and
 *       non‑zero attributes.</li>
 *   <li>Edge‑case handling such as {@code null} arguments.</li>
 *   <li>Correct creation of a {@link SiftModel} by {@code buildCurrentModel}.</li>
 * </ul>
 *
 * Because the methods under test are {@code protected}, a small concrete
 * subclass is used to expose them to the test code.
 */
public class SiftActionTest {

    /**
     * Helper subclass that simply forwards the protected methods so that the
     * test code can invoke them directly.
     */
    private static class TestableSiftAction extends SiftAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The constructor
     * only stores the supplied {@code Context} and {@code SaxEventInterpreter};
     * for the purpose of these tests they can safely be {@code null}.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /*** -------------------------------------------------------------------- ***/
    /***                     BASIC VALID PRECONDITION TESTS                  ***/
    /*** -------------------------------------------------------------------- ***/

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenNoAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.callValidPreconditions(ic, "sift", emptyAttrs);
        assertTrue("validPreconditions must be true when there are no attributes", result);
    }

    @Test
    public void validPreconditions_ShouldReturnFalse_WhenAttributesPresent() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "myAttr", "myAttr", "CDATA", "someValue"); // one attribute

        boolean result = action.callValidPreconditions(ic, "sift", attrs);
        assertFalse("validPreconditions must be false when attributes are supplied", result);
    }

    /*** -------------------------------------------------------------------- ***/
    /***                     EDGE CASES FOR validPreconditions               ***/
    /*** -------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void validPreconditions_ShouldThrowNPE_WhenAttributesIsNull() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // The implementation of PreconditionValidator expects a non‑null Attributes
        // instance; passing null should therefore raise NPE.
        action.callValidPreconditions(ic, "sift", null);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_ShouldThrowNPE_WhenInterpretationContextIsNull() {
        TestableSiftAction action = new TestableSiftAction();

        Attributes emptyAttrs = new AttributesImpl();
        // The validator stores the context; a null context is not allowed.
        action.callValidPreconditions(null, "sift", emptyAttrs);
    }

    /*** -------------------------------------------------------------------- ***/
    /***                     BASIC BUILD CURRENT MODEL TESTS                  ***/
    /*** -------------------------------------------------------------------- ***/

    @Test
    public void buildCurrentModel_ShouldReturnNonNullSiftModel() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(ic, "sift", emptyAttrs);
        assertNotNull("buildCurrentModel must never return null", model);
        assertTrue("Returned model must be an instance of SiftModel",
                model instanceof SiftModel);
    }

    /*** -------------------------------------------------------------------- ***/
    /***                     EDGE CASES FOR buildCurrentModel                  ***/
    /*** -------------------------------------------------------------------- ***/

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenInterpretationContextIsNull() {
        TestableSiftAction action = new TestableSiftAction();
        Attributes emptyAttrs = new AttributesImpl();

        // The method does not use the context directly, but the signature
        // requires a non‑null argument; passing null is considered a contract
        // violation and should result in NPE.
        action.callBuildCurrentModel(null, "sift", emptyAttrs);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_ShouldThrowNPE_WhenAttributesIsNull() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // The method does not inspect attributes, but a null reference is still
        // illegal according to the API contract.
        action.callBuildCurrentModel(ic, "sift", null);
    }

    /*** -------------------------------------------------------------------- ***/
    /***                     INTEGRATION WITH BaseModelAction (begin)         ***/
    /*** -------------------------------------------------------------------- ***/

    @Test
    public void begin_ShouldPushSiftModelOntoStack_WhenPreconditionsValid() throws Exception {
        // This test exercises the public {@code begin} method inherited from
        // {@link BaseModelAction}.  The expected behaviour (based on the
        // typical implementation in Logback) is:
        //   1. Validate preconditions.
        //   2. Build a model via {@code buildCurrentModel}.
        //   3. Push the created model onto the interpretation context stack.
        // Because the actual {@code BaseModelAction} source is not provided,
        // the test makes the minimal assumptions that no exception is thrown
        // and that a model is indeed placed on the stack.

        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        // Use empty attributes so that preconditions succeed.
        Attributes emptyAttrs = new AttributesImpl();
        action.begin(ic, "sift", emptyAttrs);

        // After a successful begin, the context should contain a model.
        assertFalse("Model stack must not be empty after begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertNotNull("Top model on the stack must not be null", top);
        assertTrue("Top model must be a SiftModel", top instanceof SiftModel);
    }

    @Test(expected = Exception.class)
    public void begin_ShouldThrowException_WhenPreconditionsFail() throws Exception {
        // When attributes are present, {@code validPreconditions} returns false,
        // and the default implementation of {@code BaseModelAction.begin}
        // is expected to raise an {@link ActionException} (or a generic
        // {@code Exception}) because the element is not allowed.
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = newInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        action.begin(ic, "sift", attrs);
    }
}

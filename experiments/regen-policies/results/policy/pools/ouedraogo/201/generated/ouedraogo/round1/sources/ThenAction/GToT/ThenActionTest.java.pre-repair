package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ThenActionTest {

    /**
     * Helper method to create a minimal SaxEventInterpretationContext.
     * The constructor of SaxEventInterpretationContext requires a Context and a
     * SaxEventInterpreter. For the purpose of unit‑testing the overridden methods
     * of {@link ThenAction} we do not need a fully‑functional context, therefore
     * we pass {@code null} for both arguments – the class tolerates it because
     * the methods under test never dereference those fields.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * ----------------------------------------------------------------------
     * PUBLIC METHOD LIST (extracted from ThenAction)
     * ----------------------------------------------------------------------
     * 1. protected boolean validPreconditions(SaxEventInterpretationContext interpcont,
     *                                          String name,
     *                                          Attributes attributes)
     *
     * 2. protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                                      String name,
     *                                      Attributes attributes)
     * ----------------------------------------------------------------------
     */

    /**
     * Basic test: validPreconditions should return true when the element has **no**
     * attributes (the only pre‑condition that ThenAction cares about).
     */
    @Test
    public void testValidPreconditions_WithNoAttributes_ReturnsTrue() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // an empty attribute list
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * Edge‑case test: when at least one attribute is present the validator should
     * mark the pre‑conditions as invalid and the method must return false.
     */
    @Test
    public void testValidPreconditions_WithAttributes_ReturnsFalse() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create an attribute list containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /**
     * Edge‑case test: passing {@code null} for the Attributes argument should
     * provoke a NullPointerException because {@link PreconditionValidator}
     * dereferences the object. The test verifies that the exception is indeed
     * thrown, confirming the method’s contract regarding null handling.
     */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ThrowsNPE() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null should cause a NPE inside PreconditionValidator.validateZeroAttributes()
        action.validPreconditions(ctx, "then", null);
    }

    /**
     * Basic test: buildCurrentModel must always return a new instance of
     * {@link ThenModel}. The returned object should be non‑null and its runtime
     * type must be ThenModel (a subclass of Model).
     */
    @Test
    public void testBuildCurrentModel_ReturnsThenModelInstance() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes are irrelevant for this method; we can pass an empty set.
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "then", attrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ThenModel", model instanceof ThenModel);
    }

    /**
     * Edge‑case test: verify that the method does **not** reuse a previously
     * created model. Each call must yield a distinct object (different identity).
     */
    @Test
    public void testBuildCurrentModel_ReturnsNewInstanceEachCall() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();

        Model first = action.buildCurrentModel(ctx, "then", attrs);
        Model second = action.buildCurrentModel(ctx, "then", attrs);

        assertNotSame("Each call to buildCurrentModel should produce a new instance", first, second);
    }

    /**
     * Edge‑case test: passing {@code null} for the element name should not affect
     * the creation of the model – the method does not use the name argument.
     * The test confirms that a valid ThenModel is still returned.
     */
    @Test
    public void testBuildCurrentModel_NullName_ReturnsThenModel() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, null, attrs);
        assertNotNull("Model should be created even when name is null", model);
        assertTrue("Model must be a ThenModel even when name is null", model instanceof ThenModel);
    }

    /**
     * Edge‑case test: passing {@code null} for the SaxEventInterpretationContext
     * should cause a NullPointerException because the validator (or the method)
     * dereferences the context. This mirrors the behaviour of the original
     * implementation which expects a non‑null context.
     */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullContext_ThrowsNPE() {
        ThenAction action = new ThenAction();

        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        action.validPreconditions(null, "then", attrs);
    }

    /**
     * Edge‑case test: passing {@code null} for the SaxEventInterpretationContext
     * to buildCurrentModel should also throw NPE because the method does not guard
     * against a null context.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullContext_ThrowsNPE() {
        ThenAction action = new ThenAction();

        AttributesImpl attrs = new AttributesImpl(); // empty attributes
        action.buildCurrentModel(null, "then", attrs);
    }
}

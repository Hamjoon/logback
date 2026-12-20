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
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The context argument is allowed to be {@code null} because the
     * {@link ThenAction} implementation does not dereference it
     * during the execution of the methods under test.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be {@code null} for the purpose of these tests.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@link ThenAction#validPreconditions} returns {@code true}
     * when the XML element has **no** attributes (the only allowed situation).
     */
    @Test
    public void testValidPreconditions_NoAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // An empty attribute list – zero attributes.
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * Verify that {@link ThenAction#validPreconditions} returns {@code false}
     * when the element contains any attribute (the validator expects zero).
     */
    @Test
    public void testValidPreconditions_WithAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list containing a single dummy attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /**
     * Verify that {@link ThenAction#buildCurrentModel} creates a fresh
     * {@link ThenModel} instance each time it is called.
     */
    @Test
    public void testBuildCurrentModel_ReturnsThenModel() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // First invocation
        Model model1 = action.buildCurrentModel(ctx, "then", new AttributesImpl());
        assertNotNull("First model instance must not be null", model1);
        assertTrue("First model must be an instance of ThenModel", model1 instanceof ThenModel);

        // Second invocation – should be a different object
        Model model2 = action.buildCurrentModel(ctx, "then", new AttributesImpl());
        assertNotNull("Second model instance must not be null", model2);
        assertTrue("Second model must be an instance of ThenModel", model2 instanceof ThenModel);
        assertNotSame("Each call must return a new ThenModel instance", model1, model2);
    }

    /**
     * Edge‑case: ensure that the newly created {@link ThenModel} has its
     * default state (no tag, not skipped, not handled) as defined by the
     * {@link Model} base class.
     */
    @Test
    public void testThenModel_DefaultState() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.buildCurrentModel(ctx, "then", new AttributesImpl());
        assertTrue("Model should be an instance of ThenModel", model instanceof ThenModel);
        ThenModel thenModel = (ThenModel) model;

        // Default values as per Model contract
        assertNull("Tag should be null by default", thenModel.getTag());
        assertFalse("Model should not be marked as skipped", thenModel.isSkipped());
        assertFalse("Model should not be marked as handled", thenModel.isHandled());
        assertTrue("Sub‑model list should be empty", thenModel.getSubModels().isEmpty());
    }
}

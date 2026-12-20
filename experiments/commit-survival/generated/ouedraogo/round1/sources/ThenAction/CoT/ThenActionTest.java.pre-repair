package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Test suite for {@link ThenAction}.
 *
 * <p>Public methods (inherited from {@link BaseModelAction}) are:</p>
 * <ul>
 *   <li>void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException</li>
 *   <li>void body(SaxEventInterpretationContext, String) throws ActionException</li>
 *   <li>void end(SaxEventInterpretationContext, String) throws ActionException</li>
 *   <li>String toString()</li>
 * </ul>
 *
 * <p>The class overrides two {@code protected} methods which are the focus of the tests:</p>
 * <ul>
 *   <li>boolean validPreconditions(SaxEventInterpretationContext, String, Attributes)</li>
 *   <li>Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)</li>
 * </ul>
 */
public class ThenActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor only needs a {@link ch.qos.logback.core.Context} and a
     * {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.  For the
     * purpose of these tests both can be {@code null} because the
     * {@link ThenAction} implementation does not touch them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true}
     * when the element has **no** attributes (the only pre‑condition
     * required by {@link ThenAction}).
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes
        String elementName = "then";

        // Act
        boolean result = action.validPreconditions(ctx, elementName, emptyAttrs);

        // Assert
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false}
     * when the element carries at least one attribute.  The
     * {@link PreconditionValidator} is instructed to validate that there
     * are zero attributes, therefore any attribute makes the validation fail.
     */
    @Test
    public void testValidPreconditionsWithAttributes() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        String elementName = "then";

        // Act
        boolean result = action.validPreconditions(ctx, elementName, attrs);

        // Assert
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /**
     * Test that {@code buildCurrentModel} always creates a fresh instance of
     * {@link ThenModel}.  The returned object must be non‑null and of the
     * expected concrete type.
     */
    @Test
    public void testBuildCurrentModelReturnsThenModel() {
        // Arrange
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String elementName = "then";
        Attributes attrs = new AttributesImpl(); // attributes are irrelevant

        // Act
        Model model = action.buildCurrentModel(ctx, elementName, attrs);

        // Assert
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ThenModel", model instanceof ThenModel);
    }

    /**
     * Edge‑case test: the overridden method should tolerate {@code null}
     * arguments because it does not dereference them.  The method must still
     * return a valid {@link ThenModel} instance and must not throw an exception.
     */
    @Test
    public void testBuildCurrentModelWithNullParameters() {
        // Arrange
        ThenAction action = new ThenAction();

        // Act & Assert – simply ensure no exception is thrown and the result is correct
        Model model = action.buildCurrentModel(null, null, null);

        assertNotNull("Model should be created even when parameters are null", model);
        assertTrue("Model must be a ThenModel even with null arguments", model instanceof ThenModel);
    }
}

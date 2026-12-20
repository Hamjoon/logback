package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ThenActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required for the tests.  The {@code SaxEventInterpreter} argument is
     * not needed for the behaviour under test, therefore {@code null} is
     * acceptable.
     */
    private SaxEventInterpretationContext createContext() {
        // ContextBase is a concrete implementation of the {@code Context}
        // interface shipped with Logback.
        return new SaxEventInterpretationContext(new ContextBase(), null);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true}
     * when the element has **no** attributes (the only allowed case for
     * {@code <then/>} in Logback's conditional configuration).
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();

        // An empty attribute list – zero attributes.
        Attributes emptyAttrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "then", emptyAttrs);
        assertTrue("validPreconditions should succeed when there are no attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false}
     * when any attribute is present.  The {@link PreconditionValidator}
     * is configured to accept *zero* attributes only, so the presence of
     * an attribute must be reported as invalid.
     */
    @Test
    public void testValidPreconditionsWithExtraAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();

        // Create an attribute list containing a single dummy attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should fail when attributes are present", result);
    }

    /**
     * Verify that {@code buildCurrentModel} creates a fresh instance of
     * {@link ThenModel}.  The returned object must be non‑null, be an
     * instance of {@code ThenModel}, and must not be marked as skipped.
     */
    @Test
    public void testBuildCurrentModelCreatesThenModel() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createContext();

        Model model = action.buildCurrentModel(ctx, "then", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be a ThenModel", model instanceof ThenModel);
        assertFalse("A newly created ThenModel must not be marked as skipped",
                model.isSkipped());
    }
}

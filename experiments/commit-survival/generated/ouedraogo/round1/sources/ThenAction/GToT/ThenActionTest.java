package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ThenAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Extraction of the public (inherited) API of {@code ThenAction}.</li>
 *   <li>Basic functionality of the two protected overrides:
 *       {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Edge‑case handling such as non‑zero attributes and {@code null}
 *       arguments.</li>
 *   <li>Verification that a fresh {@link ThenModel} instance is created on
 *       each call.</li>
 * </ul>
 *
 * <p>All tests are written in the same package as the class under test,
 * allowing direct access to the protected methods without reflection or
 * mocking.</p>
 */
public class ThenActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * suitable for the tests.  The {@code Context} and
     * {@code SaxEventInterpreter} arguments are not used by the methods
     * under test, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * --------------------------------------------------------------------
     * 1.  PUBLIC API extraction (inherited)
     *
     * The class {@code ThenAction} inherits the following public methods
     * from {@link BaseModelAction} / {@link Action}:
     *
     * <pre>
     * void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     * void body(SaxEventInterpretationContext, String) throws ActionException
     * void end(SaxEventInterpretationContext, String) throws ActionException
     * </pre>
     *
     * These methods are not overridden in {@code ThenAction} and are
     * therefore exercised indirectly through the protected overrides.
     * --------------------------------------------------------------------
     */

    /**
     * --------------------------------------------------------------------
     * 2.  BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------------
     */

    @Test
    public void testValidPreconditions_WithNoAttributes_ReturnsTrue() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // AttributesImpl with no attributes = zero‑length attribute list
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertTrue("validPreconditions should return true when there are no attributes", result);
    }

    @Test
    public void testValidPreconditions_WithOneAttribute_ReturnsFalse() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute list containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions should return false when attributes are present", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_WithNullAttributes_ThrowsNPE() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null should cause PreconditionValidator (or our code) to NPE
        action.validPreconditions(ctx, "then", null);
    }

    @Test
    public void testBuildCurrentModel_ReturnsThenModelInstance() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.buildCurrentModel(ctx, "then", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ThenModel", model instanceof ThenModel);
    }

    @Test
    public void testBuildCurrentModel_ReturnsNewInstanceEachCall() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model first = action.buildCurrentModel(ctx, "then", new AttributesImpl());
        Model second = action.buildCurrentModel(ctx, "then", new AttributesImpl());

        assertNotSame("Each call should produce a distinct ThenModel instance", first, second);
    }

    /**
     * --------------------------------------------------------------------
     * 3.  EDGE‑CASE & EXCEPTION SCENARIOS
     *
     * The following tests deliberately trigger unusual situations to ensure
     * robust handling:
     *
     * <ul>
     *   <li>Calling {@code validPreconditions} with a {@code null}
     *       {@link SaxEventInterpretationContext} – the method should throw
     *       {@link NullPointerException} because {@code PreconditionValidator}
     *       expects a non‑null context.</li>
     *   <li>Calling {@code buildCurrentModel} with a {@code null}
     *       attribute set – the method does not use the attribute list, so
     *       it should still return a fresh {@link ThenModel} instance.</li>
     * </ul>
     * --------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_WithNullContext_ThrowsNPE() {
        ThenAction action = new ThenAction();
        AttributesImpl attrs = new AttributesImpl();

        // Context is null; PreconditionValidator will attempt to use it.
        action.validPreconditions(null, "then", attrs);
    }

    @Test
    public void testBuildCurrentModel_WithNullAttributes_ReturnsThenModel() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes argument is null – the implementation ignores it.
        Model model = action.buildCurrentModel(ctx, "then", null);

        assertNotNull("Model should still be created when attributes are null", model);
        assertTrue("Model must be a ThenModel even when attributes are null", model instanceof ThenModel);
    }
}

package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ElseAction}.
 *
 * <p>This suite covers:
 * <ul>
 *   <li>Extraction of the public (inherited) API.</li>
 *   <li>Basic functionality of the two protected methods overridden by {@code ElseAction}
 *       – {@code validPreconditions} and {@code buildCurrentModel} – exercised through a
 *       small test‑helper subclass that makes them public.</li>
 *   <li>Edge‑case handling:
 *       <ul>
 *         <li>Zero attributes (the happy path).</li>
 *         <li>One or more attributes (pre‑condition should fail).</li>
 *         <li>Null {@link Attributes} argument (expected {@link NullPointerException}).</li>
 *         <li>Null {@link SaxEventInterpretationContext} argument (expected {@link NullPointerException}).</li>
 *       </ul>
 *   </li>
 *   <li>Verification that {@code buildCurrentModel} returns an {@link ElseModel} instance.</li>
 * </ul>
 *
 * <p>Only the classes, constructors and methods listed in the problem statement are used.
 * No mocking frameworks are employed – real objects are instantiated directly.</p>
 */
public class ElseActionTest {

    /**
     * Helper subclass that exposes the protected methods of {@link ElseAction}
     * as public methods so that they can be called from the test code.
     */
    private static class TestableElseAction extends ElseAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext interpcont,
                                         String name,
                                         Attributes attributes) {
            return super.validPreconditions(interpcont, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * only requires a {@link ch.qos.logback.core.Context} and a {@link
     * ch.qos.logback.core.joran.spi.SaxEventInterpreter}. Both can be {@code null}
     * for the purpose of these tests because the methods under test never dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /** --------------------------------------------------------------------- **/
    /**                     BASIC FUNCTIONALITY TESTS                         **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testValidPreconditions_WithNoAttributes_ReturnsTrue() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();               // zero attributes

        boolean result = action.validPreconditions(ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should succeed when no attributes are present", result);
    }

    @Test
    public void testValidPreconditions_WithOneAttribute_ReturnsFalse() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "someAttr", "someAttr", "CDATA", "value"); // one attribute

        boolean result = action.validPreconditions(ctx, "else", attrs);
        assertFalse("validPreconditions should fail when any attribute is present", result);
    }

    @Test
    public void testBuildCurrentModel_ReturnsElseModelInstance() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.buildCurrentModel(ctx, "else", new AttributesImpl());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("buildCurrentModel must return an instance of ElseModel",
                model instanceof ElseModel);
    }

    /** --------------------------------------------------------------------- **/
    /**                     EDGE‑CASE / EXCEPTION TESTS                        **/
    /** --------------------------------------------------------------------- **/

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ThrowsNPE() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Passing null for Attributes should cause a NullPointerException inside
        // PreconditionValidator.validateZeroAttributes().
        action.validPreconditions(ctx, "else", null);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullInterpretationContext_ThrowsNPE() {
        TestableElseAction action = new TestableElseAction();
        Attributes emptyAttrs = new AttributesImpl();

        // Passing null for the interpretation context should cause a NPE when
        // PreconditionValidator tries to access it.
        action.validPreconditions(null, "else", emptyAttrs);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullInterpretationContext_ThrowsNPE() {
        TestableElseAction action = new TestableElseAction();
        // The method itself does not use the context, but the contract of
        // BaseModelAction expects a non‑null argument; we verify that a NPE is thrown.
        action.buildCurrentModel(null, "else", new AttributesImpl());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullAttributes_ThrowsNPE() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Even though the implementation ignores the Attributes argument,
        // the abstract signature in BaseModelAction does not guard against null,
        // so we test the expected failure mode.
        action.buildCurrentModel(ctx, "else", null);
    }
}

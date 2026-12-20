package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ElseAction}
     * visible for direct testing.
     */
    private static class TestableElseAction extends ElseAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The constructor
     * of {@code SaxEventInterpretationContext} accepts a {@link ch.qos.logback.core.Context}
     * and a {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}. For the
     * purpose of these unit tests we can safely pass {@code null} for both
     * arguments because the methods we invoke do not depend on them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Public API of ElseAction (inherited from BaseModelAction / Action) */
    /* ---------------------------------------------------------------------- */
    // The public methods that ElseAction inherits are:
    //   void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   void body(SaxEventInterpretationContext, String) throws ActionException
    //   void end(SaxEventInterpretationContext, String) throws ActionException
    //   String toString()
    // (All of them are declared in the parent classes and are therefore part of
    //  ElseAction's public API.)

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic tests for the overridden protected methods */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithZeroAttributes_ReturnsTrue() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = action.validPreconditions(ic, "else", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void testValidPreconditions_WithOneAttribute_ReturnsFalse() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "dummy", "dummy", "CDATA", "value");

        boolean result = action.validPreconditions(ic, "else", attrs);
        assertFalse("validPreconditions should be false when any attribute is present", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_ThrowsNPE() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Passing null should result in a NPE because PreconditionValidator
        // expects a non‑null Attributes instance.
        action.validPreconditions(ic, "else", null);
    }

    @Test
    public void testBuildCurrentModel_ReturnsElseModelInstance() {
        TestableElseAction action = new TestableElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ic, "else", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertThat("Model should be an instance of ElseModel", model, instanceOf(ElseModel.class));
        // By default a newly created Model is not marked as skipped.
        assertFalse("New ElseModel should not be skipped", model.isSkipped());
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Edge‑case / exception handling tests for the public API          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBegin_WithValidPreconditions_DoesNotThrow() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No attributes => valid preconditions.
        Attributes emptyAttrs = new AttributesImpl();

        // The begin method may throw ActionException, but with valid preconditions
        // it must complete normally.
        action.begin(ic, "else", emptyAttrs);
        // If we reach this point, the test passes.
    }

    @Test
    public void testBegin_WithInvalidPreconditions_ThrowsActionException() {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Add a dummy attribute to make preconditions invalid.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        try {
            action.begin(ic, "else", attrs);
            fail("Expected ActionException because preconditions are invalid");
        } catch (ActionException ex) {
            // Expected path – the exception message should contain the element name.
            assertThat(ex.getMessage(), containsString("else"));
        }
    }

    @Test
    public void testBody_DoesNotThrowRegardlessOfInput() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Body is ignored by ElseAction; it should simply return without error.
        action.body(ic, "any body text");
    }

    @Test
    public void testEnd_DoesNotThrowRegardlessOfInput() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // End is a no‑op for ElseAction; ensure it does not raise an exception.
        action.end(ic, "else");
    }

    @Test
    public void testToString_ReturnsNonNullString() {
        ElseAction action = new ElseAction();
        String s = action.toString();
        assertNotNull("toString() must never return null", s);
        // The default implementation from Action includes the class name.
        assertThat(s, containsString("ElseAction"));
    }
}

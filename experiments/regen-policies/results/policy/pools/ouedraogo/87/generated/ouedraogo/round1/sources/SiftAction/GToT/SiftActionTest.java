package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SiftActionTest {

    /** Helper to create a minimal interpretation context. */
    private SaxEventInterpretationContext createContext() {
        // The constructor allows null for Context and SaxEventInterpreter in the current API.
        // This is sufficient for the purpose of exercising SiftAction's protected methods.
        return new SaxEventInterpretationContext(null, null);
    }

    /** --------------------------------------------------------------------
     *  Tests for validPreconditions(...)
     *  --------------------------------------------------------------------
     */

    @Test
    public void validPreconditionsReturnsTrueWhenNoAttributes() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        boolean result = action.validPreconditions(ic, "sift", emptyAttrs);
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenAttributesPresent() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();

        // Create an Attributes instance with a single attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        boolean result = action.validPreconditions(ic, "sift", attrs);
        assertFalse("validPreconditions should be false when attributes are supplied", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditionsThrowsNPEWhenAttributesIsNull() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();

        // According to the implementation, a null Attributes will be passed to
        // PreconditionValidator which will dereference it, resulting in NPE.
        action.validPreconditions(ic, "sift", null);
    }

    /** --------------------------------------------------------------------
     *  Tests for buildCurrentModel(...)
     *  --------------------------------------------------------------------
     */

    @Test
    public void buildCurrentModelCreatesSiftModelInstance() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ic, "sift", emptyAttrs);
        assertNotNull("buildCurrentModel should never return null", model);
        assertThat("Returned model should be an instance of SiftModel",
                model, instanceOf(SiftModel.class));
    }

    @Test
    public void buildCurrentModelReturnsNewInstanceOnEachCall() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model first = action.buildCurrentModel(ic, "sift", emptyAttrs);
        Model second = action.buildCurrentModel(ic, "sift", emptyAttrs);

        assertNotSame("Each call should return a distinct SiftModel instance", first, second);
    }

    /** --------------------------------------------------------------------
     *  Edge‑case & integration style checks
     *  --------------------------------------------------------------------
     */

    @Test
    public void buildCurrentModelDoesNotInteractWithContextStack() {
        // Ensure that calling buildCurrentModel does not accidentally push or pop
        // models on the provided interpretation context.
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();

        assertTrue("Model stack should be empty before invocation", ic.isModelStackEmpty());

        action.buildCurrentModel(ic, "sift", new AttributesImpl());

        assertTrue("Model stack should remain empty after invocation", ic.isModelStackEmpty());
    }

    @Test
    public void validPreconditionsLeavesPreconditionValidatorStateIntact() {
        // This test checks that calling validPreconditions does not mutate the
        // interpretation context (i.e., no properties are added).
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createContext();

        // Capture property map before invocation.
        java.util.Map<String, String> before = ic.getCopyOfPropertyMap();

        action.validPreconditions(ic, "sift", new AttributesImpl());

        java.util.Map<String, String> after = ic.getCopyOfPropertyMap();
        assertEquals("Interpretation context properties must remain unchanged", before, after);
    }
}

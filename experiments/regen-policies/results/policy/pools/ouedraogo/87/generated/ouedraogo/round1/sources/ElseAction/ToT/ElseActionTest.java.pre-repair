package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ElseActionTest {

    /**
     * Expert 1 – validates that {@code ElseAction.validPreconditions} returns {@code true}
     * when the XML element has **no** attributes (the only allowed case).
     */
    @Test
    public void testValidPreconditionsWithZeroAttributes() {
        ElseAction action = new ElseAction();

        // an empty attribute list – corresponds to a well‑formed <else/> element
        AttributesImpl attrs = new AttributesImpl();

        // the interpretation context is not used by {@code validPreconditions},
        // therefore a {@code null} value is sufficient for this unit test
        boolean ok = action.validPreconditions(null, "else", attrs);

        assertTrue("validPreconditions should be true when there are no attributes", ok);
    }

    /**
     * Expert 2 – validates that {@code ElseAction.validPreconditions} returns {@code false}
     * when the XML element contains **any** attribute (the validator enforces zero attributes).
     */
    @Test
    public void testValidPreconditionsWithUnexpectedAttribute() {
        ElseAction action = new ElseAction();

        // create an attribute list containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "unexpected", "CDATA", "value");

        boolean ok = action.validPreconditions(null, "else", attrs);

        assertFalse("validPreconditions should be false when unexpected attributes are present", ok);
    }

    /**
     * Expert 3 – validates that {@code ElseAction.buildCurrentModel} creates an instance
     * of {@link ElseModel} and that the returned model behaves like a fresh {@link Model}
     * (e.g., not marked as skipped or handled).
     */
    @Test
    public void testBuildCurrentModelCreatesElseModel() {
        ElseAction action = new ElseAction();

        // the interpretation context is irrelevant for the current implementation,
        // therefore a {@code null} value is acceptable.
        Model model = action.buildCurrentModel(null, "else", null);

        // verify the concrete type
        assertTrue("The model returned by buildCurrentModel should be an ElseModel",
                model instanceof ElseModel);

        // a freshly created model must not be marked as skipped or handled
        assertFalse("A new ElseModel should not be marked as skipped", model.isSkipped());
        assertFalse("A new ElseModel should not be marked as handled", model.isHandled());
    }
}

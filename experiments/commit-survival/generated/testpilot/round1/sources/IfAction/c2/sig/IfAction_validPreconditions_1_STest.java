package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfAction_validPreconditions_1_STest {

    /**
     * A thin wrapper around {@link IfAction} that makes the protected
     * {@code validPreconditions} method publicly accessible for testing.
     */
    private static class TestableIfAction extends IfAction {
        @Override
        public void addError(String msg, SaxEventInterpretationContext context) {
            // Suppress logging during the test – we only care about the boolean result.
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // --------- Positive case: correct element name and a valid condition attribute ----------
        AttributesImpl attrsOk = new AttributesImpl();
        attrsOk.addAttribute("", "condition", "condition", "CDATA", "true"); // a simple, valid condition
        boolean ok = action.callValidPreconditions(ctx, "if", attrsOk);
        assertTrue("validPreconditions should return true for a correct <if> element with a valid condition", ok);

        // --------- Negative case 1: wrong element name ----------
        boolean wrongName = action.callValidPreconditions(ctx, "notIf", attrsOk);
        assertFalse("validPreconditions should return false when the element name is not \"if\"", wrongName);

        // --------- Negative case 2: missing condition attribute ----------
        AttributesImpl attrsMissing = new AttributesImpl(); // no attributes at all
        boolean missingCond = action.callValidPreconditions(ctx, "if", attrsMissing);
        assertFalse("validPreconditions should return false when the required condition attribute is missing", missingCond);

        // --------- Negative case 3: empty condition value ----------
        AttributesImpl attrsEmpty = new AttributesImpl();
        attrsEmpty.addAttribute("", "condition", "condition", "CDATA", "   "); // whitespace only
        boolean emptyCond = action.callValidPreconditions(ctx, "if", attrsEmpty);
        assertFalse("validPreconditions should return false when the condition attribute is empty or blank", emptyCond);
    }
}

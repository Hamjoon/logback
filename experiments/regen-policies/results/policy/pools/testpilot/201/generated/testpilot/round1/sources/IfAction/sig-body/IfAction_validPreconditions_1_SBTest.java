package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class IfAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange – a mock interpretation context (its behaviour is not used by the validator)
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);

        // 1) Attributes contain the required "condition" attribute – should be valid
        AttributesImpl attrsWithCondition = new AttributesImpl();
        attrsWithCondition.addAttribute("", "condition", "condition", "CDATA", "true");

        IfAction ifAction = new IfAction();

        boolean resultWithCondition = ifAction.validPreconditions(mockContext, "if", attrsWithCondition);
        assertTrue("validPreconditions should return true when the 'condition' attribute is present", resultWithCondition);

        // 2) Attributes do NOT contain the required "condition" attribute – should be invalid
        AttributesImpl attrsWithoutCondition = new AttributesImpl(); // empty

        boolean resultWithoutCondition = ifAction.validPreconditions(mockContext, "if", attrsWithoutCondition);
        assertFalse("validPreconditions should return false when the 'condition' attribute is missing", resultWithoutCondition);
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ConversionRuleAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Mock the interpretation context – the validator only uses it for logging,
        // the return value of the method does not depend on its behaviour.
        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        ConversionRuleAction action = new ConversionRuleAction();

        // --------------------------------------------------------------
        // 1. Only the required CLASS attribute is present – should be valid.
        // --------------------------------------------------------------
        AttributesImpl attrs1 = new AttributesImpl();
        attrs1.addAttribute("", "", ConversionRuleAction.CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");
        attrs1.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        boolean result1 = action.validPreconditions(seic, "conversionRule", attrs1);
        assertTrue("validPreconditions should succeed when CLASS attribute is supplied", result1);

        // --------------------------------------------------------------
        // 2. Both CLASS and deprecated CONVERTER_CLASS attributes are present –
        //    should still be valid (warnings are emitted internally).
        // --------------------------------------------------------------
        AttributesImpl attrs2 = new AttributesImpl();
        attrs2.addAttribute("", "", ConversionRuleAction.CLASS_ATTRIBUTE, "CDATA", "my.package.MyConverter");
        attrs2.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", "my.package.OldConverter");
        attrs2.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        boolean result2 = action.validPreconditions(seic, "conversionRule", attrs2);
        assertTrue("validPreconditions should succeed when both CLASS and CONVERTER_CLASS are supplied", result2);

        // --------------------------------------------------------------
        // 3. Neither CLASS nor CONVERTER_CLASS is supplied – should be invalid.
        // --------------------------------------------------------------
        AttributesImpl attrs3 = new AttributesImpl();
        attrs3.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        boolean result3 = action.validPreconditions(seic, "conversionRule", attrs3);
        assertFalse("validPreconditions should fail when no class attribute is supplied", result3);
    }
}

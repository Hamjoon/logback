package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;

public class ConversionRuleAction_validPreconditions_1_STest {

    // expose the protected method for testing
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext seic, String name, Attributes attributes) {
            return super.validPreconditions(seic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // -------------------------------------------------
        // 1. Happy path – all required attributes present
        // -------------------------------------------------
        AttributesImpl happyAttrs = new AttributesImpl();
        happyAttrs.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD, "CDATA", "foo");
        happyAttrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS, "CDATA", "some.Class");
        SaxEventInterpretationContext happyCtx = Mockito.mock(SaxEventInterpretationContext.class);
        boolean happyResult = action.validPreconditions(happyCtx,
                ConversionRuleAction.CONVERSION_RULE, happyAttrs);
        assertTrue("Expected validPreconditions to succeed with correct attributes", happyResult);
        Mockito.verify(happyCtx, never()).addError(Mockito.anyString());

        // -------------------------------------------------
        // 2. Wrong element name
        // -------------------------------------------------
        SaxEventInterpretationContext wrongNameCtx = Mockito.mock(SaxEventInterpretationContext.class);
        boolean wrongNameResult = action.validPreconditions(wrongNameCtx,
                "unexpectedElement", happyAttrs);
        assertFalse("Expected validPreconditions to fail with wrong element name", wrongNameResult);
        Mockito.verify(wrongNameCtx).addError(contains("Unexpected element name"));

        // -------------------------------------------------
        // 3. Missing conversionWord attribute
        // -------------------------------------------------
        AttributesImpl missingWordAttrs = new AttributesImpl();
        missingWordAttrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS, "CDATA", "some.Class");
        SaxEventInterpretationContext missingWordCtx = Mockito.mock(SaxEventInterpretationContext.class);
        boolean missingWordResult = action.validPreconditions(missingWordCtx,
                ConversionRuleAction.CONVERSION_RULE, missingWordAttrs);
        assertFalse("Expected validPreconditions to fail when conversionWord is missing", missingWordResult);
        Mockito.verify(missingWordCtx).addError(contains("conversionWord"));

        // -------------------------------------------------
        // 4. Missing converterClass attribute
        // -------------------------------------------------
        AttributesImpl missingClassAttrs = new AttributesImpl();
        missingClassAttrs.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD, "CDATA", "foo");
        SaxEventInterpretationContext missingClassCtx = Mockito.mock(SaxEventInterpretationContext.class);
        boolean missingClassResult = action.validPreconditions(missingClassCtx,
                ConversionRuleAction.CONVERSION_RULE, missingClassAttrs);
        assertFalse("Expected validPreconditions to fail when converterClass is missing", missingClassResult);
        Mockito.verify(missingClassCtx).addError(contains("converterClass"));
    }
}

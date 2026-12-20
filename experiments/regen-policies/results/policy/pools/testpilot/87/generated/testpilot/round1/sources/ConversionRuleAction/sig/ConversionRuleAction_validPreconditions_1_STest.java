package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ConversionRuleAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Instance under test
        ConversionRuleAction action = new ConversionRuleAction();

        // Mocked interpretation context
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mocked SAX attributes
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1. Happy path – correct element name and both required attributes set
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTR)).thenReturn("myWord");
        Mockito.when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTR)).thenReturn("my.package.MyConverter");

        boolean ok = action.validPreconditions(ctx,
                JoranConstants.CONVERSION_RULE_TAG,
                attrs);
        assertTrue("validPreconditions should succeed with correct data", ok);
        // No error should have been reported
        Mockito.verify(ctx, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2. Wrong element name – should fail and log an error
        // -----------------------------------------------------------------
        boolean wrongName = action.validPreconditions(ctx,
                "unexpectedTag",
                attrs);
        assertFalse("validPreconditions should reject an unexpected element name", wrongName);
        Mockito.verify(ctx).addError(Mockito.matches("Unexpected element name.*"));

        // Reset the mock to isolate the next verification
        Mockito.reset(ctx);

        // -----------------------------------------------------------------
        // 3. Missing required attribute (conversionWord) – should fail and log an error
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTR)).thenReturn(null);
        Mockito.when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTR)).thenReturn("my.package.MyConverter");

        boolean missingAttr = action.validPreconditions(ctx,
                JoranConstants.CONVERSION_RULE_TAG,
                attrs);
        assertFalse("validPreconditions should reject missing conversionWord attribute", missingAttr);
        Mockito.verify(ctx).addError(Mockito.matches("Missing required attributes.*"));
    }
}

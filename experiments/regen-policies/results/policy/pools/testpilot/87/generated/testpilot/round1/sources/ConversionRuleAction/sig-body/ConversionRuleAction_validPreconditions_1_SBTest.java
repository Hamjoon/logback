package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ConversionRuleAction_validPreconditions_1_SBTest {

    /**
     * Tests the {@code validPreconditions} method of {@link ConversionRuleAction}.
     *
     * <p>Three situations are exercised in a single test method (as required):
     * <ul>
     *   <li>Both {@code class} and {@code conversionWord} attributes are present – the method must return {@code true}.</li>
     *   <li>Both {@code converterClass} and {@code class} attributes are present – the method must still return {@code true}
     *       (the deprecated attribute is ignored) and a warning must be issued.</li>
     *   <li>Neither {@code class} nor {@code converterClass} is supplied – the method must return {@code false}
     *       and an error must be reported.</li>
     * </ul>
     *
     * <p>The protected method is accessed via a small public wrapper subclass.
     */
    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Helper subclass exposing the protected method
        // -----------------------------------------------------------------
        class TestableConversionRuleAction extends ConversionRuleAction {
            boolean callValidPreconditions(SaxEventInterpretationContext seic,
                                           String name,
                                           Attributes attributes) {
                return super.validPreconditions(seic, name, attributes);
            }
        }

        TestableConversionRuleAction action = new TestableConversionRuleAction();

        // -----------------------------------------------------------------
        // Common mocks
        // -----------------------------------------------------------------
        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        // The name argument is irrelevant for the validation logic
        String elementName = "conversionRule";

        // -----------------------------------------------------------------
        // 1) Valid case – only the new 'class' attribute is present
        // -----------------------------------------------------------------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getLength()).thenReturn(2);
        // attribute 0 : class
        Mockito.when(attrsValid.getQName(0)).thenReturn(ConversionRuleAction.CLASS_ATTRIBUTE);
        Mockito.when(attrsValid.getValue(0)).thenReturn("my.package.MyConverter");
        // attribute 1 : conversionWord
        Mockito.when(attrsValid.getQName(1)).thenReturn(ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE);
        Mockito.when(attrsValid.getValue(1)).thenReturn("myWord");
        // any other attribute lookup returns null
        Mockito.when(attrsValid.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String qName = invocation.getArgument(0);
            if (ConversionRuleAction.CLASS_ATTRIBUTE.equals(qName)) return "my.package.MyConverter";
            if (ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE.equals(qName)) return "myWord";
            return null;
        });

        boolean resultValid = action.callValidPreconditions(seic, elementName, attrsValid);
        assertTrue("validPreconditions should succeed when required attributes are present", resultValid);
        // No error should have been reported
        Mockito.verify(seic, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2) Both deprecated and new class attributes are present – should still be valid
        // -----------------------------------------------------------------
        Attributes attrsBoth = Mockito.mock(Attributes.class);
        Mockito.when(attrsBoth.getLength()).thenReturn(3);
        // attribute 0 : class
        Mockito.when(attrsBoth.getQName(0)).thenReturn(ConversionRuleAction.CLASS_ATTRIBUTE);
        Mockito.when(attrsBoth.getValue(0)).thenReturn("my.package.NewConverter");
        // attribute 1 : converterClass (deprecated)
        Mockito.when(attrsBoth.getQName(1)).thenReturn(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE);
        Mockito.when(attrsBoth.getValue(1)).thenReturn("my.package.OldConverter");
        // attribute 2 : conversionWord
        Mockito.when(attrsBoth.getQName(2)).thenReturn(ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE);
        Mockito.when(attrsBoth.getValue(2)).thenReturn("myWord");
        // generic getValue(String) handling
        Mockito.when(attrsBoth.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String qName = invocation.getArgument(0);
            switch (qName) {
                case ConversionRuleAction.CLASS_ATTRIBUTE: return "my.package.NewConverter";
                case ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE: return "my.package.OldConverter";
                case ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE: return "myWord";
                default: return null;
            }
        });

        boolean resultBoth = action.callValidPreconditions(seic, elementName, attrsBoth);
        assertTrue("validPreconditions should succeed when both class attributes are supplied", resultBoth);
        // A warning about the deprecated attribute must have been issued
        Mockito.verify(seic, Mockito.atLeastOnce()).addWarn(Mockito.contains(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE));

        // -----------------------------------------------------------------
        // 3) Missing both class attributes – should fail
        // -----------------------------------------------------------------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getLength()).thenReturn(1);
        // attribute 0 : conversionWord only
        Mockito.when(attrsMissing.getQName(0)).thenReturn(ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE);
        Mockito.when(attrsMissing.getValue(0)).thenReturn("myWord");
        Mockito.when(attrsMissing.getValue(Mockito.anyString())).thenReturn(null);

        boolean resultMissing = action.callValidPreconditions(seic, elementName, attrsMissing);
        assertFalse("validPreconditions should fail when neither class nor converterClass is supplied", resultMissing);
        // An error about the missing CLASS_ATTRIBUTE must have been reported
        Mockito.verify(seic, Mockito.atLeastOnce()).addError(Mockito.contains(ConversionRuleAction.CLASS_ATTRIBUTE));
    }
}

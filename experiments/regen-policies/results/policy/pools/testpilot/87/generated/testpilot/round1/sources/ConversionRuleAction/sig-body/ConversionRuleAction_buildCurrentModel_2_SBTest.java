package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ConversionRuleAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // --------------------------------------------------------------------
        // Arrange – first scenario: both converterClass and class attributes present
        // --------------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();

        // mock interpretation context – not used by the method but required by signature
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        AttributesImpl attrsBoth = new AttributesImpl();
        attrsBoth.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE,
                "CDATA", "myWord");
        attrsBoth.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE,
                "CDATA", "com.example.FirstConverter");
        attrsBoth.addAttribute("", "", ConversionRuleAction.CLASS_ATTRIBUTE,
                "CDATA", "com.example.SecondConverter");

        // --------------------------------------------------------------------
        // Act – invoke the protected method (accessible because test is in same package)
        // --------------------------------------------------------------------
        Model modelBoth = action.buildCurrentModel(ctx, "conversionRule", attrsBoth);

        // --------------------------------------------------------------------
        // Assert – CLASS_ATTRIBUTE overrides CONVERTER_CLASS_ATTRIBUTE
        // --------------------------------------------------------------------
        assertTrue("Returned model should be a ConversionRuleModel", modelBoth instanceof ConversionRuleModel);
        ConversionRuleModel crmBoth = (ConversionRuleModel) modelBoth;
        assertEquals("Conversion word must be set from attribute", "myWord", crmBoth.getConversionWord());
        assertEquals("Class name must be taken from CLASS_ATTRIBUTE, overriding CONVERTER_CLASS_ATTRIBUTE",
                "com.example.SecondConverter", crmBoth.getClassName());

        // --------------------------------------------------------------------
        // Arrange – second scenario: only converterClass attribute present
        // --------------------------------------------------------------------
        AttributesImpl attrsOnlyConverter = new AttributesImpl();
        attrsOnlyConverter.addAttribute("", "", ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE,
                "CDATA", "otherWord");
        attrsOnlyConverter.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE,
                "CDATA", "com.example.OnlyConverter");
        // No CLASS_ATTRIBUTE this time

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        Model modelOnly = action.buildCurrentModel(ctx, "conversionRule", attrsOnlyConverter);

        // --------------------------------------------------------------------
        // Assert – class name comes from CONVERTER_CLASS_ATTRIBUTE when CLASS_ATTRIBUTE is absent
        // --------------------------------------------------------------------
        assertTrue("Returned model should be a ConversionRuleModel", modelOnly instanceof ConversionRuleModel);
        ConversionRuleModel crmOnly = (ConversionRuleModel) modelOnly;
        assertEquals("Conversion word must be set from attribute", "otherWord", crmOnly.getConversionWord());
        assertEquals("Class name must be taken from CONVERTER_CLASS_ATTRIBUTE when CLASS_ATTRIBUTE is missing",
                "com.example.OnlyConverter", crmOnly.getClassName());
    }
}

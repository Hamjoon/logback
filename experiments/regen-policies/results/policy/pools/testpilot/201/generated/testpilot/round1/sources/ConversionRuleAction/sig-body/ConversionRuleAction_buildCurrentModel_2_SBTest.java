package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConversionRuleAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // --------------------------------------------------------------------
        // Scenario 1 – both converterClass and class attributes are present.
        // The "class" attribute must override the "converterClass" attribute.
        // --------------------------------------------------------------------
        Attributes attrs1 = Mockito.mock(Attributes.class);
        Mockito.when(attrs1.getValue(ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE))
               .thenReturn("myWord");
        Mockito.when(attrs1.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE))
               .thenReturn("com.example.MyConverter");
        Mockito.when(attrs1.getValue(ConversionRuleAction.CLASS_ATTRIBUTE))
               .thenReturn("com.example.OverrideConverter");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        ConversionRuleAction action = new ConversionRuleAction();

        Model model1 = action.buildCurrentModel(ctx, "elem", attrs1);
        assertTrue("Returned model should be a ConversionRuleModel", model1 instanceof ConversionRuleModel);
        ConversionRuleModel crm1 = (ConversionRuleModel) model1;

        assertThat(crm1.getConversionWord(), is("myWord"));
        // class attribute overrides converterClass attribute
        assertThat(crm1.getClassName(), is("com.example.OverrideConverter"));

        // --------------------------------------------------------------------
        // Scenario 2 – only converterClass attribute is present (class attribute absent).
        // The className should be taken from converterClass.
        // --------------------------------------------------------------------
        Attributes attrs2 = Mockito.mock(Attributes.class);
        Mockito.when(attrs2.getValue(ConversionRuleAction.CONVERSION_WORD_ATTRIBUTE))
               .thenReturn("anotherWord");
        Mockito.when(attrs2.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE))
               .thenReturn("com.example.OnlyConverter");
        // class attribute returns null to simulate its absence
        Mockito.when(attrs2.getValue(ConversionRuleAction.CLASS_ATTRIBUTE))
               .thenReturn(null);

        Model model2 = action.buildCurrentModel(ctx, "elem", attrs2);
        assertTrue(model2 instanceof ConversionRuleModel);
        ConversionRuleModel crm2 = (ConversionRuleModel) model2;

        assertThat(crm2.getConversionWord(), is("anotherWord"));
        // without a class attribute the converterClass value is used
        assertThat(crm2.getClassName(), is("com.example.OnlyConverter"));
    }
}

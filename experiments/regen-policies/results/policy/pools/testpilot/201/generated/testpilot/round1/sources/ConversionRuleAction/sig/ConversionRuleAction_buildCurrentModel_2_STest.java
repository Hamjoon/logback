package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ConversionRuleAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // -------------------------------------------------
        // 1. Happy path – both required attributes are present
        // -------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("foo");
        Mockito.when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.FooConverter");

        // expose the protected method via an anonymous subclass
        ConversionRuleAction action = new ConversionRuleAction() {
            public Model invoke(SaxEventInterpretationContext ic, String name, Attributes a) {
                return super.buildCurrentModel(ic, name, a);
            }
        };

        Model model = action.invoke(ctx, "conversionRule", attrs);
        assertNotNull("Model should not be null when required attributes are supplied", model);
        assertTrue("Model should be an instance of ConversionRuleModel", model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("Conversion word should be set correctly", "foo", crModel.getConversionWord());
        assertEquals("Converter class should be set correctly", "com.example.FooConverter", crModel.getConverterClass());

        // -------------------------------------------------
        // 2. Error path – missing conversionWord attribute
        // -------------------------------------------------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrsMissing.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.FooConverter");

        Model nullModel = action.invoke(ctx, "conversionRule", attrsMissing);
        assertNull("Model should be null when a required attribute is missing", nullModel);
    }
}

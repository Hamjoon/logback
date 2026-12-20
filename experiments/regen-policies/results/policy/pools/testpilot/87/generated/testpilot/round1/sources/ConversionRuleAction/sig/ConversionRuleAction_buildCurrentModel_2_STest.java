package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConversionRuleAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // ---------- happy path ----------
        // mock Attributes with both required attributes present
        Attributes okAttrs = Mockito.mock(Attributes.class);
        Mockito.when(okAttrs.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        Mockito.when(okAttrs.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.MyConverter");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        ConversionRuleAction action = new ConversionRuleAction();

        // access the protected method via reflection
        Method buildMethod = ConversionRuleAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildMethod.setAccessible(true);

        Object modelObj = buildMethod.invoke(action, ctx, "conversionRule", okAttrs);
        assertNotNull("Model should not be null when all attributes are supplied", modelObj);
        assertThat(modelObj, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel model = (ConversionRuleModel) modelObj;
        assertEquals("myWord", model.getConversionWord());
        assertEquals("com.example.MyConverter", model.getConverterClass());

        // ---------- error path ----------
        // mock Attributes missing the conversionWord attribute
        Attributes badAttrs = Mockito.mock(Attributes.class);
        Mockito.when(badAttrs.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        Mockito.when(badAttrs.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.MyConverter");

        Object nullModel = buildMethod.invoke(action, ctx, "conversionRule", badAttrs);
        assertNull("Model should be null when required attributes are missing", nullModel);
    }
}

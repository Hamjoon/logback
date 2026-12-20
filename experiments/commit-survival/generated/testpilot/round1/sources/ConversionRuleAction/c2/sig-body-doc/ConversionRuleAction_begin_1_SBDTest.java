package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() {
        // ----- Arrange -------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();
        ContextBase context = new ContextBase();
        action.setContext(context);

        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        String conversionWord = "myWord";
        String converterClass = "com.example.MyConverter";

        Mockito.when(attrs.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(conversionWord);
        Mockito.when(attrs.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(converterClass);

        // ----- Act -----------------------------------------------------------
        action.begin(ec, "conversionRule", attrs);

        // ----- Assert --------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Pattern rule registry should have been created", registry);
        assertEquals("Converter class should be registered under the conversion word",
                converterClass, registry.get(conversionWord));

        // Verify that the action did not enter an error state
        try {
            java.lang.reflect.Field inErrorField = ConversionRuleAction.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            boolean inError = (boolean) inErrorField.get(action);
            assertFalse("Action should not be in error state after successful begin()", inError);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access inError field: " + e.getMessage());
        }
    }
}

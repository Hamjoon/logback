package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a real Context so we can inspect the rule registry later
        ContextBase context = new ContextBase();

        // Action under test
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(context);

        // Mock the SaxEventInterpretationContext – we only need it to verify that
        // no error is reported to it.
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes that carry the conversionWord and converterClass
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        Mockito.when(attrs.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.package.MyConverter");

        // ----- Act -----------------------------------------------------------
        action.begin(ec, "conversionRule", attrs);

        // ----- Assert --------------------------------------------------------
        // 1. The rule registry map must have been created and contain the entry
        @SuppressWarnings("unchecked")
        Map<String, String> ruleRegistry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Pattern rule registry should have been created", ruleRegistry);
        assertEquals("my.package.MyConverter", ruleRegistry.get("myWord"));

        // 2. The action must not be in error state
        // The 'inError' field lives in a superclass (ContextAwareBase), so we
        // walk the class hierarchy until we find it.
        Field inErrorField = null;
        Class<?> clazz = action.getClass();
        while (clazz != null) {
            try {
                inErrorField = clazz.getDeclaredField("inError");
                break;
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Could not locate 'inError' field in the action hierarchy", inErrorField);
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(action);
        assertFalse("Action should not be in error state after successful registration", inError);

        // 3. No error should have been reported to the interpretation context
        Mockito.verify(ec, Mockito.never()).addError(Mockito.anyString());
    }
}

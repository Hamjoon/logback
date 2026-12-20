package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock the InterpretationContext
        InterpretationContext icSuccess = mock(InterpretationContext.class);

        // Create the action and inject the required fields via reflection
        ConversionRuleAction actionSuccess = new ConversionRuleAction();

        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(actionSuccess, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(actionSuccess, "my.package.MyConverter");

        // Invoke the method under test
        actionSuccess.end(icSuccess, "conversionRule");

        // Verify that the InterpretationContext received the rule registration
        verify(icSuccess, times(1)).addInstanceRule("myWord", "my.package.MyConverter");

        // ---------- FAILURE CASE (missing conversionWord) ----------
        InterpretationContext icFail = mock(InterpretationContext.class);

        ConversionRuleAction actionFail = new ConversionRuleAction();

        // Only set converterClass, leave conversionWord null
        Field converterClassFieldFail = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassFieldFail.setAccessible(true);
        converterClassFieldFail.set(actionFail, "my.package.MyConverter");

        // Invoke end – should *not* register a rule
        actionFail.end(icFail, "conversionRule");

        // Verify that addInstanceRule was never called for the failure case
        verify(icFail, never()).addInstanceRule(anyString(), anyString());
    }
}

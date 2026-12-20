package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_finish_3_SBTest {

    @Test
    public void testFinish() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful registration of a conversion rule
        // -----------------------------------------------------------------
        // Mock the SaxEventInterpretationContext and its nested InterpretationContext
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        when(ec.getInterpretationContext()).thenReturn(ic);

        // Create a real instance of the action and inject the required fields via reflection
        ConversionRuleAction action = new ConversionRuleAction();
        setField(action, "conversionWord", "myWord");
        setField(action, "converterClass", "com.example.MyConverter");

        // Invoke the method under test
        action.finish(ec);

        // Verify that the rule was added to the InterpretationContext
        verify(ic, times(1)).addInstanceRule("myWord", "com.example.MyConverter");

        // -----------------------------------------------------------------
        // 2. Error handling when required attributes are missing
        // -----------------------------------------------------------------
        // Use a spy to capture calls to protected addError(String) method
        ConversionRuleAction spyAction = Mockito.spy(new ConversionRuleAction());

        // Case A: missing conversionWord
        setField(spyAction, "conversionWord", null);
        setField(spyAction, "converterClass", "com.example.MyConverter");
        spyAction.finish(ec);
        verify(spyAction, times(1)).addError(Mockito.contains("conversionWord"));
        // Reset interactions for the next case
        reset(spyAction);

        // Case B: missing converterClass
        setField(spyAction, "conversionWord", "myWord");
        setField(spyAction, "converterClass", null);
        spyAction.finish(ec);
        verify(spyAction, times(1)).addError(Mockito.contains("converterClass"));
    }

    /**
     * Helper that sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}

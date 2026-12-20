package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_finish_3_SBTest {

    @Test
    public void testFinish() throws Exception {
        // Arrange: create the action and inject the required fields via reflection
        ConversionRuleAction action = new ConversionRuleAction();

        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "foo");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(action, "com.example.FooConverter");

        // Mock the SaxEventInterpretationContext hierarchy
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);

        when(saxEc.getInterpretationContext()).thenReturn(ic);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // Act: invoke the method under test
        action.finish(saxEc);

        // Assert: verify that the conversion rule was registered exactly once
        verify(ruleStore, times(1)).addConversionRule("foo", "com.example.FooConverter");
        // No other interactions should have occurred
        verifyNoMoreInteractions(ruleStore, ic, saxEc);
    }
}

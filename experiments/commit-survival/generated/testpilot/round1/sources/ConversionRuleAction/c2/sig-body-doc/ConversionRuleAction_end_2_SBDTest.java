package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConversionRuleAction_end_2_SBDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SaxEventInterpretationContext and its nested InterpretationContext
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext mockIc = Mockito.mock(InterpretationContext.class);
        Mockito.when(mockEc.getInterpretationContext()).thenReturn(mockIc);

        // Create the action instance
        ConversionRuleAction action = new ConversionRuleAction();

        // Use reflection to set the protected fields that would normally be filled by begin()
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(action, "com.example.MyConverter");

        // ----- act -----------------------------------------------------------
        action.end(mockEc, "conversionRule");

        // ----- assert --------------------------------------------------------
        // Verify that the InterpretationContext received the expected rule registration
        Mockito.verify(mockIc, Mockito.times(1))
                .addInstanceRule("myWord", "com.example.MyConverter");
    }
}

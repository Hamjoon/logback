package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the action instance
        ConversionRuleAction action = new ConversionRuleAction();

        // Use reflection to set the private fields that begin() would normally set
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        // java.lang.Object has a public no‑arg constructor, suitable for the test
        converterClassField.set(action, "java.lang.Object");

        // Mock the SaxEventInterpretationContext and its nested InterpretationContext
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // Act ----------------------------------------------------------------
        action.end(saxEc, "anyElementName");

        // Assert -------------------------------------------------------------
        // Verify that the InterpretationContext received the expected registration
        verify(ic, times(1)).addInstanceConverter("myWord", Object.class);
        // No error should have been added to the action (inError flag stays false)
        // The test passes if the above verification succeeds.
    }
}

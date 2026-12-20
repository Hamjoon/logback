package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_STest {

    @Test
    public void testEnd() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a ConversionRuleAction instance with valid internal state
        // --------------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();

        // The fields are package‑private in the original source; we set them via reflection.
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(action, "java.lang.String");

        // --------------------------------------------------------------------
        // 2. Mock the SaxEventInterpretationContext and its InterpretationContext
        // --------------------------------------------------------------------
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // --------------------------------------------------------------------
        // 3. Call end() – the valid case
        // --------------------------------------------------------------------
        action.end(saxEc, "conversionRule");

        // Verify that the InterpretationContext received the expected registration call.
        verify(ic, times(1)).addInstanceConverter("myWord", String.class);

        // --------------------------------------------------------------------
        // 4. Call end() again with an empty conversionWord – nothing should be registered
        // --------------------------------------------------------------------
        reset(ic); // clear previous interactions

        // Set an empty conversionWord while keeping a valid converterClass.
        conversionWordField.set(action, "");
        converterClassField.set(action, "java.lang.String");

        action.end(saxEc, "conversionRule");

        // No interaction with the InterpretationContext should have occurred.
        verifyNoInteractions(ic);
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.BiConsumer;

import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConversionRuleAction#finish(SaxEventInterpretationContext)}.
 */
public class ConversionRuleAction_finish_3_STest {

    @Test
    public void testFinish() throws Exception {
        // -----------------------------------------------------------------
        // Helper to inject private fields (conversionWord, converterClass)
        // -----------------------------------------------------------------
        BiConsumer<ConversionRuleAction, String[]> injector = (action, values) -> {
            try {
                Field wordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
                wordField.setAccessible(true);
                wordField.set(action, values[0]);

                Field classField = ConversionRuleAction.class.getDeclaredField("converterClass");
                classField.setAccessible(true);
                classField.set(action, values[1]);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------
        // Mock the SaxEventInterpretationContext and its underlying
        // InterpretationContext (the object that actually stores rules)
        // --------------------------------------------------------------
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // --------------------------------------------------------------
        // 1) Both conversionWord and converterClass are present → rule added
        // --------------------------------------------------------------
        ConversionRuleAction actionBoth = new ConversionRuleAction();
        injector.accept(actionBoth, new String[]{"myWord", "my.package.MyConverter"});
        actionBoth.finish(saxEc);
        verify(ic, times(1)).addInstanceRule("myWord", "my.package.MyConverter");

        // --------------------------------------------------------------
        // 2) conversionWord missing → no rule added
        // --------------------------------------------------------------
        reset(ic); // clear previous interactions
        ConversionRuleAction actionNoWord = new ConversionRuleAction();
        injector.accept(actionNoWord, new String[]{null, "my.package.MyConverter"});
        actionNoWord.finish(saxEc);
        verify(ic, never()).addInstanceRule(anyString(), anyString());

        // --------------------------------------------------------------
        // 3) converterClass missing → no rule added
        // --------------------------------------------------------------
        reset(ic);
        ConversionRuleAction actionNoClass = new ConversionRuleAction();
        injector.accept(actionNoClass, new String[]{"myWord", null});
        actionNoClass.finish(saxEc);
        verify(ic, never()).addInstanceRule(anyString(), anyString());
    }
}

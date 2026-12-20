package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_STest {

    /**
     * Verifies that {@link ConversionRuleAction#end(SaxEventInterpretationContext, String)}
     * registers the conversion rule with the {@link InterpretationContext} when both
     * required attributes are present.
     */
    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy converter class – must extend the Logback Converter base class
        class DummyConverter extends Converter<Object> {
            @Override
            protected String convert(Object event) {
                return "dummy";
            }
        }

        // create the action instance
        ConversionRuleAction action = new ConversionRuleAction();

        // inject the private fields that the begin() method would normally set
        Field wordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        wordField.setAccessible(true);
        wordField.set(action, "myWord");

        Field classField = ConversionRuleAction.class.getDeclaredField("converterClass");
        classField.setAccessible(true);
        classField.set(action, DummyConverter.class.getName());

        // mock the SaxEventInterpretationContext and its nested InterpretationContext
        SaxEventInterpretationContext saxCtx = mock(SaxEventInterpretationContext.class);
        InterpretationContext intCtx = mock(InterpretationContext.class);
        when(saxCtx.getInterpretationContext()).thenReturn(intCtx);

        // ----- act -----------------------------------------------------------
        action.end(saxCtx, "conversionRule");

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to addInstanceConverter
        ArgumentCaptor<String> wordCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Class> classCaptor = ArgumentCaptor.forClass(Class.class);
        verify(intCtx, times(1)).addInstanceConverter(wordCaptor.capture(), classCaptor.capture());

        assertThat(wordCaptor.getValue(), is("myWord"));
        assertThat(classCaptor.getValue(), sameInstance((Class<?>) DummyConverter.class));
    }
}

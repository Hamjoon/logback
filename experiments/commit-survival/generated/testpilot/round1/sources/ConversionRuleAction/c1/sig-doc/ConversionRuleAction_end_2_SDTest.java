package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_SDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the Context that will receive the registration
        Context mockContext = mock(Context.class);

        // Mock the SaxEventInterpretationContext to return the mocked Context
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        when(mockEc.getContext()).thenReturn(mockContext);

        // Create the action instance
        ConversionRuleAction action = new ConversionRuleAction();

        // Use reflection to set the private fields that the end() method relies on
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        // Use a class that is guaranteed to exist
        converterClassField.set(action, "java.lang.String");

        // ----- act -----------------------------------------------------------
        action.end(mockEc, "conversionRule");

        // ----- assert --------------------------------------------------------
        // Capture the arguments passed to Context.putObject
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockContext, times(1)).putObject(keyCaptor.capture(), valueCaptor.capture());

        assertThat(keyCaptor.getValue(), is("myWord"));
        assertThat(valueCaptor.getValue(), is((Object) String.class));
    }
}

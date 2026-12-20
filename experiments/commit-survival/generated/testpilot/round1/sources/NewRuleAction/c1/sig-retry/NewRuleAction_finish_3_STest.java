package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.InstanceRule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_finish_3_STest {

    @Test
    public void testFinish() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a NewRuleAction with the required internal state
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // pattern and actionClass are private fields set by begin(...).  We set them
        // via reflection to avoid having to construct a full Attributes object.
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String pattern = "my.pattern";
        patternField.set(action, pattern);

        java.lang.reflect.Field actionClassField = NewRuleAction.class.getDeclaredField("actionClass");
        actionClassField.setAccessible(true);
        // Use a real Action implementation that exists in Logback – NopAction.
        String actionClass = NopAction.class.getName();
        actionClassField.set(action, actionClass);

        // -----------------------------------------------------------------
        // Arrange – mock the InterpretationContext and its interpreter
        // -----------------------------------------------------------------
        InterpretationContext ic = mock(InterpretationContext.class);
        JoranInterpreter interpreter = mock(JoranInterpreter.class);
        when(ic.getJoranInterpreter()).thenReturn(interpreter);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        action.finish(ic);

        // -----------------------------------------------------------------
        // Assert – verify that an InstanceRule with the expected data was added
        // -----------------------------------------------------------------
        ArgumentCaptor<InstanceRule> captor = ArgumentCaptor.forClass(InstanceRule.class);
        verify(interpreter, times(1)).addInstanceRule(captor.capture());

        InstanceRule capturedRule = captor.getValue();
        assertNotNull("InstanceRule should not be null", capturedRule);

        // The InstanceRule API provides getters for pattern and action class name.
        // If they are not present we fall back to reflection.
        String capturedPattern;
        String capturedActionClass;
        try {
            capturedPattern = (String) InstanceRule.class
                    .getMethod("getPattern")
                    .invoke(capturedRule);
            capturedActionClass = (String) InstanceRule.class
                    .getMethod("getActionClassName")
                    .invoke(capturedRule);
        } catch (NoSuchMethodException nsme) {
            // Fallback – access the private fields directly
            java.lang.reflect.Field pField = InstanceRule.class.getDeclaredField("pattern");
            pField.setAccessible(true);
            capturedPattern = (String) pField.get(capturedRule);

            java.lang.reflect.Field aField = InstanceRule.class.getDeclaredField("actionClassName");
            aField.setAccessible(true);
            capturedActionClass = (String) aField.get(capturedRule);
        }

        assertThat(capturedPattern, is(pattern));
        assertThat(capturedActionClass, is(actionClass));
    }
}

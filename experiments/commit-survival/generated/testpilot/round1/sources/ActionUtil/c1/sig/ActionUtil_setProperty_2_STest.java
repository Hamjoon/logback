package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, Scope)}.
 */
public class ActionUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // --------------------------------------------------------------------
        // Arrange – create mocks for ModelInterpretationContext and its
        // InterpretationContext.
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(mic.getInterpretationContext()).thenReturn(ic);

        // --------------------------------------------------------------------
        // Act & Assert – LOCAL scope: should add an instance variable.
        // --------------------------------------------------------------------
        ActionUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);
        Mockito.verify(ic).addInstanceVariable("localKey", "localValue");

        // --------------------------------------------------------------------
        // Act & Assert – CONTEXT scope: should add a substitution property.
        // --------------------------------------------------------------------
        ActionUtil.setProperty(mic, "contextKey", "contextValue", Scope.CONTEXT);
        Mockito.verify(ic).addSubstitutionProperty("contextKey", "contextValue");

        // --------------------------------------------------------------------
        // Act & Assert – SYSTEM scope: should set a system property.
        // --------------------------------------------------------------------
        String sysKey = "sys.test.key";
        String sysValue = "sysValue";

        // Ensure a clean state before the call.
        System.clearProperty(sysKey);
        assertNull(System.getProperty(sysKey));

        ActionUtil.setProperty(mic, sysKey, sysValue, Scope.SYSTEM);
        assertEquals(sysValue, System.getProperty(sysKey));

        // Clean up after the test.
        System.clearProperty(sysKey);
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ActionUtil#setProperty(ModelInterpretationContext, String, String, ActionUtil.Scope)}.
 */
public class ActionUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        final String key = "testKey";
        final String value = "testValue";

        // --------------------------------------------------------------------
        // Prepare a mock ModelInterpretationContext and a mock Context
        // --------------------------------------------------------------------
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(mockContext);

        // --------------------------------------------------------------------
        // 1) LOCAL scope – should delegate to ic.addSubstitutionProperty(...)
        // --------------------------------------------------------------------
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.LOCAL);
        Mockito.verify(ic).addSubstitutionProperty(key, value);

        // --------------------------------------------------------------------
        // 2) CONTEXT scope – should delegate to ic.getContext().putProperty(...)
        // --------------------------------------------------------------------
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.CONTEXT);
        Mockito.verify(mockContext).putProperty(key, value);

        // --------------------------------------------------------------------
        // 3) SYSTEM scope – should set a real system property via OptionHelper
        // --------------------------------------------------------------------
        // Ensure the property is not present before the call
        System.clearProperty(key);
        assertNull(System.getProperty(key));

        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.SYSTEM);
        assertEquals(value, System.getProperty(key));

        // Clean up the system property to avoid side‑effects for other tests
        System.clearProperty(key);
    }
}

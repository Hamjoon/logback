package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.spi.InterpretationContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelUtil_setProperty_2_SDTest {

    @Test
    public void testSetProperty() {
        // -----------------------------------------------------------------
        // Mock the objects that ModelUtil#setProperty interacts with.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        InterpretationContextBase ic = mock(InterpretationContextBase.class);
        ch.qos.logback.core.Context ctx = mock(ch.qos.logback.core.Context.class);

        // -----------------------------------------------------------------
        // Stub the navigation chain used by ModelUtil#setProperty.
        // -----------------------------------------------------------------
        when(mic.getInterpretationContext()).thenReturn(ic);
        when(ic.getContext()).thenReturn(ctx);

        // -----------------------------------------------------------------
        // ---------- LOCAL scope ----------
        // -----------------------------------------------------------------
        ModelUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);
        // LOCAL should add a substitution property to the InterpretationContext
        verify(ic, times(1)).addSubstitutionProperty("localKey", "localValue");
        // No interaction with the Context for LOCAL scope
        verify(ctx, never()).putProperty(anyString(), anyString());

        // Reset interactions before the next scenario
        reset(ic, ctx);

        // -----------------------------------------------------------------
        // ---------- CONTEXT scope ----------
        // -----------------------------------------------------------------
        ModelUtil.setProperty(mic, "ctxKey", "ctxValue", Scope.CONTEXT);
        // CONTEXT should put the property into the underlying Context
        verify(ctx, times(1)).putProperty("ctxKey", "ctxValue");
        // No substitution property should be added for CONTEXT scope
        verify(ic, never()).addSubstitutionProperty(anyString(), anyString());

        // Reset interactions before the next scenario
        reset(ic, ctx);

        // -----------------------------------------------------------------
        // ---------- SYSTEM scope ----------
        // -----------------------------------------------------------------
        String sysKey = "modelUtil.test.system.key";
        String sysValue = "systemValue";

        // Ensure the key is not present before the test
        System.clearProperty(sysKey);
        assertNull(System.getProperty(sysKey));

        ModelUtil.setProperty(mic, sysKey, sysValue, Scope.SYSTEM);

        // Verify that the system property has been set
        assertEquals(sysValue, System.getProperty(sysKey));

        // Clean up
        System.clearProperty(sysKey);
    }
}

package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelUtil_setProperties_3_SBTest {

    @Test
    public void testSetProperties() {
        // common test data
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        // -----------------------------------------------------------------
        // LOCAL scope – should delegate to ic.addSubstitutionProperties(...)
        // -----------------------------------------------------------------
        ModelInterpretationContext micLocal = mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(micLocal, props, Scope.LOCAL);
        verify(micLocal, times(1)).addSubstitutionProperties(props);
        verifyNoMoreInteractions(micLocal);

        // -----------------------------------------------------------------
        // CONTEXT scope – should add each property to the Context via ContextUtil
        // -----------------------------------------------------------------
        ModelInterpretationContext micContext = mock(ModelInterpretationContext.class);
        ch.qos.logback.core.Context mockContext = mock(ch.qos.logback.core.Context.class);
        when(micContext.getContext()).thenReturn(mockContext);

        ModelUtil.setProperties(micContext, props, Scope.CONTEXT);

        // ContextUtil adds each property via Context.putProperty(key, value)
        verify(mockContext, times(1)).putProperty("key1", "value1");
        verify(mockContext, times(1)).putProperty("key2", "value2");
        verifyNoMoreInteractions(mockContext);
        verifyNoMoreInteractions(micContext);

        // -----------------------------------------------------------------
        // SYSTEM scope – should set system properties via OptionHelper
        // -----------------------------------------------------------------
        String sysKey = "modelutil.test.system.prop";
        String sysValue = "systemValue";

        // Ensure a clean state before the test
        String originalValue = System.getProperty(sysKey);
        System.clearProperty(sysKey);

        Properties sysProps = new Properties();
        sysProps.setProperty(sysKey, sysValue);

        ModelInterpretationContext micSystem = mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(micSystem, sysProps, Scope.SYSTEM);

        // Verify the system property was set
        assertEquals(sysValue, System.getProperty(sysKey));

        // Clean up – restore original value (if any)
        if (originalValue != null) {
            System.setProperty(sysKey, originalValue);
        } else {
            System.clearProperty(sysKey);
        }

        // No interaction with the ModelInterpretationContext for SYSTEM scope
        verifyZeroInteractions(micSystem);
    }
}

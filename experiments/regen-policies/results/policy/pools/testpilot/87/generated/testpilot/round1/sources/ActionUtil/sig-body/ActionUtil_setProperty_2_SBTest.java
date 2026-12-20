package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ActionUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        // ---------- LOCAL scope ----------
        ContextAwarePropertyContainer localContainer = mock(ContextAwarePropertyContainer.class);
        ActionUtil.setProperty(localContainer, "localKey", "localValue", ActionUtil.Scope.LOCAL);
        verify(localContainer, times(1)).addSubstitutionProperty("localKey", "localValue");

        // ---------- CONTEXT scope ----------
        ContextAwarePropertyContainer contextContainer = mock(ContextAwarePropertyContainer.class);
        Context mockContext = mock(Context.class);
        when(contextContainer.getContext()).thenReturn(mockContext);
        ActionUtil.setProperty(contextContainer, "ctxKey", "ctxValue", ActionUtil.Scope.CONTEXT);
        verify(mockContext, times(1)).putProperty("ctxKey", "ctxValue");

        // ---------- SYSTEM scope ----------
        String sysKey = "sys.test.key";
        String sysValue = "sysTestValue";

        // Ensure a clean state before the test
        System.clearProperty(sysKey);
        assertNull(System.getProperty(sysKey));

        ContextAwarePropertyContainer systemContainer = mock(ContextAwarePropertyContainer.class);
        ActionUtil.setProperty(systemContainer, sysKey, sysValue, ActionUtil.Scope.SYSTEM);

        // Verify that the system property was set
        assertThat(System.getProperty(sysKey), Matchers.is(sysValue));

        // Clean up
        System.clearProperty(sysKey);
    }
}

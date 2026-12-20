package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ActionUtil#setProperty(ContextAwarePropertyContainer, String, String, ActionUtil.Scope)}.
 */
public class ActionUtil_setProperty_2_SBTest {

    @Test
    public void testSetProperty() {
        // ---------- LOCAL scope ----------
        ContextAwarePropertyContainer localContainer = Mockito.mock(ContextAwarePropertyContainer.class);
        ActionUtil.setProperty(localContainer, "localKey", "localValue", ActionUtil.Scope.LOCAL);
        Mockito.verify(localContainer, Mockito.times(1))
                .addSubstitutionProperty("localKey", "localValue");

        // ---------- CONTEXT scope ----------
        ContextAwarePropertyContainer contextContainer = Mockito.mock(ContextAwarePropertyContainer.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(contextContainer.getContext()).thenReturn(mockContext);
        ActionUtil.setProperty(contextContainer, "ctxKey", "ctxValue", ActionUtil.Scope.CONTEXT);
        Mockito.verify(mockContext, Mockito.times(1)).putProperty("ctxKey", "ctxValue");

        // ---------- SYSTEM scope ----------
        String sysKey = "test.system.property." + System.nanoTime();
        String sysValue = "systemValue";
        // Ensure the property is not set before the test
        System.clearProperty(sysKey);
        try {
            // Use a dummy container – the actual container is irrelevant for SYSTEM scope
            ContextAwarePropertyContainer sysContainer = Mockito.mock(ContextAwarePropertyContainer.class);
            ActionUtil.setProperty(sysContainer, sysKey, sysValue, ActionUtil.Scope.SYSTEM);
            // Verify that the system property was set
            assertThat(System.getProperty(sysKey), is(sysValue));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(sysKey);
        }
    }
}

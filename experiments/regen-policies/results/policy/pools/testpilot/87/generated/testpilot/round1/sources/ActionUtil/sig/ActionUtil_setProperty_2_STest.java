// Use this package and copy the imports your test needs.
package ch.qos.logback.core.joran.action;

// ch.qos.logback.core.joran.action.ActionUtil
// static public void setProperty(ContextAwarePropertyContainer ic, String key, String value, Scope scope)
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ActionUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // Arrange: mock the container and its context
        ContextAwarePropertyContainer ic = Mockito.mock(ContextAwarePropertyContainer.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(context);

        // ---- LOCAL scope ----------------------------------------------------
        ActionUtil.setProperty(ic, "localKey", "localValue", ActionUtil.Scope.LOCAL);
        Mockito.verify(ic).addProperty("localKey", "localValue");

        // ---- CONTEXT scope -------------------------------------------------
        ActionUtil.setProperty(ic, "ctxKey", "ctxValue", ActionUtil.Scope.CONTEXT);
        Mockito.verify(context).putProperty("ctxKey", "ctxValue");

        // ---- SYSTEM scope --------------------------------------------------
        String sysKey = "test.sys.key." + System.nanoTime();
        String sysValue = "sysValue";
        // make sure the key is not present before the call
        System.clearProperty(sysKey);
        ActionUtil.setProperty(ic, sysKey, sysValue, ActionUtil.Scope.SYSTEM);
        assertThat(System.getProperty(sysKey), Matchers.is(sysValue));
        // clean up after ourselves
        System.clearProperty(sysKey);

        // Verify that no error was reported during the calls
        Mockito.verify(ic, Mockito.never()).addError(Mockito.anyString());
    }
}

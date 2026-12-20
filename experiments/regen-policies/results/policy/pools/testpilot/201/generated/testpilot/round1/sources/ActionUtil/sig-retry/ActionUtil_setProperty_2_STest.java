package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ActionUtil_setProperty_2_STest {

    @Test
    public void testSetProperty() {
        // -------------------------------------------------
        // Arrange – mock a ContextAwarePropertyContainer and its Context
        // -------------------------------------------------
        // Use a mock of ContextAwareBase because the interface
        // ContextAwarePropertyContainer does not declare addInstanceVariable().
        ContextAwarePropertyContainer ic = Mockito.mock(ContextAwareBase.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(context);

        // -------------------------------------------------
        // Act & Assert – LOCAL scope should add an instance variable
        // -------------------------------------------------
        ActionUtil.setProperty(ic, "localKey", "localValue", ActionUtil.Scope.LOCAL);

        // verify that the instance variable was added
        Mockito.verify(ic).addInstanceVariable("localKey", "localValue");
        // verify that nothing was written to the Context
        Mockito.verifyNoInteractions(context);

        // -------------------------------------------------
        // Reset mocks for the next scenario
        // -------------------------------------------------
        Mockito.reset(ic, context);
        Mockito.when(ic.getContext()).thenReturn(context);

        // -------------------------------------------------
        // Act & Assert – CONTEXT scope should put a property into the Context
        // -------------------------------------------------
        ActionUtil.setProperty(ic, "ctxKey", "ctxValue", ActionUtil.Scope.CONTEXT);

        // verify that the container asked for its Context
        Mockito.verify(ic).getContext();
        // verify that the property was stored in the Context
        Mockito.verify(context).putProperty("ctxKey", "ctxValue");
        // ensure that no instance variable was added for CONTEXT scope
        Mockito.verify(ic, Mockito.never()).addInstanceVariable(Mockito.anyString(), Mockito.anyString());
    }
}

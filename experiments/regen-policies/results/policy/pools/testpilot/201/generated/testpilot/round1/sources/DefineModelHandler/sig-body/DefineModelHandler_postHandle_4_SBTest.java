package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Mocks & test data -------------------------------------------------
        // mock the interpretation context
        ModelInterpretationContext interpretationContext = mock(ModelInterpretationContext.class);
        // mock the underlying Context used by ActionUtil
        Context lcContext = mock(Context.class);
        when(interpretationContext.getContext()).thenReturn(lcContext);

        // mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = mock(PropertyDefiner.class,
                withSettings().extraInterfaces(LifeCycle.class));
        when(definer.getPropertyValue()).thenReturn("myValue");

        // make peekObject return the definer (the happy‑path)
        when(interpretationContext.peekObject()).thenReturn(definer);

        // mock a Model (not used by the method body)
        Model model = mock(Model.class);

        // ----- Handler under test ------------------------------------------------
        // DefineModelHandler does not expose a public constructor that sets the
        // internal fields we need, so we create an instance via reflection.
        DefineModelHandler handler = (DefineModelHandler) Class
                .forName("ch.qos.logback.core.model.processor.DefineModelHandler")
                .getDeclaredConstructor()
                .newInstance();

        // set private fields: definer, propertyName, scope, inError
        setField(handler, "definer", definer);
        setField(handler, "propertyName", "myProp");
        setField(handler, "scope", Scope.LOCAL);
        setField(handler, "inError", false);

        // ----- Execute -----------------------------------------------------------
        handler.postHandle(interpretationContext, model);

        // ----- Verify ------------------------------------------------------------
        // verify that the object was popped from the stack
        verify(interpretationContext, times(1)).popObject();

        // verify that the LifeCycle.start() method was invoked
        LifeCycle lc = (LifeCycle) definer;
        verify(lc, times(1)).start();

        // verify that the property was set in the logging context
        verify(lcContext, times(1)).putProperty("myProp", "myValue");

        // verify ordering: popObject should happen before start and before property set
        InOrder inOrder = inOrder(interpretationContext, lc, lcContext);
        inOrder.verify(interpretationContext).popObject();
        inOrder.verify(lc).start();
        inOrder.verify(lcContext).putProperty("myProp", "myValue");
    }

    // -------------------------------------------------------------------------
    // Helper to set private fields via reflection
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}

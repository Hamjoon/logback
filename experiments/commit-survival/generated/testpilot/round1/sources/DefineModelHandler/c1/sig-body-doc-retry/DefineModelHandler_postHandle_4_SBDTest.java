package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_SBDTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // a real Context that will hold the property after postHandle
        ContextBase context = new ContextBase();

        // a mock PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = Mockito.mock(PropertyDefiner.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        // stub the property value
        Mockito.when(definer.getPropertyValue()).thenReturn("myValue");
        // LifeCycle.start() should be a no‑op (default mock behaviour)

        // mock ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // the stack contains the definer we just created
        Mockito.when(mic.peekObject()).thenReturn(definer);
        // popObject does nothing
        Mockito.doNothing().when(mic).popObject();
        // the interpretation context must return the Context we created
        Mockito.when(mic.getContext()).thenReturn(context);

        // a dummy model (not used by the method under test)
        Model model = Mockito.mock(DefineModel.class);

        // instance of the handler under test – constructor requires a Context
        DefineModelHandler handler = new DefineModelHandler(context);

        // use reflection to inject the private fields that the handler relies on
        // inError = false (default), definer = our mock, propertyName = "myProp",
        // scope = ActionUtil.Scope.CONTEXT
        setField(handler, "inError", false);
        setField(handler, "definer", definer);
        setField(handler, "propertyName", "myProp");
        setField(handler, "scope", ActionUtil.Scope.CONTEXT);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- Assert --------------------------------------------------------
        // verify that the LifeCycle.start() method was invoked
        LifeCycle lc = (LifeCycle) definer;
        Mockito.verify(lc).start();

        // verify that the property was stored in the context with the correct value
        assertEquals("myValue", context.getProperty("myProp"));
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}

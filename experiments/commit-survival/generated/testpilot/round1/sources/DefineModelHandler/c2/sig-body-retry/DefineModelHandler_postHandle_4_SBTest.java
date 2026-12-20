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

public class DefineModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a real context so we can inspect the property that will be set
        ContextBase context = new ContextBase();

        // mock ModelInterpretationContext – only the methods used by postHandle are needed
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = Mockito.mock(PropertyDefiner.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        Mockito.when(definer.getPropertyValue()).thenReturn("myValue");

        // make peekObject() return the definer (as if it had been pushed earlier)
        Mockito.when(mic.peekObject()).thenReturn(definer);

        // ----- act -----------------------------------------------------------
        // DefineModelHandler now requires a Context in its constructor
        DefineModelHandler handler = new DefineModelHandler(context);
        // ContextAwareBase provides this method, but the constructor already set it;
        // calling it again does no harm.
        handler.setContext(context);

        // use reflection to inject the private fields that postHandle relies on
        setField(handler, "propertyName", "myProp");
        setField(handler, "scope", ActionUtil.Scope.CONTEXT);
        setField(handler, "definer", definer);
        setField(handler, "inError", false);

        // invoke the method under test
        handler.postHandle(mic, new DefineModel());

        // ----- assert --------------------------------------------------------
        // the property should have been stored in the context
        assertEquals("myValue", context.getProperty("myProp"));

        // LifeCycle.start() must have been called on the definer
        Mockito.verify((LifeCycle) definer).start();

        // the object must have been popped from the interpretation context stack
        Mockito.verify(mic).popObject();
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

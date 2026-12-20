package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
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

/**
 * Tests the {@link DefineModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 */
public class DefineModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = mock(PropertyDefiner.class, withSettings().extraInterfaces(LifeCycle.class));
        when(definer.getPropertyValue()).thenReturn("myValue");

        // The stack should contain the definer at the top
        when(mic.peekObject()).thenReturn(definer);

        // Mock a Model (not used by the method body)
        Model model = mock(Model.class);

        // Create a concrete handler that records info/warn messages
        DefineModelHandler handler = new DefineModelHandler() {
            String lastInfo;
            String lastWarn;

            @Override
            protected void addInfo(String msg) {
                lastInfo = msg;
            }

            @Override
            protected void addWarn(String msg) {
                lastWarn = msg;
            }
        };

        // Use reflection to set the private fields that postHandle relies on
        setField(handler, "inError", false);
        setField(handler, "definer", definer);
        setField(handler, "propertyName", "myProp");
        setField(handler, "scope", ActionUtil.Scope.CONTEXT);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- Assert --------------------------------------------------------
        // Verify that the object was popped from the stack
        verify(mic).popObject();

        // Verify that the LifeCycle.start() method was invoked
        verify((LifeCycle) definer).start();

        // Verify that the property was set in the Context (scope = CONTEXT)
        verify(context).putProperty("myProp", "myValue");

        // No warning should have been recorded
        assertNull(((DefineModelHandler) handler).lastWarn);

        // An info message should have been recorded containing the property name and value
        assertNotNull(((DefineModelHandler) handler).lastInfo);
        assertTrue(((DefineModelHandler) handler).lastInfo.contains("myProp"));
        assertTrue(((DefineModelHandler) handler).lastInfo.contains("myValue"));
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}

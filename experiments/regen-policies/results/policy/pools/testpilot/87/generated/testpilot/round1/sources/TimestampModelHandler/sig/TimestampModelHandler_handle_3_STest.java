package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Stack;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal Logback context and interpretation
        // ------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // ------------------------------------------------------------
        // Arrange – build a TimestampModel with a few attributes
        // ------------------------------------------------------------
        TimestampModel timestampModel = new TimestampModel();
        timestampModel.addAttribute("datePattern", "yyyy-MM-dd");
        timestampModel.addAttribute("timeZone", "UTC");
        timestampModel.addAttribute("key", "myTimestamp");

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        new TimestampModelHandler().handle(mic, timestampModel);

        // ------------------------------------------------------------
        // Assert – the handler must have pushed a TimestampAction onto the
        //          interpretation context's object stack and must have
        //          transferred the attributes to the action.
        // ------------------------------------------------------------
        // Obtain the object stack (public method or private field)
        Object stackObj;
        try {
            Method getObjectStack = mic.getClass().getMethod("getObjectStack");
            stackObj = getObjectStack.invoke(mic);
        } catch (NoSuchMethodException e) {
            Field stackField = mic.getClass().getDeclaredField("objectStack");
            stackField.setAccessible(true);
            stackObj = stackField.get(mic);
        }
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackObj;

        assertFalse("Object stack should not be empty after handling", stack.isEmpty());

        Object top = stack.peek();
        assertTrue("Top of the stack should be a TimestampAction", top instanceof TimestampAction);
        TimestampAction action = (TimestampAction) top;

        // Verify that the attributes have been copied onto the action.
        // The fields are private; use reflection to read them.
        Field datePatternField = TimestampAction.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        assertEquals("yyyy-MM-dd", datePatternField.get(action));

        Field timeZoneField = TimestampAction.class.getDeclaredField("timeZone");
        timeZoneField.setAccessible(true);
        assertEquals("UTC", timeZoneField.get(action));

        Field keyField = TimestampAction.class.getDeclaredField("key");
        keyField.setAccessible(true);
        assertEquals("myTimestamp", keyField.get(action));
    }
}

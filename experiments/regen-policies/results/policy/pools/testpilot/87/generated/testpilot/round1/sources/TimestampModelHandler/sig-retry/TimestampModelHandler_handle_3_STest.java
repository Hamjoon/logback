package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a minimal Logback context and interpretation
        // ------------------------------------------------------------
        Context context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);

        // ------------------------------------------------------------
        // Arrange – build a TimestampModel with a few attributes
        // ------------------------------------------------------------
        TimestampModel timestampModel = new TimestampModel();
        // The concrete TimestampModel class provides explicit setters for its
        // attributes (datePattern, timeZone, key).  Using the setters keeps the
        // test independent of any internal “addAttribute” implementation.
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setTimeZone("UTC");
        timestampModel.setKey("myTimestamp");

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        // TimestampModelHandler expects a Context in its constructor.
        new TimestampModelHandler(context).handle(ic, timestampModel);

        // ------------------------------------------------------------
        // Assert – the handler must have pushed a TimestampAction onto the
        //          interpretation context's object stack and must have
        //          transferred the attributes to the action.
        // ------------------------------------------------------------
        Stack<Object> stack = ic.getObjectStack();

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

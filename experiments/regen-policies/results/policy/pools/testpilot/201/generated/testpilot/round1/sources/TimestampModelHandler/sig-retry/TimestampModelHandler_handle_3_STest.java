package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link TimestampModelHandler#handle(ModelInterpretationContext, TimestampModel)}.
 *
 * The original test used non‑existent setter methods on {@link TimestampModel} and
 * instantiated {@link TimestampModelHandler} without the required {@link Context}
 * argument. This version sets the model's private fields via reflection and
 * supplies a mock {@link Context} to the handler's constructor.
 */
public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a TimestampModel and populate its fields via reflection
        TimestampModel timestampModel = new TimestampModel();
        setPrivateField(timestampModel, "pattern", "yyyy-MM-dd HH:mm:ss");
        setPrivateField(timestampModel, "timeZone", "UTC");
        setPrivateField(timestampModel, "locale", "en_US");
        setPrivateField(timestampModel, "cacheDuration", "1234"); // stored as String in the model

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // Capture the object that the handler pushes onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mic).pushObject(pushCaptor.capture());

        // ----- act -----------------------------------------------------------
        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, timestampModel);

        // ----- assert --------------------------------------------------------
        // Verify that exactly one object was pushed
        Mockito.verify(mic, Mockito.times(1)).pushObject(Mockito.any());

        // The pushed object must be a TimestampAction
        Object pushed = pushCaptor.getValue();
        assertThat(pushed, instanceOf(TimestampAction.class));
        TimestampAction action = (TimestampAction) pushed;

        // Verify that the action received the correct Context
        assertSame(context, action.getContext());

        // Verify that the action's fields were populated from the model
        assertEquals("yyyy-MM-dd HH:mm:ss", getPrivateField(action, "pattern"));
        assertEquals("UTC", getPrivateField(action, "timeZone"));
        assertEquals("en_US", getPrivateField(action, "locale"));
        // cacheDuration is stored as a long (milliseconds) after conversion
        long cacheDuration = (Long) getPrivateField(action, "cacheDuration");
        assertEquals(1234L, cacheDuration);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Utility to write a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a TimestampModel with a set of attributes
        TimestampModel timestampModel = new TimestampModel();
        timestampModel.setPattern("yyyy-MM-dd HH:mm:ss");
        timestampModel.setTimeZone("UTC");
        timestampModel.setLocale("en_US");
        timestampModel.setCacheDuration("1234");

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // Capture the object that the handler pushes onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mic).pushObject(pushCaptor.capture());

        // ----- act -----------------------------------------------------------
        TimestampModelHandler handler = new TimestampModelHandler();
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
}

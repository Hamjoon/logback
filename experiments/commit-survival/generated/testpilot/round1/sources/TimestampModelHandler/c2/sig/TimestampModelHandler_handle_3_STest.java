package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a realistic TimestampModel with a few attributes
        // ------------------------------------------------------------
        TimestampModel model = new TimestampModel();
        model.setName("myTimestamp");
        model.setPattern("yyyy-MM-dd");
        model.setTimeZone("UTC");
        model.setLocale("en_US");
        // cacheSize is stored as a String in the model (as it comes from XML)
        model.setCacheSize("10");

        // ------------------------------------------------------------
        // 2. Mock the ModelInterpretationContext that the handler expects
        // ------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // ------------------------------------------------------------
        // 3. Invoke the handler
        // ------------------------------------------------------------
        TimestampModelHandler handler = new TimestampModelHandler();
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // 4. Capture the object that the handler added to the context
        // ------------------------------------------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).addModel(captor.capture());
        Object added = captor.getValue();

        // ------------------------------------------------------------
        // 5. Verify that a TimestampAction was created and configured
        // ------------------------------------------------------------
        assertTrue("Handler should add a TimestampAction", added instanceof TimestampAction);
        TimestampAction action = (TimestampAction) added;

        // ---- verify that the Context was set on the action -----------------
        Field ctxField = TimestampAction.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object ctxInAction = ctxField.get(action);
        assertSame("Context should be set on the TimestampAction", ctx, ctxInAction);

        // ---- verify the properties that were transferred from the model -----
        // name
        Field nameField = TimestampAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myTimestamp", nameField.get(action));

        // pattern
        Field patternField = TimestampAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("yyyy-MM-dd", patternField.get(action));

        // timeZone
        Field tzField = TimestampAction.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        assertEquals("UTC", tzField.get(action));

        // locale
        Field localeField = TimestampAction.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        assertEquals("en_US", localeField.get(action));

        // cacheSize (int)
        Field cacheSizeField = TimestampAction.class.getDeclaredField("cacheSize");
        cacheSizeField.setAccessible(true);
        assertEquals(10, cacheSizeField.getInt(action));
    }
}

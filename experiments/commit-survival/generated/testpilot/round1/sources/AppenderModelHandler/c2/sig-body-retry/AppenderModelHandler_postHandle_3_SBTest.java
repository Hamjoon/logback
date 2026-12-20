package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;   // <-- correct import
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mock Context (required by AppenderModelHandler constructor)
        Context context = mock(Context.class);

        // Mock Appender (which also implements LifeCycle)
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.getName()).thenReturn("myAppender");
        // LifeCycle.start() is defined in Appender, but we verify it is called
        doNothing().when(appender).start();

        // Prepare the object map that mic will return
        Map<String, Object> objectMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // mic.peekObject() should return the same appender we pushed earlier
        when(mic.peekObject()).thenReturn(appender);
        // mic.popObject() does nothing (just verify later)
        doNothing().when(mic).popObject();

        // mic.markStartOfNamedDependee(String) does nothing (just verify later)
        doNothing().when(mic).markStartOfNamedDependee(anyString());

        // ----- Create handler and inject private fields -----------------------
        // AppenderModelHandler requires a Context in its constructor
        AppenderModelHandler handler = new AppenderModelHandler(context);

        // Use reflection to set the private fields: appender, inError, skipped
        java.lang.reflect.Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");
        appenderField.setAccessible(true);
        appenderField.set(handler, appender);

        java.lang.reflect.Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        java.lang.reflect.Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(handler, false);

        // ----- Act ------------------------------------------------------------
        // The model argument is not used inside postHandle, so we can pass null
        handler.postHandle(mic, (Model) null);

        // ----- Assert ---------------------------------------------------------
        // 1. LifeCycle.start() should have been called
        verify(appender, times(1)).start();

        // 2. mic.markStartOfNamedDependee should have been called with the appender name
        verify(mic, times(1)).markStartOfNamedDependee("myAppender");

        // 3. The appender should be stored in the appenderBag map
        assertTrue("Appender bag should contain the appender", appenderBag.containsKey("myAppender"));
        assertSame("Stored appender should be the same instance", appender, appenderBag.get("myAppender"));

        // 4. Since peekObject() returned the same appender, mic.popObject() should be invoked
        verify(mic, times(1)).popObject();

        // 5. No warning should be added (addWarn is a protected method in the handler,
        //    but it ultimately calls mic.addWarn). We verify that mic.addWarn was never called.
        verify(mic, never()).addWarn(anyString());
    }
}

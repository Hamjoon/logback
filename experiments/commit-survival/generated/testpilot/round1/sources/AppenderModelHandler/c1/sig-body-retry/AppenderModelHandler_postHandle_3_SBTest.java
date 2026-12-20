package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext (mic)
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class); // not used by postHandle

        // Mock an Appender that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class,
                withSettings().extraInterfaces(LifeCycle.class));

        // Appender name
        String appenderName = "myAppender";
        when(appender.getName()).thenReturn(appenderName);

        // peekObject should return the same appender (no warning path)
        when(mic.peekObject()).thenReturn(appender);

        // Prepare the object map with an empty appender bag
        Map<String, Object> objectMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // No‑op for other mic methods
        doNothing().when(mic).markStartOfNamedDependee(appenderName);
        doNothing().when(mic).popObject();
        doNothing().when(mic).addWarn(anyString());

        // ----- Create handler and inject fields via reflection -------------
        // AppenderModelHandler requires a Context in its constructor
        Context context = mock(Context.class);
        AppenderModelHandler handler = new AppenderModelHandler(context);

        // The fields `inError`, `skipped` and `appender` are package‑private in the
        // real Logback source. We set them reflectively for the test.
        java.lang.reflect.Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        java.lang.reflect.Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        java.lang.reflect.Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");

        inErrorField.setAccessible(true);
        skippedField.setAccessible(true);
        appenderField.setAccessible(true);

        inErrorField.setBoolean(handler, false);
        skippedField.setBoolean(handler, false);
        appenderField.set(handler, appender);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- Assert --------------------------------------------------------
        // 1. LifeCycle.start() must have been called
        verify((LifeCycle) appender, times(1)).start();

        // 2. mic.markStartOfNamedDependee must have been called with the appender name
        verify(mic, times(1)).markStartOfNamedDependee(appenderName);

        // 3. The appender must be stored in the appender bag
        assertTrue("Appender bag should contain the appender", appenderBag.containsKey(appenderName));
        assertSame("Stored appender must be the same instance", appender, appenderBag.get(appenderName));

        // 4. Since peekObject returned the same appender, mic.popObject() should be called
        verify(mic, times(1)).popObject();

        // 5. No warning should have been added
        verify(mic, never()).addWarn(anyString());
    }
}

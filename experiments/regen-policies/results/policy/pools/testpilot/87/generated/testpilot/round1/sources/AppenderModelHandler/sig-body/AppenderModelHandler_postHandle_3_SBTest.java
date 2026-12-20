package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.ModelHandlerException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // mock Appender that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class,
                withSettings().extraInterfaces(LifeCycle.class));

        // stub name
        when(appender.getName()).thenReturn("myAppender");

        // prepare the object map that mic will return
        Map<String, Object> objectMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // mic.peekObject() should return the same appender
        when(mic.peekObject()).thenReturn(appender);

        // ----- act -----------------------------------------------------------
        // create a spy of the handler so we can verify that no warning is added
        AppenderModelHandler handler = new AppenderModelHandler();
        AppenderModelHandler spyHandler = Mockito.spy(handler);

        // use reflection to set the protected fields: inError, skipped, appender
        Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");

        inErrorField.setAccessible(true);
        skippedField.setAccessible(true);
        appenderField.setAccessible(true);

        inErrorField.setBoolean(spyHandler, false);
        skippedField.setBoolean(spyHandler, false);
        appenderField.set(spyHandler, appender);

        // invoke the method under test
        spyHandler.postHandle(mic, mock(Model.class));

        // ----- assert ---------------------------------------------------------
        // 1. LifeCycle.start() must have been called
        verify((LifeCycle) appender, times(1)).start();

        // 2. mic.markStartOfNamedDependee must have been called with the appender name
        verify(mic, times(1)).markStartOfNamedDependee("myAppender");

        // 3. The appender must be stored in the APPENDER_BAG
        assertSame("Appender should be stored in the bag", appender, appenderBag.get("myAppender"));

        // 4. Since peekObject returned the same appender, mic.popObject() must be called
        verify(mic, times(1)).popObject();

        // 5. No warning should have been added
        verify(spyHandler, never()).addWarn(anyString());
    }
}

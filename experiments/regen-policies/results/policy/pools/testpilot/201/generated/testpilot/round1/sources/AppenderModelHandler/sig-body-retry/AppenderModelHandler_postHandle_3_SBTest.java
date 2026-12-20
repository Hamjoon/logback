package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Mocks & test data -------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) mock(Appender.class);
        when(mockAppender.getName()).thenReturn("myAppender");

        // ModelInterpretationContext mock
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // a generic Model (the concrete type is irrelevant for this test)
        Model dummyModel = mock(Model.class);

        // the APPENDER_BAG map that the handler will populate
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // ----- Handler preparation -----------------------------------------------
        // AppenderModelHandler requires a Context in its constructor
        Context mockContext = mock(Context.class);
        AppenderModelHandler handler = new AppenderModelHandler(mockContext);

        // inject the mock appender into the private field 'appender'
        Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");
        appenderField.setAccessible(true);
        appenderField.set(handler, mockAppender);

        // spy the handler so we can verify protected addWarn calls
        AppenderModelHandler spyHandler = Mockito.spy(handler);

        // ----- First scenario: stack top is the appender -------------------------
        when(mic.peekObject()).thenReturn(mockAppender);
        // no‑op for the other mic methods
        doNothing().when(mic).markStartOfNamedDependee(anyString());
        doNothing().when(mic).popObject();

        // invoke
        spyHandler.postHandle(mic, dummyModel);

        // verify lifecycle start
        verify(mockAppender, times(1)).start();
        // verify that the appender was registered in the bag
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        // verify mic interactions
        verify(mic, times(1)).markStartOfNamedDependee("myAppender");
        verify(mic, times(1)).popObject();
        // no warning should have been issued
        verify(spyHandler, never()).addWarn(anyString());

        // ----- Second scenario: stack top is NOT the appender --------------------
        Object otherObject = new Object();
        when(mic.peekObject()).thenReturn(otherObject);
        // reset mic interactions and re‑stub getObjectMap (reset clears previous stubs)
        reset(mic);
        when(mic.getObjectMap()).thenReturn(objectMap);
        // no‑op for the other mic methods again
        doNothing().when(mic).markStartOfNamedDependee(anyString());
        doNothing().when(mic).popObject();

        // invoke again
        spyHandler.postHandle(mic, dummyModel);

        // verify that a warning was logged
        verify(spyHandler, times(1)).addWarn(
                contains("The object at the of the stack is not the appender named [myAppender]"));
        // popObject must NOT be called in this branch
        verify(mic, never()).popObject();
    }
}

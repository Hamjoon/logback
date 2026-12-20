package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_SBTest {

    @Test
    public void testAttachRefencedAppenders() {
        // ---------- common test data ----------
        // the name used in the <appender-ref> element
        final String appenderName = "myAppender";

        // mock ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // stub substitution – in real life it may resolve variables
        when(mic.subst(appenderName)).thenReturn(appenderName);

        // create the model element that refers to the appender
        AppenderRefModel appenderRefModel = new AppenderRefModel();
        appenderRefModel.setRef(appenderName);

        // mock AppenderAttachable (e.g., Logger)
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);

        // spy the handler so we can verify protected addInfo / addError calls
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler());

        // ---------- Scenario 1: appender is present ----------
        // create a dummy appender and put it into the APPENDER_BAG map
        @SuppressWarnings("unchecked")
        Appender<Object> dummyAppender = mock(Appender.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        appenderBag.put(appenderName, dummyAppender);

        // the object map that the ModelInterpretationContext holds
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // invoke the method under test
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // verify that the appender was attached
        verify(attachable, times(1)).addAppender(dummyAppender);
        // verify that an informational message was logged
        verify(handler, times(1)).addInfo(Mockito.contains("Attaching appender named [" + appenderName + "]"));

        // ---------- Scenario 2: appender is missing ----------
        // clear the bag so the lookup fails
        appenderBag.clear();
        // reset interactions on the mocks to isolate the second scenario
        reset(attachable, handler);

        // invoke again – now the appender cannot be found
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // verify that no appender was added
        verify(attachable, never()).addAppender(any());
        // verify that an error message was logged
        verify(handler, times(1)).addError(Mockito.contains("Failed to find appender named [" + appenderName + "]"));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.containsString;
import static org.mockito.Mockito.*;
import static org.mockito.hamcrest.MockitoHamcrest.argThat;

public class AppenderRefModelHandler_attachRefencedAppenders_4_SBTest {

    @Test
    public void testAttachRefencedAppenders() {
        // ----- common test data -----
        String refName = "myAppender";

        // mock the model that holds the reference name
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn(refName);

        // mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // substitution is a no‑op for this test
        when(mic.subst(refName)).thenReturn(refName);

        // mock the attachable target
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> attachable = mock(AppenderAttachable.class);

        // mock a Context required by the handler's constructor
        Context context = mock(Context.class);

        // spy the handler to capture addInfo / addError calls
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(context));

        // ---------- Scenario 1: appender is present ----------
        // create a real appender mock and put it into the APPENDER_BAG
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        Map<String, Appender<?>> appenderBag = new HashMap<>();
        appenderBag.put(refName, (Appender<?>) appender);

        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);

        // invoke the method under test
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // verify that the appender was attached
        verify(attachable, times(1)).addAppender(appender);
        // verify that an informational message was logged
        verify(handler, times(1)).addInfo(argThat(containsString("Attaching appender named [" + refName + "]")));

        // ---------- Scenario 2: appender is missing ----------
        // reset interactions on mocks
        reset(attachable, handler);
        // create an empty appender bag
        Map<String, Appender<?>> emptyBag = new HashMap<>();
        Map<String, Object> emptyObjectMap = new HashMap<>();
        emptyObjectMap.put(JoranConstants.APPENDER_BAG, emptyBag);
        when(mic.getObjectMap()).thenReturn(emptyObjectMap);
        // re‑use the same stubbing for subst()
        when(mic.subst(refName)).thenReturn(refName);

        // invoke again
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // verify that no appender was added
        verify(attachable, never()).addAppender(any());
        // verify that an error message was logged
        verify(handler, times(1)).addError(argThat(containsString("Failed to find appender named [" + refName + "]")));
    }
}

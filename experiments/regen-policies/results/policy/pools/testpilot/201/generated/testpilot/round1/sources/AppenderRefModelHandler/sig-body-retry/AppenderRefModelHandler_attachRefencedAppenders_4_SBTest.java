package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;          // <-- corrected import
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_SBTest {

    @Test
    public void testAttachRefencedAppenders() {
        // -----------------------------------------------------------------
        // Mocks
        // -----------------------------------------------------------------
        // The context required by the handler’s constructor
        Context context = Mockito.mock(Context.class);

        // The interpretation context used by the handler method
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);

        // Model that contains the appender reference name
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);

        // The object that will receive the attached appender
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> appenderAttachable = Mockito.mock(AppenderAttachable.class);

        // A dummy appender that will be looked‑up in the bag
        @SuppressWarnings("unchecked")
        Appender<Appender<?>> appender = Mockito.mock(Appender.class);

        // -----------------------------------------------------------------
        // Common stubbing
        // -----------------------------------------------------------------
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        Mockito.when(mic.subst("myAppender")).thenReturn("myAppender");

        // Prepare the object map that holds the appender bag
        Map<String, Object> objectMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);

        // -----------------------------------------------------------------
        // Spy the handler to capture addInfo / addError calls
        // -----------------------------------------------------------------
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler(context));

        // -----------------------------------------------------------------
        // Scenario 1: appender is present – should be attached and info logged
        // -----------------------------------------------------------------
        appenderBag.put("myAppender", appender);

        handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);

        // verify that the appender was added
        Mockito.verify(appenderAttachable).addAppender(appender);

        // capture the info message
        ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(handler).addInfo(infoCaptor.capture());
        assertThat(infoCaptor.getValue(),
                allOf(containsString("Attaching appender named [myAppender]"),
                      containsString(appenderAttachable.toString())));

        // -----------------------------------------------------------------
        // Scenario 2: appender is missing – should log an error and not attach
        // -----------------------------------------------------------------
        // clear the bag and reset interactions
        appenderBag.clear();
        Mockito.reset(appenderAttachable, handler);

        handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);

        // verify that no appender was added
        Mockito.verify(appenderAttachable, Mockito.never()).addAppender(Mockito.any());

        // capture the error message
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(handler).addError(errorCaptor.capture());
        assertThat(errorCaptor.getValue(),
                containsString("Failed to find appender named [myAppender]"));
    }
}

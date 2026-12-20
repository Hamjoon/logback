package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- correct class
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_SBTest {

    @Test
    public void testAttachRefencedAppenders() {
        // ----- common test data -----
        String refName = "myAppender";

        // Mock the AppenderRefModel to return the reference name
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        when(appenderRefModel.getRef()).thenReturn(refName);

        // Mock the InterpretationContext (used by the handler)
        InterpretationContext ic = mock(InterpretationContext.class);
        // subst should return the same name (no substitution logic needed for the test)
        when(ic.subst(refName)).thenReturn(refName);

        // Prepare the appender bag map that the handler expects
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = new HashMap<>();

        // Create a mock Appender that will be stored in the bag
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        appenderBag.put(refName, mockAppender);

        // The object map that ic.getObjectMap() returns
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(ic.getObjectMap()).thenReturn(objectMap);

        // ----- scenario 1: appender is found and attached -----
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachableFound = mock(AppenderAttachable.class);

        // The handler needs a Context – we can safely mock it
        Context context = mock(Context.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        handler.attachRefencedAppenders(ic, appenderRefModel, attachableFound);

        // Verify that the appender was added to the attachable
        verify(attachableFound, times(1)).addAppender(mockAppender);

        // ----- scenario 2: appender is NOT found -----
        // Remove the appender from the bag to simulate a missing appender
        appenderBag.remove(refName);

        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachableMissing = mock(AppenderAttachable.class);

        // Re‑use the same handler and interpretation context
        handler.attachRefencedAppenders(ic, appenderRefModel, attachableMissing);

        // Verify that no appender was added when the appender is missing
        verify(attachableMissing, never()).addAppender(any());
    }
}

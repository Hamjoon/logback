package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IncludeAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // ----- Mocks & test data -------------------------------------------------
        // Attributes: provide required "file" attribute, no "optional"
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("file")).thenReturn("dummy.xml");
        when(attributes.getValue("optional")).thenReturn(null);

        // SaxEventInterpretationContext hierarchy (context -> interpreter -> event player)
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        EventPlayer eventPlayer = mock(EventPlayer.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getEventPlayer()).thenReturn(eventPlayer);

        // ----- Real IncludeAction (spied) ----------------------------------------
        IncludeAction action = new IncludeAction();
        // set a minimal context required by the base class
        action.setContext(new ContextBase());

        // Spy the action so we can stub protected helpers
        IncludeAction spy = Mockito.spy(action);

        // Stub getInputStream to return a simple XML document
        InputStream dummyIn = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        doReturn(dummyIn).when(spy).getInputStream(any(SaxEventInterpretationContext.class), any(Attributes.class));

        // Stub parseAndRecord to record a single dummy SaxEvent
        doAnswer(invocation -> {
            SaxEventRecorder recorder = invocation.getArgument(1);
            // create a minimal SaxEvent (name = "dummy")
            SaxEvent dummyEvent = new SaxEvent("dummy", null, null);
            recorder.record(dummyEvent);
            return null;
        }).when(spy).parseAndRecord(any(InputStream.class), any(SaxEventRecorder.class));

        // Stub trimHeadAndTail to be a no‑op (the recorder already contains only the event we added)
        doNothing().when(spy).trimHeadAndTail(any(SaxEventRecorder.class));

        // ----- Execute the method under test ------------------------------------
        spy.begin(ec, "include", attributes);

        // ----- Verify that the recorded event was handed to the EventPlayer -------
        verify(eventPlayer, times(1)).addEventsDynamically(
                argThat((List<SaxEvent> list) -> {
                    if (list == null || list.size() != 1) {
                        return false;
                    }
                    SaxEvent ev = list.get(0);
                    return "dummy".equals(ev.getName());
                }),
                eq(2)
        );

        // Verify that no error flag was set (inError stays false)
        // The field is protected; we access it via reflection.
        try {
            java.lang.reflect.Field inErrorField = IncludeAction.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            boolean inError = (boolean) inErrorField.get(spy);
            assertFalse("inError should be false after successful include", inError);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect inError field: " + e.getMessage());
        }
    }
}

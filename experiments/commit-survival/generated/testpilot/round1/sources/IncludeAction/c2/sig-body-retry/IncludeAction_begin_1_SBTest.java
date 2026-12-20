package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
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
import static org.mockito.ArgumentMatchers.*;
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

        // ----- Execute the method under test ------------------------------------
        spy.begin(ec, "include", attributes);

        // ----- Verify that the recorded events were handed to the EventPlayer -------
        verify(eventPlayer, times(1)).addEventsDynamically(
                argThat((List<?> list) -> list != null && !list.isEmpty()),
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

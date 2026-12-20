package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class IncludeAction_begin_1_SBTest {

    /**
     * Tests that {@link IncludeAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly obtains an InputStream, records SAX events, trims the wrapper and
     * forwards the events to the interpreter's event player.
     *
     * The test uses a concrete subclass that overrides the I/O‑related protected
     * methods so that no real file system or XML parsing is required.
     */
    @Test
    public void testBegin() throws ActionException, JoranException {
        // -----------------------------------------------------------------
        // 1. Mock the SAX Attributes required by IncludeAction
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("file")).thenReturn("dummy.xml");   // required attribute
        when(attrs.getValue("optional")).thenReturn(null);     // optional attribute not set

        // -----------------------------------------------------------------
        // 2. Mock the interpretation context hierarchy:
        //    ec -> interpreter -> eventPlayer
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        SaxEventInterpretationContext.SaxEventInterpreter interpreter = mock(SaxEventInterpretationContext.SaxEventInterpreter.class);
        SaxEventInterpretationContext.EventPlayer player = mock(SaxEventInterpretationContext.EventPlayer.class);

        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getEventPlayer()).thenReturn(player);

        // -----------------------------------------------------------------
        // 3. Create a concrete IncludeAction that bypasses real I/O and parsing.
        // -----------------------------------------------------------------
        class TestIncludeAction extends IncludeAction {
            @Override
            protected InputStream getInputStream(SaxEventInterpretationContext ec, Attributes attributes) {
                // Return a simple XML fragment that would normally be parsed.
                String xml = "<included><test/></included>";
                return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
            }

            @Override
            protected void parseAndRecord(InputStream in, SaxEventRecorder recorder) throws JoranException {
                // Instead of real parsing, record a single mocked SaxEvent.
                SaxEvent dummyEvent = mock(SaxEvent.class);
                recorder.record(dummyEvent);
            }

            @Override
            protected void trimHeadAndTail(SaxEventRecorder recorder) {
                // No trimming needed for the mocked event list.
            }

            @Override
            protected void close(InputStream in) {
                // No resources to close in the test.
            }
        }

        TestIncludeAction action = new TestIncludeAction();
        action.setContext(new ContextBase()); // required by ActionBase

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        action.begin(ec, "include", attrs);

        // -----------------------------------------------------------------
        // 5. Verify that the event player received the recorded events with the
        //    correct offset (2, as defined in IncludeAction#begin).
        // -----------------------------------------------------------------
        ArgumentCaptor<List<SaxEvent>> listCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Integer> offsetCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(player, times(1)).addEventsDynamically(listCaptor.capture(), offsetCaptor.capture());

        List<SaxEvent> capturedList = listCaptor.getValue();
        Integer capturedOffset = offsetCaptor.getValue();

        assertThat("Exactly one SaxEvent should have been recorded", capturedList, hasSize(1));
        assertThat("The offset passed to addEventsDynamically must be 2", capturedOffset, is(2));
    }
}

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link IncludeAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The original test failed because the inner classes {@code SaxEventInterpreter} and
 * {@code EventPlayer} are package‑private in Logback.  To keep the test independent of
 * Logback’s visibility rules we define tiny interfaces that match the required
 * methods, mock those, and cast the mocks to the concrete (but non‑public) types.
 *
 * The test also removes the unnecessary overrides of {@code parseAndRecord},
 * {@code trimHeadAndTail} and {@code close}.  Instead it only overrides
 * {@code getInputStream} to supply a tiny XML fragment that Logback can parse
 * normally, allowing the real {@code IncludeAction} implementation to populate
 * the {@link ch.qos.logback.core.joran.event.SaxEventRecorder}.
 */
public class IncludeAction_begin_1_SBTest {

    /** Minimal interface mirroring the (package‑private) SaxEventInterpreter. */
    private interface SaxEventInterpreter {
        EventPlayer getEventPlayer();
    }

    /** Minimal interface mirroring the (package‑private) EventPlayer. */
    private interface EventPlayer {
        void addEventsDynamically(List<SaxEvent> events, int offset);
    }

    @Test
    public void testBegin() throws ActionException, JoranException {
        // -----------------------------------------------------------------
        // 1. Mock the SAX Attributes required by IncludeAction
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("file")).thenReturn("dummy.xml");   // required attribute
        when(attrs.getValue("optional")).thenReturn(null);     // optional attribute not set

        // -----------------------------------------------------------------
        // 2. Mock the interpretation‑context hierarchy:
        //    ec -> interpreter -> eventPlayer
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        EventPlayer player = mock(EventPlayer.class);

        when(interpreter.getEventPlayer()).thenReturn(player);
        // The cast is unchecked but safe for the purpose of the test.
        when(ec.getSaxEventInterpreter())
                .thenReturn((SaxEventInterpretationContext.SaxEventInterpreter) interpreter);

        // -----------------------------------------------------------------
        // 3. Create a concrete IncludeAction that supplies a simple XML fragment.
        // -----------------------------------------------------------------
        class TestIncludeAction extends IncludeAction {
            @Override
            protected InputStream getInputStream(SaxEventInterpretationContext ec,
                                                 Attributes attributes) throws JoranException {
                // A minimal well‑formed XML document.
                String xml = "<included><test/></included>";
                return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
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
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<SaxEvent>> listCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Integer> offsetCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(player, times(1))
                .addEventsDynamically(listCaptor.capture(), offsetCaptor.capture());

        List<SaxEvent> capturedList = listCaptor.getValue();
        Integer capturedOffset = offsetCaptor.getValue();

        assertThat("At least one SaxEvent should have been recorded", capturedList, hasSize(greaterThan(0)));
        assertThat("The offset passed to addEventsDynamically must be 2", capturedOffset, is(2));
    }
}

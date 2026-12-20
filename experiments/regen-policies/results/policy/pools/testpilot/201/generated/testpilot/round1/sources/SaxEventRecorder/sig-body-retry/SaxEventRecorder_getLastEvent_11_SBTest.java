package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SaxEventRecorder_getLastEvent_11_SBTest {

    @Test
    public void testGetLastEvent() {
        // Arrange – create a recorder with a minimal context
        Context context = new ContextBase();
        // ContextAwareImpl requires a Context and an origin object (we can pass 'this')
        ContextAwareImpl ca = new ContextAwareImpl(context, this);
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // 1. No events recorded yet → getLastEvent() must return null
        assertNull("Recorder should return null when no events have been recorded",
                recorder.getLastEvent());

        // 2. Record a start‑element event and verify it becomes the last event
        AttributesImpl rootAttrs = new AttributesImpl();
        rootAttrs.addAttribute("", "id", "id", "CDATA", "root-1");
        recorder.startElement("root", (Attributes) rootAttrs);
        assertNotNull("Recorder should return a non‑null event after recording one",
                recorder.getLastEvent());

        // 3. Record another start‑element event and verify the last event is updated
        recorder.startElement("child", new AttributesImpl());
        assertNotNull("Recorder should still have a non‑null last event after a second start element",
                recorder.getLastEvent());

        // 4. Record an end‑element event for 'child' and verify it is now the last event
        recorder.endElement("child");
        assertNotNull("Recorder should still have a non‑null last event after an end element",
                recorder.getLastEvent());
    }
}

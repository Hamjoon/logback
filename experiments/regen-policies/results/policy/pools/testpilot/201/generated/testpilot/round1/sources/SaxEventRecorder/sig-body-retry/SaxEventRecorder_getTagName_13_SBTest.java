package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_getTagName_13_SBTest {

    @Test
    public void testGetTagName() {
        // SaxEventRecorder requires a Context instance; ContextBase is a concrete implementation.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Case 1: non‑empty localName should be returned
        String tag1 = recorder.getTagName("localName", "qName");
        assertEquals("localName", tag1);

        // Case 2: empty localName should fall back to qName
        String tag2 = recorder.getTagName("", "fallbackName");
        assertEquals("fallbackName", tag2);

        // Case 3: null localName should fall back to qName
        String tag3 = recorder.getTagName(null, "onlyQName");
        assertEquals("onlyQName", tag3);
    }
}

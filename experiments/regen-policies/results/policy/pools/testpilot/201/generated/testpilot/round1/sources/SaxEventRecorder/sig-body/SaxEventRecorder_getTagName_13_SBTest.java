package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_getTagName_13_SBTest {

    @Test
    public void testGetTagName() {
        SaxEventRecorder recorder = new SaxEventRecorder();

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

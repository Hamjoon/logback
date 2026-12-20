package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_getTagName_12_SBTest {

    @Test
    public void testGetTagName() {
        // Arrange: create a recorder with a dummy context
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Case 1: non‑null, non‑empty localName should be returned
        String tag1 = recorder.getTagName("localName", "qNameIgnored");
        assertEquals("localName", tag1);

        // Case 2: null localName should cause qName to be returned
        String tag2 = recorder.getTagName(null, "fallbackTag");
        assertEquals("fallbackTag", tag2);

        // Case 3: empty localName should also cause qName to be returned
        String tag3 = recorder.getTagName("", "fallbackTag2");
        assertEquals("fallbackTag2", tag3);
    }
}

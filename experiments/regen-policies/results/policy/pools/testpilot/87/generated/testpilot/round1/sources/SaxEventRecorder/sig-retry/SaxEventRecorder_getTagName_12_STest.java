package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventRecorder_getTagName_12_STest {

    @Test
    public void testGetTagName() {
        // Arrange: create a minimal ContextAware required by SaxEventRecorder
        Context context = new ContextBase();
        // ContextAwareImpl requires a Context and an origin object (usually the caller)
        ContextAwareImpl contextAware = new ContextAwareImpl(context, this);
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // 1. Non‑empty localName should be returned, qName ignored
        String tag1 = recorder.getTagName("localName", "prefix:localName");
        assertEquals("localName", tag1);

        // 2. Empty localName should cause qName to be returned
        String tag2 = recorder.getTagName("", "prefix:emptyLocal");
        assertEquals("prefix:emptyLocal", tag2);

        // 3. Null localName should also cause qName to be returned
        String tag3 = recorder.getTagName(null, "onlyQName");
        assertEquals("onlyQName", tag3);

        // 4. Non‑null localName with null qName should still return the localName
        String tag4 = recorder.getTagName("onlyLocal", null);
        assertEquals("onlyLocal", tag4);
    }
}

package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SaxEventRecorder_getTagName_12_SBTest {

    @Test
    public void testGetTagName() {
        // Arrange: create a SaxEventRecorder with a mocked ContextAware (constructor requires it)
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContextAware);

        // Case 1: non‑null, non‑empty localName should be returned
        String result1 = recorder.getTagName("localTag", "qNameTag");
        assertEquals("localTag", result1);

        // Case 2: null localName should fall back to qName
        String result2 = recorder.getTagName(null, "fallbackTag");
        assertEquals("fallbackTag", result2);

        // Case 3: empty localName should fall back to qName
        String result3 = recorder.getTagName("", "fallbackTag2");
        assertEquals("fallbackTag2", result3);

        // Case 4: localName consisting of whitespace (length > 0) is considered valid and returned as‑is
        String result4 = recorder.getTagName("   ", "ignoredQname");
        assertEquals("   ", result4);
    }
}

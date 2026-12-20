package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getTagName(String, String)}.
 */
public class SaxEventRecorder_getTagName_12_SBTest {

    @Test
    public void testGetTagName() {
        // SaxEventRecorder requires a Context; we can supply a mock.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Case 1: non‑empty localName should be returned, qName ignored.
        assertEquals("local", recorder.getTagName("local", "qualified"));

        // Case 2: empty localName should fall back to qName.
        assertEquals("qualified", recorder.getTagName("", "qualified"));

        // Case 3: null localName should fall back to qName.
        assertEquals("qualified", recorder.getTagName(null, "qualified"));

        // Case 4: empty localName and null qName should return null.
        assertNull(recorder.getTagName("", null));

        // Case 5: null localName and null qName should also return null.
        assertNull(recorder.getTagName(null, null));
    }
}

package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getTagName(String, String)}.
 */
public class SaxEventRecorder_getTagName_12_STest {

    @Test
    public void testGetTagName() {
        // Arrange: create a recorder with a mocked Context (the context is not used by getTagName)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act & Assert: when a non‑empty localName is supplied, it should be returned
        assertEquals("localNameOnly", recorder.getTagName("localNameOnly", "ignoredQName"));

        // Act & Assert: when localName is empty, qName should be returned
        assertEquals("fullTagName", recorder.getTagName("", "fullTagName"));

        // Act & Assert: when localName is null, qName should be returned
        assertEquals("onlyQName", recorder.getTagName(null, "onlyQName"));

        // Act & Assert: when both arguments are null, the method should return null
        assertNull(recorder.getTagName(null, null));
    }
}

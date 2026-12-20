package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getTagName(String, String)}.
 */
public class SaxEventRecorder_getTagName_13_STest {

    @Test
    public void testGetTagName() {
        // Arrange: create a recorder with a mocked Context (the constructor only needs a Context)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // 1. qName is non‑empty → should be returned
        String local1 = "localTag";
        String qName1 = "qualifiedTag";
        assertEquals("When qName is non‑empty it must be returned",
                qName1, recorder.getTagName(local1, qName1));

        // 2. qName is empty (zero‑length) → localName should be returned
        String local2 = "onlyLocal";
        String qName2 = "";
        assertEquals("When qName is empty the local name must be returned",
                local2, recorder.getTagName(local2, qName2));

        // 3. qName is null → localName should be returned (even if it is null)
        String local3 = "maybeNullLocal";
        String qName3 = null;
        assertEquals("When qName is null the local name must be returned",
                local3, recorder.getTagName(local3, qName3));

        // 4. both arguments are null → result should be null
        assertNull("Both arguments null should yield null",
                recorder.getTagName(null, null));
    }
}

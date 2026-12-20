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
        // Arrange: create a recorder with a mocked Context (the constructor only stores the context)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // 1. When a non‑empty localName is supplied, it should be returned regardless of qName.
        String localName1 = "localTag";
        String qName1 = "prefix:localTag";
        String result1 = recorder.getTagName(localName1, qName1);
        assertEquals("When localName is non‑empty, it must be returned", localName1, result1);

        // 2. When localName is empty, the qName should be returned.
        String localName2 = "";
        String qName2 = "prefix:emptyLocal";
        String result2 = recorder.getTagName(localName2, qName2);
        assertEquals("When localName is empty, qName must be returned", qName2, result2);

        // 3. When localName is null, the qName should be returned (the implementation treats null like empty).
        String localName3 = null;
        String qName3 = "onlyQName";
        String result3 = recorder.getTagName(localName3, qName3);
        assertEquals("When localName is null, qName must be returned", qName3, result3);
    }
}

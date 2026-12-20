package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getTagName(String, String)}.
 */
public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        // Arrange: create a mock Context (SaxEventInterpreter requires it)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // 1. localName is non‑null and non‑empty → should be returned unchanged
        assertEquals("localTag", interpreter.getTagName("localTag", "qNameTag"));

        // 2. localName is null → qName should be used
        assertEquals("fallbackTag", interpreter.getTagName(null, "fallbackTag"));

        // 3. localName is empty string → qName should be used
        assertEquals("fallbackTag2", interpreter.getTagName("", "fallbackTag2"));

        // 4. localName is a single space (length > 0) → should be returned as‑is
        assertEquals(" ", interpreter.getTagName(" ", "ignoredQname"));
    }
}

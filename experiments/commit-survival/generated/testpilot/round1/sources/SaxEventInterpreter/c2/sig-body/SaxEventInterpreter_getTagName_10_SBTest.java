package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionListProvider;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getTagName(String, String)}.
 */
public class SaxEventInterpreter_getTagName_10_SBTest {

    @Test
    public void testGetTagName() {
        // Arrange – create a SaxEventInterpreter instance. The constructor requires a Context
        // and an ActionListProvider; both can be mocked because the method under test does not
        // depend on them.
        Context mockContext = Mockito.mock(Context.class);
        ActionListProvider mockProvider = Mockito.mock(ActionListProvider.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockProvider);

        // Act & Assert – various combinations of localName and qName.

        // 1. Normal case: non‑null, non‑empty localName should be returned.
        assertEquals("localName should be used when it is non‑null and non‑empty",
                "foo", interpreter.getTagName("foo", "bar"));

        // 2. Empty localName should fall back to qName.
        assertEquals("qName should be used when localName is empty",
                "bar", interpreter.getTagName("", "bar"));

        // 3. Null localName should fall back to qName.
        assertEquals("qName should be used when localName is null",
                "bar", interpreter.getTagName(null, "bar"));

        // 4. localName consisting of whitespace is still non‑empty, so it should be returned.
        assertEquals("Whitespace localName is considered non‑empty and should be returned",
                "   ", interpreter.getTagName("   ", "bar"));
    }
}

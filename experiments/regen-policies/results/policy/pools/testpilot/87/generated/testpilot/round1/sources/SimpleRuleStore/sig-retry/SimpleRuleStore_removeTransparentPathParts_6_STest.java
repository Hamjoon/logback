package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleRuleStore#removeTransparentPathParts(ElementPath)}.
 */
public class SimpleRuleStore_removeTransparentPathParts_6_STest {

    @Test
    public void testRemoveTransparentPathParts() {
        // ----- Arrange -------------------------------------------------------
        // Create a SimpleRuleStore and give it a (mocked) Context.
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Declare two transparent path parts.
        store.addTransparentPathPart("configuration");
        store.addTransparentPathPart("appender");

        // Build an ElementPath that contains both transparent parts and a
        // non‑transparent part.
        List<String> parts = new ArrayList<>();
        parts.add("configuration");
        parts.add("appender");
        parts.add("file");
        ElementPath original = new ElementPath(parts);

        // ----- Act -----------------------------------------------------------
        ElementPath result = store.removeTransparentPathParts(original);

        // ----- Assert --------------------------------------------------------
        // The result must not be null.
        assertNotNull("Resulting ElementPath should not be null", result);

        // After removal only the non‑transparent part ("file") should remain.
        assertEquals("Resulting path should contain exactly one element", 1, result.size());
        assertEquals("Remaining element should be 'file'", "file", result.getElementName(0));

        // The original ElementPath must stay unchanged.
        assertEquals("Original path size must stay unchanged", 3, original.size());
        assertEquals("Original first element must be 'configuration'",
                "configuration", original.getElementName(0));
        assertEquals("Original second element must be 'appender'",
                "appender", original.getElementName(1));
        assertEquals("Original third element must be 'file'",
                "file", original.getElementName(2));
    }
}

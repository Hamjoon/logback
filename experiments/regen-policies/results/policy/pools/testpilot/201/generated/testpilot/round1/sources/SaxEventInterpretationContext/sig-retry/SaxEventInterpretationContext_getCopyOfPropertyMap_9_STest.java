package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_9_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a context and the interpretation context under test.
        // The second argument (SaxEventInterpreter) can be null for this test because
        // we only exercise the property‑map functionality.
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        // Act & Assert: initially the copy should be empty.
        Map<String, String> emptyCopy = ic.getCopyOfPropertyMap();
        assertTrue("Copy should be empty when no properties are set", emptyCopy.isEmpty());

        // Add some properties using the public API (addProperty).
        ic.addProperty("foo", "bar");
        ic.addProperty("hello", "world");

        // Retrieve a copy and verify its contents.
        Map<String, String> copy = ic.getCopyOfPropertyMap();
        assertEquals("Copy should contain exactly 2 entries", 2, copy.size());
        assertEquals("Value for key 'foo' should be 'bar'", "bar", copy.get("foo"));
        assertEquals("Value for key 'hello' should be 'world'", "world", copy.get("hello"));

        // Modify the returned copy and ensure the internal map is unaffected.
        copy.put("newKey", "newValue");
        Map<String, String> copyAfterModification = ic.getCopyOfPropertyMap();
        assertFalse("Internal map should not contain 'newKey' after modifying the copy",
                copyAfterModification.containsKey("newKey"));
        assertEquals("Internal map should still contain exactly the original 2 entries",
                2, copyAfterModification.size());
    }
}

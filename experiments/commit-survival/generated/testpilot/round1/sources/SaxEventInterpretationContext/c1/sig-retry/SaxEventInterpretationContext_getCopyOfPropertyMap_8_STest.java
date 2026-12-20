package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_8_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a real Context and put some properties
        ContextBase context = new ContextBase();
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");

        // Create the interpretation context that wraps the above Context.
        // The constructor requires a Context and a SaxEventInterpreter; the interpreter
        // is not needed for this test, so we pass null.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the original context
        assertEquals(2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Assert: the returned map is a different instance (modifying it does not affect the context)
        assertNotSame(copy, context.getCopyOfPropertyMap()); // context also provides a copy method
        copy.put("key3", "value3");
        assertNull(context.getProperty("key3"));
        assertFalse(copy.isEmpty());

        // Ensure that subsequent calls reflect the unchanged context state
        Map<String, String> secondCopy = ic.getCopyOfPropertyMap();
        assertEquals(2, secondCopy.size());
        assertNull(secondCopy.get("key3"));
    }
}

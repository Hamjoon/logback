package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_9_SBTest {

    @SuppressWarnings("unchecked")
    private static void putIntoInternalMap(SaxEventInterpretationContext ic, String key, String value)
            throws Exception {
        // The actual implementation of SaxEventInterpretationContext keeps its properties
        // in a private field named "propertyMap".  Because the generated stub does not expose
        // a public mutator, we use reflection to populate the map for the purpose of the test.
        Field mapField = SaxEventInterpretationContext.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        Map<String, String> map = (Map<String, String>) mapField.get(ic);
        map.put(key, value);
    }

    @Test
    public void testGetCopyOfPropertyMap() throws Exception {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Populate the internal property map via reflection (the public API is not available in the stub)
        putIntoInternalMap(ic, "key1", "value1");
        putIntoInternalMap(ic, "key2", "value2");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy reflects the current properties
        assertNotNull("Copy of property map should not be null", copy);
        assertEquals("Copy should contain exactly two entries", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Assert: each call returns a new map instance (a true copy)
        Map<String, String> secondCopy = ic.getCopyOfPropertyMap();
        assertNotSame("Each call should return a new map instance", copy, secondCopy);

        // Modify the first copy and verify it does not affect the context's internal map
        copy.put("key3", "value3");
        copy.remove("key1");

        // Retrieve a fresh copy and ensure original properties are unchanged
        Map<String, String> freshCopy = ic.getCopyOfPropertyMap();
        assertEquals("Original map should still contain two entries", 2, freshCopy.size());
        assertEquals("value1", freshCopy.get("key1"));
        assertEquals("value2", freshCopy.get("key2"));
        assertNull("key3 should not be present in the fresh copy", freshCopy.get("key3"));
    }
}

package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_9_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a SaxEventInterpretationContext with a mocked Context and Model
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockModel);

        // Populate the internal property map via the public API
        ic.putProperty("key1", "value1");
        ic.putProperty("key2", "value2");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy reflects the current properties
        assertNotNull("Copy of property map should not be null", copy);
        assertEquals("Copy should contain exactly two entries", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Assert: the returned map is a distinct object (i.e., a true copy)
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

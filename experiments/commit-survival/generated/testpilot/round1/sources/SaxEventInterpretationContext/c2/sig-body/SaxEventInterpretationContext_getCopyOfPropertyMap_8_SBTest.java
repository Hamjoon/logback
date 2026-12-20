package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpretationContext_getCopyOfPropertyMap_8_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockModel);

        // Populate the internal property map
        ic.putProperty("key1", "value1");
        ic.putProperty("key2", "value2");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy is non‑null and contains the expected entries
        assertNotNull("Copy of property map should not be null", copy);
        assertEquals("Copy should contain exactly 2 entries", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Assert: the copy is a separate instance (modifying it does not affect the original)
        copy.put("key3", "value3");
        assertNull("Original context should not see modifications made to the copy",
                ic.getCopyOfPropertyMap().get("key3"));

        // Assert: further changes to the original context are not reflected in the earlier copy
        ic.putProperty("key4", "value4");
        assertNull("Earlier copy should not see new properties added to the context after copy",
                copy.get("key4"));

        // Additionally, each call should return a fresh copy
        Map<String, String> secondCopy = ic.getCopyOfPropertyMap();
        assertThat("Each call should return a new map instance", secondCopy, not(sameInstance(copy)));
        assertEquals("Second copy should contain the newly added property", "value4", secondCopy.get("key4"));
    }
}

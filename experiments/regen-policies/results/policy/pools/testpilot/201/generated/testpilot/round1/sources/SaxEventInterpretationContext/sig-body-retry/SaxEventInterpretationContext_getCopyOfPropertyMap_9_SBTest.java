package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getCopyOfPropertyMap()}.
 */
public class SaxEventInterpretationContext_getCopyOfPropertyMap_9_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create mocks for Context and SaxEventInterpreter and a SaxEventInterpretationContext instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Populate the interpretation context with a couple of properties
        ic.putProperty("host", "localhost");
        ic.putProperty("port", "8080");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries
        assertNotNull("Copy of property map should not be null", copy);
        assertThat(copy, aMapWithSize(2));
        assertEquals("localhost", copy.get("host"));
        assertEquals("8080", copy.get("port"));

        // Modify the returned map and verify that the original context is unaffected
        copy.put("protocol", "http");
        assertEquals("Original context should not contain the newly added entry",
                null, ic.getProperty("protocol"));

        // Obtain a fresh copy and ensure it does not contain the spurious entry
        Map<String, String> freshCopy = ic.getCopyOfPropertyMap();
        assertThat(freshCopy.keySet(), not(hasItem("protocol")));
        assertThat(freshCopy, aMapWithSize(2));
    }
}

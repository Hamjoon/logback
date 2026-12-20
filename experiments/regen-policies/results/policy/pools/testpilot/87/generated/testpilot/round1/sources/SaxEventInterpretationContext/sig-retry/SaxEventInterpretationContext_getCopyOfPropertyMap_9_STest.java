package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getCopyOfPropertyMap()}.
 */
public class SaxEventInterpretationContext_getCopyOfPropertyMap_9_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Populate the internal property map
        ic.addProperty("key1", "value1");
        ic.addProperty("key2", "value2");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the internal map
        assertThat(copy, aMapWithSize(2));
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // The returned map must be a different instance (i.e., a true copy)
        assertNotSame("Returned map should be a new instance", copy, ic.getCopyOfPropertyMap());

        // Modify the copy and verify that the internal map is not affected
        copy.put("key3", "value3");
        Map<String, String> copyAfterModification = ic.getCopyOfPropertyMap();
        assertFalse("Internal map must not contain the newly added entry from the copy",
                copyAfterModification.containsKey("key3"));
        assertThat(copyAfterModification, aMapWithSize(2));
    }
}

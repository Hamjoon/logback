package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getCopyOfPropertyMap()}.
 */
public class SaxEventInterpretationContext_getCopyOfPropertyMap_8_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockModel);

        // Populate the internal property map
        ic.putProperty("alpha", "1");
        ic.putProperty("beta", "2");

        // Act: obtain a copy of the property map
        Map<String, String> copy = ic.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries
        assertThat(copy, Matchers.hasEntry("alpha", "1"));
        assertThat(copy, Matchers.hasEntry("beta", "2"));
        assertEquals(2, copy.size());

        // Modify the returned copy
        copy.put("gamma", "3");

        // The original context must remain unchanged (i.e., no "gamma" entry)
        Map<String, String> secondCopy = ic.getCopyOfPropertyMap();
        assertFalse("Original context should not contain the newly added entry",
                secondCopy.containsKey("gamma"));
        // Original entries must still be present
        assertThat(secondCopy, Matchers.hasEntry("alpha", "1"));
        assertThat(secondCopy, Matchers.hasEntry("beta", "2"));
        assertEquals(2, secondCopy.size());
    }
}

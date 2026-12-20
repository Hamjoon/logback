package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractMatcherFilter#setOnMatch(FilterReply)}.
 */
public class AbstractMatcherFilter_setOnMatch_1_SBTest {

    @Test
    public void testSetOnMatch() throws Exception {
        // Create a minimal concrete instance of the abstract class
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple implementation – not relevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Access the private field "onMatch" via reflection
        Field onMatchField = AbstractMatcherFilter.class.getDeclaredField("onMatch");
        onMatchField.setAccessible(true);

        // Verify the default value (as defined in the source) is NEUTRAL
        FilterReply defaultReply = (FilterReply) onMatchField.get(filter);
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, defaultReply);

        // Change the onMatch value using the public setter
        filter.setOnMatch(FilterReply.ACCEPT);

        // Verify that the internal field now holds the new value
        FilterReply updatedReply = (FilterReply) onMatchField.get(filter);
        assertEquals("onMatch should be updated to ACCEPT", FilterReply.ACCEPT, updatedReply);
    }
}

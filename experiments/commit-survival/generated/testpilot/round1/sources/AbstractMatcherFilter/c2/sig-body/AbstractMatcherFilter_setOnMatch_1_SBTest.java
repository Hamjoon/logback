package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractMatcherFilter#setOnMatch(FilterReply)}.
 */
public class AbstractMatcherFilter_setOnMatch_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractMatcherFilter}
     * required for instantiation.
     */
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Simple deterministic behaviour – not relevant for this test.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testSetOnMatch() throws Exception {
        // Arrange: create a filter instance.
        DummyFilter filter = new DummyFilter();

        // Act: set a specific FilterReply.
        filter.setOnMatch(FilterReply.ACCEPT);

        // Use reflection to read the private 'onMatch' field.
        Field onMatchField = AbstractMatcherFilter.class.getDeclaredField("onMatch");
        onMatchField.setAccessible(true);
        FilterReply actual = (FilterReply) onMatchField.get(filter);

        // Assert: the field should now contain the value we set.
        assertEquals("The onMatch field should be set to ACCEPT", FilterReply.ACCEPT, actual);

        // Act again with a different value to ensure mutability.
        filter.setOnMatch(FilterReply.DENY);
        FilterReply actual2 = (FilterReply) onMatchField.get(filter);

        // Assert the new value.
        assertEquals("The onMatch field should be updated to DENY", FilterReply.DENY, actual2);
    }
}

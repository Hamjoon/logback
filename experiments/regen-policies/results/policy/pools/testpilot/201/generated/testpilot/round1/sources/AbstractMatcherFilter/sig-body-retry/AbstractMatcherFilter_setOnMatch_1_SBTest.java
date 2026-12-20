package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_SBTest {

    // Minimal concrete implementation of the abstract class
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The actual return value is irrelevant for this test
            return FilterReply.NEUTRAL;
        }

        @Override
        public boolean matches(Object event) {
            // Not relevant for this test
            return true;
        }
    }

    @Test
    public void testSetOnMatch() throws Exception {
        DummyFilter filter = new DummyFilter();

        // Set the onMatch value to ACCEPT and verify via reflection
        filter.setOnMatch(FilterReply.ACCEPT);
        Field onMatchField = AbstractMatcherFilter.class.getDeclaredField("onMatch");
        onMatchField.setAccessible(true);
        FilterReply storedValue = (FilterReply) onMatchField.get(filter);
        assertEquals("onMatch should be set to ACCEPT", FilterReply.ACCEPT, storedValue);

        // Change the onMatch value to DENY and verify again
        filter.setOnMatch(FilterReply.DENY);
        storedValue = (FilterReply) onMatchField.get(filter);
        assertEquals("onMatch should be updated to DENY", FilterReply.DENY, storedValue);
    }
}

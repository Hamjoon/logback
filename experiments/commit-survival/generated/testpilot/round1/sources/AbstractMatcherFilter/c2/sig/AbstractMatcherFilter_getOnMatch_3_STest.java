package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_STest {

    @Test
    public void testGetOnMatch() {
        // Create a concrete instance of the abstract class via an anonymous subclass.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            protected boolean decide(Object event) {
                // The decision logic is irrelevant for this test.
                return false;
            }
        };

        // 1. Verify the default value of onMatch.
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());

        // 2. Change the onMatch value and verify the getter reflects the change.
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        // 3. Set it to another distinct value to ensure mutability works for all enum constants.
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("After setting, onMatch should be DENY",
                FilterReply.DENY, filter.getOnMatch());
    }
}

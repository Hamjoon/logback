package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractMatcherFilter#getOnMatch()}.
 */
public class AbstractMatcherFilter_getOnMatch_3_STest {

    /**
     * Verifies that the default {@code onMatch} value is {@link FilterReply#NEUTRAL}
     * and that it can be changed via {@code setOnMatch}.
     */
    @Test
    public void testGetOnMatch() {
        // Create a concrete instance of the abstract class.
        class DummyFilter extends AbstractMatcherFilter<Object> {
            @Override
            protected FilterReply decide(Object event) {
                // Simple stub implementation; not relevant for this test.
                return FilterReply.NEUTRAL;
            }
        }

        DummyFilter filter = new DummyFilter();

        // Default value should be NEUTRAL.
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());

        // Change to ACCEPT and verify.
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be ACCEPT after setter", FilterReply.ACCEPT, filter.getOnMatch());

        // Change to DENY and verify using Hamcrest matcher.
        filter.setOnMatch(FilterReply.DENY);
        assertThat("onMatch should be DENY after setter", filter.getOnMatch(), Matchers.is(FilterReply.DENY));
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#getFilterChainDecision(Object)}.
 */
public class AppenderBase_getFilterChainDecision_11_SBTest {

    /**
     * A minimal concrete AppenderBase implementation for testing.
     */
    private static class TestAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no-op
        }
    }

    @Test
    public void testGetFilterChainDecision() {
        // ----- Scenario 1: first filter neutral, second accepts -----
        TestAppender appender1 = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.NEUTRAL);

        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.ACCEPT);

        appender1.addFilter(neutralFilter);
        appender1.addFilter(acceptFilter);

        FilterReply decision1 = appender1.getFilterChainDecision("test-event");
        assertThat(decision1, is(FilterReply.ACCEPT));

        // ----- Scenario 2: first filter denies -----
        TestAppender appender2 = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.DENY);

        @SuppressWarnings("unchecked")
        Filter<String> anotherAcceptFilter = Mockito.mock(Filter.class);
        Mockito.when(anotherAcceptFilter.decide(Mockito.anyString()))
               .thenReturn(FilterReply.ACCEPT);

        appender2.addFilter(denyFilter);
        appender2.addFilter(anotherAcceptFilter);

        FilterReply decision2 = appender2.getFilterChainDecision("another-event");
        assertThat(decision2, is(FilterReply.DENY));

        // ----- Scenario 3: all filters neutral -----
        TestAppender appender3 = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<String> neutralFilterA = Mockito.mock(Filter.class);
        Mockito.when(neutralFilterA.decide(Mockito.anyString()))
               .thenReturn(FilterReply.NEUTRAL);

        @SuppressWarnings("unchecked")
        Filter<String> neutralFilterB = Mockito.mock(Filter.class);
        Mockito.when(neutralFilterB.decide(Mockito.anyString()))
               .thenReturn(FilterReply.NEUTRAL);

        appender3.addFilter(neutralFilterA);
        appender3.addFilter(neutralFilterB);

        FilterReply decision3 = appender3.getFilterChainDecision("neutral-event");
        assertThat(decision3, is(FilterReply.NEUTRAL));
    }
}

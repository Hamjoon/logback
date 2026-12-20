package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#getFilterChainDecision(Object)}.
 */
public class FilterAttachableImpl_getFilterChainDecision_3_STest {

    @Test
    public void testGetFilterChainDecision() {
        final String event = "test-event";

        // -------------------------------------------------
        // 1. No filters attached → NEUTRAL
        // -------------------------------------------------
        FilterAttachableImpl<String> noFilter = new FilterAttachableImpl<>();
        assertThat(noFilter.getFilterChainDecision(event), is(FilterReply.NEUTRAL));

        // -------------------------------------------------
        // 2. Single filter returning NEUTRAL → NEUTRAL
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> neutralFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(event)).thenReturn(FilterReply.NEUTRAL);

        FilterAttachableImpl<String> onlyNeutral = new FilterAttachableImpl<>();
        onlyNeutral.addFilter(neutralFilter);
        assertThat(onlyNeutral.getFilterChainDecision(event), is(FilterReply.NEUTRAL));

        // -------------------------------------------------
        // 3. First filter returns DENY → DENY (short‑circuit)
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(event)).thenReturn(FilterReply.DENY);

        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = (Filter<String>) Mockito.mock(Filter.class);
        // this filter should never be consulted
        Mockito.when(acceptFilter.decide(event)).thenReturn(FilterReply.ACCEPT);

        FilterAttachableImpl<String> denyFirst = new FilterAttachableImpl<>();
        denyFirst.addFilter(denyFilter);
        denyFirst.addFilter(acceptFilter);
        assertThat(denyFirst.getFilterChainDecision(event), is(FilterReply.DENY));
        // verify short‑circuit: second filter's decide must not be invoked
        Mockito.verify(acceptFilter, Mockito.never()).decide(Mockito.any());

        // -------------------------------------------------
        // 4. First filter NEUTRAL, second ACCEPT → ACCEPT
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> secondAccept = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(secondAccept.decide(event)).thenReturn(FilterReply.ACCEPT);

        FilterAttachableImpl<String> neutralThenAccept = new FilterAttachableImpl<>();
        neutralThenAccept.addFilter(neutralFilter);   // returns NEUTRAL
        neutralThenAccept.addFilter(secondAccept);   // returns ACCEPT
        assertThat(neutralThenAccept.getFilterChainDecision(event), is(FilterReply.ACCEPT));

        // -------------------------------------------------
        // 5. First ACCEPT, later DENY → ACCEPT (later filter not consulted)
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Filter<String> laterDeny = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(laterDeny.decide(event)).thenReturn(FilterReply.DENY);

        FilterAttachableImpl<String> acceptThenDeny = new FilterAttachableImpl<>();
        acceptThenDeny.addFilter(secondAccept); // returns ACCEPT
        acceptThenDeny.addFilter(laterDeny);      // should be ignored
        assertThat(acceptThenDeny.getFilterChainDecision(event), is(FilterReply.ACCEPT));
        Mockito.verify(laterDeny, Mockito.never()).decide(Mockito.any());
    }
}

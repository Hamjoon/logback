package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FilterAttachableImplTest {

    /**
     * Simple concrete Filter used for testing. It returns a predefined {@link FilterReply}
     * and records how many times {@code decide} was invoked.
     */
    private static class StubFilter extends Filter<String> {
        private final FilterReply reply;
        private int callCount = 0;

        StubFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            callCount++;
            return reply;
        }

        int getCallCount() {
            return callCount;
        }
    }

    /***  addFilter / getCopyOfAttachedFiltersList ***/
    @Test
    public void addFilter_shouldPreserveOrder_andCopyIsIndependent() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.ACCEPT);
        attachable.addFilter(f1);
        attachable.addFilter(f2);

        // Verify internal ordering via the copy method
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertThat(copy, hasSize(2));
        assertThat(copy.get(0), sameInstance(f1));
        assertThat(copy.get(1), sameInstance(f2));

        // Modifying the returned copy must not affect the original list
        copy.clear();
        assertThat(copy, hasSize(0));
        List<Filter<String>> secondCopy = attachable.getCopyOfAttachedFiltersList();
        assertThat(secondCopy, hasSize(2));
    }

    /***  clearAllFilters ***/
    @Test
    public void clearAllFilters_shouldEmptyFilterList() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(new StubFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new StubFilter(FilterReply.DENY));

        assertThat(attachable.getCopyOfAttachedFiltersList(), hasSize(2));

        attachable.clearAllFilters();
        assertThat(attachable.getCopyOfAttachedFiltersList(), is(empty()));
        // Decision after clearing must be NEUTRAL (no filters)
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("any"));
    }

    /***  getFilterChainDecision – no filters ***/
    @Test
    public void getFilterChainDecision_withoutFilters_returnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("event"));
    }

    /***  getFilterChainDecision – first filter ACCEPT ***/
    @Test
    public void getFilterChainDecision_firstAcceptStopsFurtherEvaluation() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter accept = new StubFilter(FilterReply.ACCEPT);
        StubFilter deny = new StubFilter(FilterReply.DENY); // should never be called
        attachable.addFilter(accept);
        attachable.addFilter(deny);

        FilterReply decision = attachable.getFilterChainDecision("payload");
        assertEquals(FilterReply.ACCEPT, decision);
        assertEquals(1, accept.getCallCount());
        assertEquals(0, deny.getCallCount());
    }

    /***  getFilterChainDecision – first filter DENY ***/
    @Test
    public void getFilterChainDecision_firstDenyStopsFurtherEvaluation() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter deny = new StubFilter(FilterReply.DENY);
        StubFilter accept = new StubFilter(FilterReply.ACCEPT); // should never be called
        attachable.addFilter(deny);
        attachable.addFilter(accept);

        FilterReply decision = attachable.getFilterChainDecision("payload");
        assertEquals(FilterReply.DENY, decision);
        assertEquals(1, deny.getCallCount());
        assertEquals(0, accept.getCallCount());
    }

    /***  getFilterChainDecision – all NEUTRAL ***/
    @Test
    public void getFilterChainDecision_allNeutral_returnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter n1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter n2 = new StubFilter(FilterReply.NEUTRAL);
        attachable.addFilter(n1);
        attachable.addFilter(n2);

        FilterReply decision = attachable.getFilterChainDecision("payload");
        assertEquals(FilterReply.NEUTRAL, decision);
        assertEquals(1, n1.getCallCount());
        assertEquals(1, n2.getCallCount());
    }

    /***  getFilterChainDecision – null event handling ***/
    @Test
    public void getFilterChainDecision_nullEvent_isHandledByFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // This filter returns ACCEPT only when the event is null
        StubFilter nullSensitive = new StubFilter(FilterReply.NEUTRAL) {
            @Override
            public FilterReply decide(String event) {
                getCallCount(); // increment via super implementation
                return event == null ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
            }
        };

        attachable.addFilter(nullSensitive);
        // With a non‑null event we expect NEUTRAL
        assertEquals(FilterReply.NEUTRAL, attachable.getFilterChainDecision("not null"));
        // With a null event we expect ACCEPT
        assertEquals(FilterReply.ACCEPT, attachable.getFilterChainDecision(null));
    }

    /***  internal COWArrayList behavior – asTypedArray reflects added filters ***/
    @Test
    public void internalArrayReflectsCurrentFilters() throws Exception {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        StubFilter f1 = new StubFilter(FilterReply.NEUTRAL);
        StubFilter f2 = new StubFilter(FilterReply.DENY);
        attachable.addFilter(f1);
        attachable.addFilter(f2);

        // Use reflection to obtain the private field (allowed for testing internal state)
        java.lang.reflect.Field field = FilterAttachableImpl.class.getDeclaredField("filterList");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Filter<String>> internalList = (COWArrayList<Filter<String>>) field.get(attachable);
        Filter<String>[] array = internalList.asTypedArray();

        assertThat(array, arrayWithSize(2));
        assertThat(array[0], sameInstance(f1));
        assertThat(array[1], sameInstance(f2));
    }
}

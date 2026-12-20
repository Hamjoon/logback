package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class AppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete AppenderBase instance (append is a no‑op)
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // 1. Initially the list must be empty
        List<Filter<String>> initialCopy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(initialCopy);
        assertTrue(initialCopy.isEmpty());

        // 2. Add a mock filter and verify that the copy reflects it
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(mockFilter.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(mockFilter);

        List<Filter<String>> afterAddCopy = appender.getCopyOfAttachedFiltersList();
        assertThat(afterAddCopy, hasSize(1));
        assertThat(afterAddCopy, contains(mockFilter));

        // 3. Ensure the returned list is a *copy*: mutating it must not affect the appender's internal list
        afterAddCopy.clear(); // modify the returned list
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertThat(secondCopy, hasSize(1));
        assertThat(secondCopy, contains(mockFilter));

        // 4. Adding a second filter should be reflected in a new copy while previous copies stay unchanged
        @SuppressWarnings("unchecked")
        Filter<String> secondMock = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(secondMock.decide(Mockito.any())).thenReturn(FilterReply.NEUTRAL);
        appender.addFilter(secondMock);

        List<Filter<String>> thirdCopy = appender.getCopyOfAttachedFiltersList();
        assertThat(thirdCopy, hasSize(2));
        assertThat(thirdCopy, containsInAnyOrder(mockFilter, secondMock));

        // The earlier copy (secondCopy) must still contain only the first filter
        assertThat(secondCopy, hasSize(1));
        assertThat(secondCopy, contains(mockFilter));
    }
}

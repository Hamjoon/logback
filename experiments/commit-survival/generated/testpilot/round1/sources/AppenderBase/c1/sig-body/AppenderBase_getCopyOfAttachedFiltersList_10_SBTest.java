package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

public class AppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Create a concrete AppenderBase instance (String events are fine)
        AppenderBase<Object> appender = new AppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Initially the attached filters list should be empty
        List<Filter<Object>> initialList = appender.getCopyOfAttachedFiltersList();
        assertTrue("Initial filter list should be empty", initialList.isEmpty());

        // Add a mock filter
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);

        // After adding, the copy should contain exactly the added filter
        List<Filter<Object>> afterAddList = appender.getCopyOfAttachedFiltersList();
        assertThat(afterAddList, Matchers.hasSize(1));
        assertThat(afterAddList, Matchers.contains(mockFilter));

        // Modify the returned list and ensure it does not affect the internal state
        afterAddList.clear();
        List<Filter<Object>> afterClearList = appender.getCopyOfAttachedFiltersList();
        assertThat(afterClearList, Matchers.hasSize(1));
        assertThat(afterClearList, Matchers.contains(mockFilter));
    }
}

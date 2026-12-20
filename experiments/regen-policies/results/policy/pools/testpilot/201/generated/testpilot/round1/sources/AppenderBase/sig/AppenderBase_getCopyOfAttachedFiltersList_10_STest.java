package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link AppenderBase#getCopyOfAttachedFiltersList()}.
 */
public class AppenderBase_getCopyOfAttachedFiltersList_10_STest {

    /**
     * A minimal concrete implementation of {@link AppenderBase} so that we can
     * exercise the filter‑handling logic.
     */
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the filter management behaviour.
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create the appender and verify the initial state.
        TestAppender appender = new TestAppender();
        List<Filter<Object>> initialCopy = appender.getCopyOfAttachedFiltersList();
        assertTrue("Initially the filter list should be empty", initialCopy.isEmpty());

        // Act: add a mock filter and obtain a copy of the internal list.
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);
        appender.addFilter(mockFilter);
        List<Filter<Object>> firstCopy = appender.getCopyOfAttachedFiltersList();

        // Assert: the copy reflects the attached filter.
        assertThat("The copy should contain exactly one filter", firstCopy, Matchers.hasSize(1));
        assertSame("The filter in the copy should be the one we added", mockFilter, firstCopy.get(0));

        // Act: mutate the returned copy (clear it) and fetch a new copy.
        firstCopy.clear();
        List<Filter<Object>> secondCopy = appender.getCopyOfAttachedFiltersList();

        // Assert: the internal list was not affected by the mutation of the first copy.
        assertThat("After mutating the first copy, the appender should still report one filter",
                secondCopy, Matchers.hasSize(1));
        assertSame("The remaining filter should still be the mock we added", mockFilter, secondCopy.get(0));
    }
}

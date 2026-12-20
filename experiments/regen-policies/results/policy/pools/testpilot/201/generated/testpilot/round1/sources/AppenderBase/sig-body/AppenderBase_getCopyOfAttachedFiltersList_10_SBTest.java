package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderBase_getCopyOfAttachedFiltersList_10_SBTest {

    // Minimal concrete AppenderBase implementation for testing
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no-op for this test
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // Arrange: create appender and attach two mock filters
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // Act: obtain a copy of the attached filters list
        List<Filter<Object>> firstCopy = appender.getCopyOfAttachedFiltersList();

        // Assert: the copy contains the filters in insertion order
        assertThat(firstCopy, contains(filter1, filter2));

        // Modify the returned list and verify it does not affect the appender's internal list
        firstCopy.clear();
        List<Filter<Object>> secondCopy = appender.getCopyOfAttachedFiltersList();

        // The second copy should still contain the original filters
        assertThat(secondCopy, contains(filter1, filter2));

        // The two copies must be distinct instances
        assertNotSame(firstCopy, secondCopy);
    }
}

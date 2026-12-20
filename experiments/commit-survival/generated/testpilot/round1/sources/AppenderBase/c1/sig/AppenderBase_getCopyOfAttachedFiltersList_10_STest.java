package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderBase_getCopyOfAttachedFiltersList_10_STest {

    // Minimal concrete AppenderBase implementation for testing
    private static class TestAppender extends AppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // no‑op
        }
    }

    @Test
    public void testGetCopyOfAttachedFiltersList() {
        // ----- scenario 1: attached filters are returned in a copy -----
        TestAppender appender = new TestAppender();

        @SuppressWarnings("unchecked")
        Filter<String> filter1 = (Filter<String>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> filter2 = (Filter<String>) Mockito.mock(Filter.class);

        appender.addFilter(filter1);
        appender.addFilter(filter2);

        // First retrieval – should contain the two filters in order
        List<Filter<String>> copy1 = appender.getCopyOfAttachedFiltersList();
        assertThat(copy1, hasSize(2));
        assertThat(copy1.get(0), sameInstance(filter1));
        assertThat(copy1.get(1), sameInstance(filter2));

        // Mutate the returned list – this must NOT affect the appender's internal list
        copy1.clear();

        // Second retrieval – original filters must still be present
        List<Filter<String>> copy2 = appender.getCopyOfAttachedFiltersList();
        assertThat(copy2, hasSize(2));
        assertThat(copy2.get(0), sameInstance(filter1));
        assertThat(copy2.get(1), sameInstance(filter2));

        // ----- scenario 2: no filters attached – should return an empty list -----
        TestAppender emptyAppender = new TestAppender();
        List<Filter<String>> emptyCopy = emptyAppender.getCopyOfAttachedFiltersList();
        assertThat(emptyCopy, is(empty()));
    }
}

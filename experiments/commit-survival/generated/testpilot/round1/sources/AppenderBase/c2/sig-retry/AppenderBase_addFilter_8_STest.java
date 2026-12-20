package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link AppenderBase#addFilter(Filter)}.
 */
public class AppenderBase_addFilter_8_STest {

    @Test
    public void testAddFilter() {
        // Create a minimal concrete AppenderBase instance.
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – we only need the filter handling logic.
            }
        };

        // Give the appender a non‑null context so that the filter receives it.
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Initially there should be no attached filters.
        assertTrue("Filter list should be empty before adding",
                appender.getCopyOfAttachedFiltersList().isEmpty());

        // Mock a Filter<String>.
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = Mockito.mock(Filter.class);

        // Add the mock filter to the appender.
        appender.addFilter(mockFilter);

        // The filter list must now contain exactly the mock filter.
        assertThat("Filter list should contain one element after addFilter",
                appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));
        assertThat("The attached filter should be the same instance that was added",
                appender.getCopyOfAttachedFiltersList().get(0), Matchers.sameInstance(mockFilter));

        // Verify that the filter's context was set to the appender's context.
        Mockito.verify(mockFilter).setContext(context);
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_clearAllFilters_Test {

    private TestAppender<String> appender;

    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    @Mock
    private Filter<String> mockFilter3;

    @Mock
    private Filter<String> mockFilter4;

    /**
     * Minimal concrete subclass used only for testing.
     */
    private static class TestAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op for tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void clearAllFiltersRemovesPreviouslyAddedFilters() {
        // given: two filters are attached to the appender
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, beforeClear.size(), "Pre‑condition: the appender should contain the two added filters");
        // when: clearAllFilters is invoked
        appender.clearAllFilters();
        // then: the internal filter list must be empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearAllFilters() the filter list should be empty");
    }

    @Test
    void clearAllFiltersOnAppenderWithNoFiltersDoesNotThrow() {
        // given: an appender with no filters attached
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: the filter list should be empty");
        // when / then: invoking clearAllFilters must not throw any exception
        assertDoesNotThrow(() -> appender.clearAllFilters(), "clearAllFilters() should be safe to call when no filters are present");
    }

    @Test
    void clearAllFiltersRemovesThreeAddedFilters() {
        // given: three distinct filters are attached
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        appender.addFilter(mockFilter3);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(3, beforeClear.size(), "Pre‑condition: three filters should have been added");
        // when: clearAllFilters is called
        appender.clearAllFilters();
        // then: the filter list is empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearing, the filter list must be empty");
    }

    @Test
    void clearAllFiltersIsIdempotentWhenCalledTwice() {
        // given: two filters are attached
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: there should be two filters before clearing");
        // when: clearAllFilters is invoked twice
        appender.clearAllFilters();
        assertDoesNotThrow(() -> appender.clearAllFilters(), "Second call to clearAllFilters() must not throw");
        // then: the filter list remains empty
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After two clearAllFilters() calls the filter list should still be empty");
    }

    @Test
    void clearAllFiltersAllowsAddingNewFiltersAfterClear() {
        // given: three filters are added and then cleared
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        appender.addFilter(mockFilter3);
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: filter list should be empty after first clear");
        // when: a new filter is added after the clear
        appender.addFilter(mockFilter4);
        // then: only the newly added filter is present
        List<Filter<String>> afterAdd = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, afterAdd.size(), "Exactly one filter should be present after adding post‑clear");
        assertSame(mockFilter4, afterAdd.get(0), "The remaining filter must be the one added after clearAllFilters()");
    }

    @Test
    void clearAllFiltersDoesNotAffectStartedFlag() {
        // given: the appender is started
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // add a filter and clear it
        appender.addFilter(mockFilter1);
        appender.clearAllFilters();
        // then: the started flag is still true
        assertTrue(appender.isStarted(), "clearAllFilters() must not change the started state of the appender");
    }

    @Test
    void clearAllFiltersDoesNotChangeAppenderName() {
        // given: a specific name is set
        String expectedName = "MyTestAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName(), "Pre‑condition: appender name should be set correctly");
        // add a filter and clear it
        appender.addFilter(mockFilter1);
        appender.clearAllFilters();
        // then: the name remains unchanged
        assertEquals(expectedName, appender.getName(), "clearAllFilters() must not modify the appender's name");
    }
}

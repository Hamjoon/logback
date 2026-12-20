package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
// <-- added import
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender<String> appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op: only filter handling is exercised.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /* --------------------------------------------------------------
     * Helper method for reflection manipulation
     * -------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException(fieldName);
        }
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsEmptyListWhenNoFiltersAdded() {
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "The list should be empty when no filters have been added");
    }

    @Test
    void getCopyOfAttachedFiltersList_reflectsAddedFilters(@Mock Filter<String> filter1, @Mock Filter<String> filter2) {
        appender.addFilter(filter1);
        appender.addFilter(filter2);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(copy, "The returned list should never be null");
        assertEquals(2, copy.size(), "The list size should match the number of added filters");
        assertSame(filter1, copy.get(0), "First filter should be filter1");
        assertSame(filter2, copy.get(1), "Second filter should be filter2");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsACopyNotTheInternalList(@Mock Filter<String> filter) {
        appender.addFilter(filter);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        copy.clear();
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, secondCopy.size(), "Modifying the returned list must not affect the appender's internal filter list");
        assertSame(filter, secondCopy.get(0), "The original filter must still be present");
    }

    @Test
    void clearAllFilters_afterAddingFilters_returnsEmptyList(@Mock Filter<String> f1, @Mock Filter<String> f2) {
        appender.addFilter(f1);
        appender.addFilter(f2);
        assertFalse(appender.getCopyOfAttachedFiltersList().isEmpty(), "pre‑condition");
        appender.clearAllFilters();
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertNotNull(copy);
        assertTrue(copy.isEmpty(), "All filters should have been cleared");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsDistinctInstancesOnEachCall(@Mock Filter<String> filter) {
        appender.addFilter(filter);
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        assertNotSame(first, second, "Each call must return a fresh list instance");
        assertEquals(first, second, "Contents should be equal");
    }

    @Test
    void snapshotBehavior_afterSubsequentAdditions(@Mock Filter<String> filterA, @Mock Filter<String> filterB) {
        appender.addFilter(filterA);
        List<Filter<String>> snapshot1 = appender.getCopyOfAttachedFiltersList();
        appender.addFilter(filterB);
        List<Filter<String>> snapshot2 = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, snapshot1.size(), "First snapshot should contain only filterA");
        assertSame(filterA, snapshot1.get(0));
        assertEquals(2, snapshot2.size(), "Second snapshot should contain both filters");
        assertSame(filterA, snapshot2.get(0));
        assertSame(filterB, snapshot2.get(1));
    }

    @Test
    void copyRemainsUnchangedAfterClearAllFilters(@Mock Filter<String> filterA) {
        appender.addFilter(filterA);
        List<Filter<String>> beforeClear = appender.getCopyOfAttachedFiltersList();
        appender.clearAllFilters();
        List<Filter<String>> afterClear = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size(), "Copy taken before clear must retain the filter");
        assertSame(filterA, beforeClear.get(0));
        assertTrue(afterClear.isEmpty(), "Copy taken after clear must be empty");
    }

    @Test
    void duplicateFilterInstances_arePreserved(@Mock Filter<String> filterA) {
        appender.addFilter(filterA);
        appender.addFilter(filterA);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size(), "Both duplicate entries should be present");
        assertSame(filterA, copy.get(0));
        assertSame(filterA, copy.get(1));
    }

    @Test
    void returnedListIsMutableAndIndependentFromInternalList(@Mock Filter<String> filterA) {
        appender.addFilter(filterA);
        List<Filter<String>> externalCopy = appender.getCopyOfAttachedFiltersList();
        Filter<String> extra = mock(Filter.class);
        externalCopy.add(extra);
        List<Filter<String>> internalCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, internalCopy.size(), "Internal list should still contain only the original filter");
        assertSame(filterA, internalCopy.get(0));
        assertEquals(2, externalCopy.size(), "External list reflects the mutation");
    }

    @Test
    void copyReflectsFiltersAddedAfterStart(@Mock Filter<String> filterA, @Mock Filter<String> filterB) {
        appender.start();
        appender.addFilter(filterA);
        appender.addFilter(filterB);
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertEquals(2, copy.size());
        assertSame(filterA, copy.get(0));
        assertSame(filterB, copy.get(1));
    }

    @Test
    void concurrentModificationDuringCopy_throwsConcurrentModificationException() throws Exception {
        FilterAttachableImpl<String> mockFai = mock(FilterAttachableImpl.class);
        when(mockFai.getCopyOfAttachedFiltersList()).thenThrow(new ConcurrentModificationException());
        setPrivateField(appender, "fai", mockFai);
        assertThrows(ConcurrentModificationException.class, () -> appender.getCopyOfAttachedFiltersList(), "Expected ConcurrentModificationException due to concurrent modification simulation");
    }

    @Test
    void internalFilterAttachableIsNull_throwsNullPointerException() throws Exception {
        setPrivateField(appender, "fai", null);
        assertThrows(NullPointerException.class, () -> appender.getCopyOfAttachedFiltersList(), "Calling getCopyOfAttachedFiltersList() with a null internal FilterAttachableImpl should throw NPE");
    }
}

package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_addFilter_Test {

    /**
     * Instance under test
     */
    private FilterAttachableImpl<String> filterAttachable;

    /**
     * A mock filter that will be added
     */
    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    /**
     * Simple concrete {@link Filter} implementation that carries an identifier.
     * The {@code decide} method is irrelevant for addFilter tests, so it
     * returns {@code null}.
     */
    private static class TestFilter extends Filter<String> {

        private final int id;

        TestFilter(int id) {
            this.id = id;
        }

        @Override
        public FilterReply decide(String event) {
            // Not used in addFilter tests.
            return null;
        }

        @Override
        public String toString() {
            return "TestFilter{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so that tests are isolated.
        filterAttachable = new FilterAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no state leaks between tests.
        filterAttachable = null;
    }

    @Test
    void addFilter_singleFilter_isStoredInList() {
        // given: a fresh FilterAttachableImpl and a mock filter (mockFilter1)
        // when: the filter is added
        filterAttachable.addFilter(mockFilter1);
        // then: the internal list should contain exactly that filter
        List<Filter<String>> attached = filterAttachable.getCopyOfAttachedFiltersList();
        assertNotNull(attached, "The returned list must not be null");
        assertEquals(1, attached.size(), "Exactly one filter should be attached");
        assertSame(mockFilter1, attached.get(0), "The attached filter should be the one that was added");
    }

    @Test
    void addFilter_multipleFilters_areStoredInInsertionOrder() {
        // given: two distinct mock filters
        // when: both filters are added sequentially
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        // then: the list should contain both filters in the order they were added
        List<Filter<String>> attached = filterAttachable.getCopyOfAttachedFiltersList();
        assertNotNull(attached, "The returned list must not be null");
        assertEquals(2, attached.size(), "Two filters should be attached");
        assertSame(mockFilter1, attached.get(0), "First filter should be mockFilter1");
        assertSame(mockFilter2, attached.get(1), "Second filter should be mockFilter2");
    }

    @Test
    @DisplayName("addFilter – adding a null filter stores a null entry")
    void addFilter_nullFilter_isStoredAsNull() {
        // when: add a null filter
        filterAttachable.addFilter(null);
        // then: the internal list contains a single null element
        List<Filter<String>> attached = filterAttachable.getCopyOfAttachedFiltersList();
        assertNotNull(attached, "Returned list must not be null");
        assertEquals(1, attached.size(), "List size should be 1 after adding null");
        assertNull(attached.get(0), "The sole element should be null");
    }

    @Test
    @DisplayName("addFilter – three distinct TestFilter instances retain order")
    void addFilter_threeFilters_preserveExactOrder() {
        // given: three concrete TestFilter instances
        TestFilter filterA = new TestFilter(1);
        TestFilter filterB = new TestFilter(2);
        TestFilter filterC = new TestFilter(3);
        // when: add them sequentially
        filterAttachable.addFilter(filterA);
        filterAttachable.addFilter(filterB);
        filterAttachable.addFilter(filterC);
        // then: list size is 3 and order matches insertion order
        List<Filter<String>> attached = filterAttachable.getCopyOfAttachedFiltersList();
        assertNotNull(attached, "Returned list must not be null");
        assertEquals(3, attached.size(), "Three filters should be attached");
        assertSame(filterA, attached.get(0), "First element should be filterA (id=1)");
        assertSame(filterB, attached.get(1), "Second element should be filterB (id=2)");
        assertSame(filterC, attached.get(2), "Third element should be filterC (id=3)");
    }

    @Test
    @DisplayName("addFilter – copy‑on‑write: previously obtained list remains unchanged")
    void addFilter_copyOnWrite_semanticsVerified() {
        // given: add first filter and capture a snapshot
        TestFilter filterA = new TestFilter(4);
        filterAttachable.addFilter(filterA);
        List<Filter<String>> firstCopy = filterAttachable.getCopyOfAttachedFiltersList();
        // when: add a second filter
        TestFilter filterB = new TestFilter(5);
        filterAttachable.addFilter(filterB);
        List<Filter<String>> secondCopy = filterAttachable.getCopyOfAttachedFiltersList();
        // then: first snapshot still reflects only the first filter
        assertEquals(1, firstCopy.size(), "First copy should retain size 1");
        assertSame(filterA, firstCopy.get(0), "First copy should contain only filterA");
        // and: second snapshot reflects both filters in correct order
        assertEquals(2, secondCopy.size(), "Second copy should have size 2 after second addition");
        assertSame(filterA, secondCopy.get(0), "Second copy first element should be filterA");
        assertSame(filterB, secondCopy.get(1), "Second copy second element should be filterB");
    }
}

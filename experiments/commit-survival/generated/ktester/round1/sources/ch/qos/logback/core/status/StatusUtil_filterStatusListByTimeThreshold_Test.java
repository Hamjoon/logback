package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_filterStatusListByTimeThreshold_Test {

    /**
     * The raw list that will be populated before each test.
     */
    private List<Status> rawList;

    /**
     * Minimal concrete {@link Status} implementation used for tests that need
     * real objects (e.g. large‑list handling). All other methods return default
     * values because the filter only cares about {@link #getTimestamp()}.
     */
//     private static class SimpleStatus implements Status {

        private final long timestamp;

        SimpleStatus(long timestamp) {
            this.timestamp = timestamp;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        // -----------------------------------------------------------------
        // Stub implementations – they are never called by the method under test.
        // -----------------------------------------------------------------
        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public String getMessage() {
            return null;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public String getOrigin() {
            return null;
        }

        @Override
        public void add(Status status) {
            // no‑op
        }

//         @Override
//         public List<Status> getStatusList() {
//             return Collections.emptyList();
//         }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

//         @Override
//         public void remove(Status status) {
//             // no‑op
//         }
    }

    /**
     * {@link Status} implementation whose {@code getTimestamp()} deliberately
     * throws an {@link IllegalStateException}. Used to verify exception propagation.
     */
//     private static class BadStatus implements Status {

        @Override
        public long getTimestamp() {
            throw new IllegalStateException("BadStatus cannot provide a timestamp");
        }

        // Stub the rest – they are never invoked.
        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public String getMessage() {
            return null;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public String getOrigin() {
            return null;
        }

        @Override
        public void add(Status status) {
            // no‑op
        }

//         @Override
//         public List<Status> getStatusList() {
//             return Collections.emptyList();
//         }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

//         @Override
//         public void remove(Status status) {
//             // no‑op
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for every test to avoid cross‑test contamination.
        rawList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        rawList.clear();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Mixed timestamps – only >= 2000 are kept.
        Arguments.of(List.of(new SimpleStatus(1000L), new SimpleStatus(2000L), new SimpleStatus(3000L)), 2000L, List.of(new SimpleStatus(2000L), new SimpleStatus(3000L))), // All timestamps above threshold – result identical to input.
        Arguments.of(List.of(new SimpleStatus(5000L), new SimpleStatus(6000L)), 4000L, List.of(new SimpleStatus(5000L), new SimpleStatus(6000L))), // All timestamps below threshold – empty result.
        Arguments.of(List.of(new SimpleStatus(100L), new SimpleStatus(200L), new SimpleStatus(300L)), 1000L, Collections.emptyList()), // Empty input list – always empty result.
        Arguments.of(Collections.emptyList(), 0L, Collections.emptyList()), // Exact match (timestamp == threshold) – should be retained.
        Arguments.of(List.of(new SimpleStatus(0L), new SimpleStatus(0L)), 0L, List.of(new SimpleStatus(0L), new SimpleStatus(0L))));
    }

    private static List<Status> generateStatuses(long start, long step, int count) {
        List<Status> list = new ArrayList<>(count + 1);
        for (int i = 0; i <= count; i++) {
            list.add(new SimpleStatus(start + i * step));
        }
        return list;
    }

    @Test
    void filterWithEmptyListReturnsEmptyList() {
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 1_000L);
        assertTrue(filtered.isEmpty(), "Filtering an empty list should return an empty list");
    }

    @Test
    void filterKeepsOnlyStatusesWithTimestampGreaterOrEqualThreshold() {
        // Arrange – create three mock Status objects with controlled timestamps.
        Status statusBelow = mock(Status.class);
        when(statusBelow.getTimestamp()).thenReturn(500L);
        Status statusEqual = mock(Status.class);
        when(statusEqual.getTimestamp()).thenReturn(1_000L);
        Status statusAbove = mock(Status.class);
        when(statusAbove.getTimestamp()).thenReturn(1_500L);
        // Add them to the raw list in a known order.
        rawList.add(statusBelow);
        rawList.add(statusAbove);
        rawList.add(statusEqual);
        long threshold = 1_000L;
        // Act
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        // Assert – only the statuses with timestamp >= threshold should be present,
        // preserving their original order.
        assertEquals(2, filtered.size(), "Two statuses should meet the threshold");
        assertSame(statusAbove, filtered.get(0), "First retained status should be the one with timestamp 1500");
        assertSame(statusEqual, filtered.get(1), "Second retained status should be the one with timestamp 1000");
    }

    @Test
    void filterDoesNotModifyOriginalList() {
        // Arrange – a single status that meets the threshold.
        Status status = mock(Status.class);
        when(status.getTimestamp()).thenReturn(2_000L);
        rawList.add(status);
        // Act
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 1_000L);
        // Assert – the original list should remain unchanged.
        assertEquals(1, rawList.size(), "Original list size must stay unchanged");
        assertSame(status, rawList.get(0), "Original list element must be the same instance");
        assertEquals(1, filtered.size(), "Filtered list should contain the matching status");
    }

    @Test
    void filterAllBelowThresholdReturnsEmpty() {
        // Arrange – three statuses all below the threshold.
        for (long ts = 100L; ts <= 300L; ts += 100L) {
            Status s = mock(Status.class);
            when(s.getTimestamp()).thenReturn(ts);
            rawList.add(s);
        }
        // Act
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 500L);
        // Assert
        assertTrue(filtered.isEmpty(), "All timestamps are below the threshold, so result must be empty");
    }

    @Test
    void filterAllAboveThresholdReturnsAll() {
        // Arrange – three statuses all above the threshold.
        for (long ts = 1_000L; ts <= 3_000L; ts += 1_000L) {
            Status s = mock(Status.class);
            when(s.getTimestamp()).thenReturn(ts);
            rawList.add(s);
        }
        // Act
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 500L);
        // Assert
        assertEquals(3, filtered.size(), "All statuses meet the threshold, so all should be returned");
        assertIterableEquals(rawList, filtered, "The filtered list should preserve the original order");
    }

    @ParameterizedTest(name = "[{index}] rawList size={0}, threshold={1}")
    @MethodSource("basicFunctionalityProvider")
    void filterStatusListByTimeThreshold_basicFunctionality(List<Status> input, long threshold, List<Status> expected) {
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(input, threshold);
        // Verify size first for a clearer error message.
        assertEquals(expected.size(), result.size(), () -> "Result size differs. Expected " + expected.size() + " but got " + result.size());
        // Compare timestamps element‑wise (the concrete class stores the timestamp).
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i).getTimestamp(), result.get(i).getTimestamp(), "Timestamp at index " + i + " does not match");
        }
    }

    @Test
    void filterStatusListByTimeThreshold_nullList_throwsNPE() {
        assertThrows(NullPointerException.class, () -> StatusUtil.filterStatusListByTimeThreshold(null, 1000L), "Passing a null list should throw NullPointerException");
    }

    @Test
    void filterStatusListByTimeThreshold_extremeTimestamps() {
        Status positive = mock(Status.class);
        when(positive.getTimestamp()).thenReturn(Long.MAX_VALUE);
        Status negative = mock(Status.class);
        when(negative.getTimestamp()).thenReturn(Long.MIN_VALUE);
        rawList.add(positive);
        rawList.add(negative);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 0L);
        assertEquals(1, filtered.size(), "Only the non‑negative timestamp should survive");
        assertSame(positive, filtered.get(0), "The retained element must be the positive one");
    }

    @Test
    void filterStatusListByTimeThreshold_negativeThreshold() {
        Status below = mock(Status.class);
        when(below.getTimestamp()).thenReturn(-500L);
        Status above = mock(Status.class);
        when(above.getTimestamp()).thenReturn(-100L);
        rawList.add(below);
        rawList.add(above);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, -300L);
        assertEquals(1, filtered.size(), "Only the status >= -300 should be kept");
        assertSame(above, filtered.get(0), "The retained status should be the one with -100 timestamp");
    }

    @Test
    void filterStatusListByTimeThreshold_containsNullElement_throwsNPE() {
        rawList.add(new SimpleStatus(1000L));
        // deliberate null entry
        rawList.add(null);
        rawList.add(new SimpleStatus(2000L));
        assertThrows(NullPointerException.class, () -> StatusUtil.filterStatusListByTimeThreshold(rawList, 500L), "A null element inside the list should cause NPE when accessed");
    }

    @Test
    void filterStatusListByTimeThreshold_thresholdEqualsLongMaxValue() {
        Status max = new SimpleStatus(Long.MAX_VALUE);
        Status low = new SimpleStatus(0L);
        rawList.add(low);
        rawList.add(max);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, Long.MAX_VALUE);
        assertEquals(1, filtered.size(), "Only the status with Long.MAX_VALUE timestamp should match");
        assertSame(max, filtered.get(0), "The retained status must be the one with Long.MAX_VALUE");
    }

    @Test
    void filterStatusListByTimeThreshold_thresholdEqualsLongMinValue() {
        rawList.addAll(List.of(new SimpleStatus(-10L), new SimpleStatus(0L), new SimpleStatus(10L)));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, Long.MIN_VALUE);
        assertEquals(3, filtered.size(), "All entries should be kept when threshold is Long.MIN_VALUE");
        assertIterableEquals(rawList, filtered, "Order must be preserved");
    }

    @Test
    void filterStatusListByTimeThreshold_duplicateEntriesRetained() {
        Status first = mock(Status.class);
        when(first.getTimestamp()).thenReturn(500L);
        Status second = mock(Status.class);
        when(second.getTimestamp()).thenReturn(500L);
        Status third = mock(Status.class);
        when(third.getTimestamp()).thenReturn(1000L);
        rawList.addAll(List.of(first, second, third));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 500L);
        assertEquals(3, filtered.size(), "All three statuses meet the threshold");
        assertSame(first, filtered.get(0));
        assertSame(second, filtered.get(1));
        assertSame(third, filtered.get(2));
    }

    @Test
    void filterStatusListByTimeThreshold_returnsNewListDoesNotAffectOriginal() {
        Status status = new SimpleStatus(1500L);
        rawList.add(status);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, 1000L);
        assertEquals(1, filtered.size(), "Filtered list should contain the matching status");
        assertEquals(1, rawList.size(), "Original list must stay unchanged");
        // Mutate the filtered list and verify the original stays the same.
        filtered.clear();
        assertEquals(1, rawList.size(), "Clearing the filtered list must not affect the original list");
    }

    @Test
    void filterStatusListByTimeThreshold_largeList() {
        // generateStatuses(0L, 1L, 1000) => timestamps 0..1000 (inclusive) => 1001 elements
        List<Status> largeList = generateStatuses(0L, 1L, 1000);
        rawList.addAll(largeList);
        long threshold = 500L;
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        // Expected timestamps: 500..1000 inclusive => 501 elements
        assertEquals(501, filtered.size(), "Filtered list should contain 501 elements");
        // Verify first and last timestamps to be sure.
        assertEquals(500L, filtered.get(0).getTimestamp(), "First element should have timestamp 500");
        assertEquals(1000L, filtered.get(filtered.size() - 1).getTimestamp(), "Last element should have timestamp 1000");
    }

    @Test
    void filterStatusListByTimeThreshold_statusThrowsException_propagates() {
        rawList.add(new BadStatus());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> StatusUtil.filterStatusListByTimeThreshold(rawList, 0L), "Exception from getTimestamp() must propagate");
        assertEquals("BadStatus cannot provide a timestamp", thrown.getMessage());
    }
}
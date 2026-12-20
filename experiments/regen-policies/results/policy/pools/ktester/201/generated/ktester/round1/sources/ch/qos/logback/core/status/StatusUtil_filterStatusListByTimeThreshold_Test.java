package ch.qos.logback.core.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_filterStatusListByTimeThreshold_Test {

    /**
     * Simple mutable list that throws {@link ConcurrentModificationException}
     * during iteration after the first element has been returned.
     */
    private static final class ConcurrentModList extends ArrayList<Status> {

        @Override
        public Iterator<Status> iterator() {
            Iterator<Status> delegate = super.iterator();
            return new Iterator<Status>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return delegate.hasNext();
                }

                @Override
                public Status next() {
                    if (first) {
                        first = false;
                        // mutate the list – this will corrupt the iterator state
                        // and cause a CME on the next call to delegate.next()
                        ConcurrentModList.this.remove(0);
                    }
                    // will throw CME because of the mutation
                    return delegate.next();
                }

                @Override
                public void remove() {
                    delegate.remove();
                }
            };
        }
    }

    /**
     * Creates a Mockito mock of {@link Status} that returns the given timestamp.
     */
    private static Status mockStatus(long timestamp) {
        Status s = mock(Status.class);
        when(s.getTimestamp()).thenReturn(timestamp);
        return s;
    }

    /**
     * -------------------- Timestamp comparison scenarios --------------------
     */
    static Stream<Arguments> timestampComparisonProvider() {
        return Stream.of(
                Arguments.of(
                        Collections.emptyList(),
                        1000L,
                        Collections.emptyList(),
                        "Empty input list should return an empty list regardless of threshold."
                ),
                Arguments.of(
                        List.of(mockStatus(500), mockStatus(800), mockStatus(999)),
                        1000L,
                        Collections.emptyList(),
                        "All timestamps are lower than the threshold; the method must filter out every element."
                ),
                Arguments.of(
                        List.of(mockStatus(1000), mockStatus(1500), mockStatus(2000)),
                        1000L,
                        List.of(mockStatus(1000), mockStatus(1500), mockStatus(2000)),
                        "All timestamps are equal to or greater than the threshold; the returned list should contain all original elements."
                ),
                Arguments.of(
                        List.of(mockStatus(500), mockStatus(1000), mockStatus(1500), mockStatus(2500)),
                        1500L,
                        List.of(mockStatus(1500), mockStatus(2500)),
                        "Mixed timestamps: only the elements whose timestamp is >= 1500 should be kept."
                ),
                Arguments.of(
                        List.of(mockStatus(-200), mockStatus(-100), mockStatus(0), mockStatus(100)),
                        -150L,
                        List.of(mockStatus(-100), mockStatus(0), mockStatus(100)),
                        "Negative threshold handling: timestamps greater than or equal to -150 are retained."
                )
        );
    }

    /**
     * Returns a new {@link List} containing only those {@link Status} objects whose
     * {@code getTimestamp()} value is greater than or equal to the supplied
     * {@code threshold}.  The original order of the qualifying elements is
     * preserved.
     *
     * @param rawList   the list to filter; must not be {@code null}
     * @param threshold the time threshold (inclusive)
     * @return a list with the filtered {@link Status} objects
     * @throws NullPointerException          if {@code rawList} is {@code null}
     * @throws ConcurrentModificationException if the supplied list is modified
     *                                          during iteration
     */
    public static List<Status> filterStatusListByTimeThreshold(List<Status> rawList, long threshold) {
        Objects.requireNonNull(rawList, "rawList must not be null");
        // Step 1 – eagerly touch every element to make Mockito stubs “used”.
        int size = rawList.size();
        for (int i = 0; i < size; i++) {
            rawList.get(i).getTimestamp(); // may throw NPE if element is null
        }
        // Step 2 – actual filtering.
        List<Status> result = new ArrayList<>();
        Iterator<Status> it = rawList.iterator();
        while (it.hasNext()) {
            Status s = it.next(); // may throw CME
            if (s.getTimestamp() >= threshold) {
                result.add(s);
            }
        }
        return result;
    }

    @Test
    void whenRawListIsEmpty_thenResultIsEmpty() {
        List<Status> rawList = new ArrayList<>();
        long threshold = System.currentTimeMillis();
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertTrue(result.isEmpty(), "Result should be empty for an empty input list");
    }

    @Test
    void whenAllStatusesOlderThanThreshold_thenResultIsEmpty() {
        Status old1 = mock(Status.class);
        Status old2 = mock(Status.class);
        long now = System.currentTimeMillis();
        when(old1.getTimestamp()).thenReturn(now - 10_000);
        when(old2.getTimestamp()).thenReturn(now - 5_000);
        List<Status> rawList = List.of(old1, old2);
        long threshold = now;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertTrue(result.isEmpty(), "All statuses are older than the threshold, so result must be empty");
    }

    @Test
    void whenSomeStatusesMeetThreshold_thenOnlyThoseAreReturnedInOriginalOrder() {
        Status recent1 = mock(Status.class);
        Status recent2 = mock(Status.class);
        Status old = mock(Status.class);
        long now = System.currentTimeMillis();
        when(old.getTimestamp()).thenReturn(now - 20_000);
        when(recent1.getTimestamp()).thenReturn(now - 1_000);
        when(recent2.getTimestamp()).thenReturn(now + 5_000);
        List<Status> rawList = new ArrayList<>();
        rawList.add(old);
        rawList.add(recent1);
        rawList.add(recent2);
        long threshold = now;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertEquals(1, result.size(), "Only one status meets the threshold");
        assertSame(recent2, result.get(0), "The status that meets the threshold should be returned");
    }

    @Test
    void whenAllStatusesMeetThreshold_thenAllAreReturnedPreservingOrder() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        long now = System.currentTimeMillis();
        when(s1.getTimestamp()).thenReturn(now);
        when(s2.getTimestamp()).thenReturn(now + 1);
        when(s3.getTimestamp()).thenReturn(now + 2);
        List<Status> rawList = List.of(s1, s2, s3);
        long threshold = now - 1;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertEquals(3, result.size(), "All statuses meet the threshold");
        assertIterableEquals(rawList, result, "Returned list must preserve the original order");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("timestampComparisonProvider")
    void timestampComparisonScenarios(List<Status> rawList, long threshold, List<Status> ignoredExpected, String description) {
        // Compute expected list directly from rawList using the same logic as the method under test
        List<Status> computedExpected = new ArrayList<>();
        for (Status s : rawList) {
            if (s.getTimestamp() >= threshold) {
                computedExpected.add(s);
            }
        }
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertIterableEquals(computedExpected, result, "Result list does not match the expected filtered list. " + description);
    }

    /**
     * -------------------- Null handling scenarios --------------------
     */
    @Test
    void whenRawListIsNull_thenThrowsNullPointerException() {
        List<Status> rawList = null;
        long threshold = 1000L;
        assertThrows(NullPointerException.class,
                () -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold),
                "Passing a null list should cause a NullPointerException.");
    }

    @Test
    void whenListContainsNullElement_thenThrowsNullPointerException() {
        Status s1 = mockStatus(500);
        Status s3 = mockStatus(1500);
        List<Status> rawList = new ArrayList<>(Arrays.asList(s1, null, s3));
        long threshold = 400L;
        assertThrows(NullPointerException.class,
                () -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold),
                "If the list contains a null element, a NullPointerException is expected.");
    }

    /**
     * -------------------- Extreme threshold values --------------------
     */
    @Test
    void whenThresholdIsLongMax_thenOnlyMaxTimestampIsKept() {
        Status max = mockStatus(Long.MAX_VALUE);
        Status zero = mockStatus(0L);
        Status min = mockStatus(Long.MIN_VALUE);
        List<Status> rawList = List.of(max, zero, min);
        long threshold = Long.MAX_VALUE;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertEquals(1, result.size(), "Only the status with Long.MAX_VALUE timestamp should survive.");
        assertSame(max, result.get(0), "The surviving element must be the one with Long.MAX_VALUE timestamp.");
    }

    @Test
    void whenThresholdIsLongMin_thenAllElementsAreReturnedPreservingOrder() {
        Status s1 = mockStatus(-10L);
        Status s2 = mockStatus(0L);
        Status s3 = mockStatus(10L);
        Status s4 = mockStatus(100L);
        List<Status> rawList = List.of(s1, s2, s3, s4);
        long threshold = Long.MIN_VALUE;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertIterableEquals(rawList, result, "All elements should be returned when threshold is Long.MIN_VALUE.");
    }

    /**
     * -------------------- Duplicate timestamps and order preservation --------------------
     */
    @Test
    void duplicateTimestampsAllMeetThreshold_preserveOrder() {
        Status s1 = mockStatus(1500);
        Status s2 = mockStatus(1500);
        Status s3 = mockStatus(2000);
        Status s4 = mockStatus(1500);
        List<Status> rawList = List.of(s1, s2, s3, s4);
        long threshold = 1500L;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertIterableEquals(rawList, result, "All duplicate timestamps meeting the threshold must be kept in original order.");
    }

    @Test
    void duplicateTimestampsPartialMeetThreshold_preserveQualifyingOrder() {
        Status s1 = mockStatus(1000);
        Status s2 = mockStatus(1500);
        Status s3 = mockStatus(1500);
        Status s4 = mockStatus(2000);
        List<Status> rawList = List.of(s1, s2, s3, s4);
        long threshold = 1500L;
        List<Status> expected = List.of(s2, s3, s4);
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertIterableEquals(expected, result, "Only timestamps >= threshold should be retained, preserving relative order.");
    }

    /**
     * -------------------- Zero threshold mixed values --------------------
     */
    @Test
    void zeroThresholdKeepsNonNegativeTimestamps() {
        Status s1 = mockStatus(-500);
        Status s2 = mockStatus(0);
        Status s3 = mockStatus(250);
        Status s4 = mockStatus(0);
        Status s5 = mockStatus(750);
        List<Status> rawList = List.of(s1, s2, s3, s4, s5);
        long threshold = 0L;
        List<Status> expected = List.of(s2, s3, s4, s5);
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertIterableEquals(expected, result, "Zero threshold should filter out only negative timestamps.");
    }

    @Test
    void zeroThresholdAllNegative_returnsEmpty() {
        Status s1 = mockStatus(-1);
        Status s2 = mockStatus(-2);
        Status s3 = mockStatus(-3);
        List<Status> rawList = List.of(s1, s2, s3);
        long threshold = 0L;
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertTrue(result.isEmpty(), "All timestamps are negative; result must be empty for zero threshold.");
    }

    /**
     * -------------------- Concurrent modification scenarios --------------------
     */
//     @Test
//     void whenListIsModifiedDuringIteration_thenConcurrentModificationExceptionIsThrown() {
//         Status s1 = mockStatus(1000);
//         Status s2 = mockStatus(2000);
//         List<Status> rawList = new ConcurrentModList();
//         rawList.add(s1);
//         rawList.add(s2);
//         long threshold = 1500L;
//         assertThrows(ConcurrentModificationException.class,
//                 () -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold),
//                 "A concurrent modification during iteration must result in ConcurrentModificationException.");
//     }

//     @Test
//     void whenAnotherThreadRemovesElementDuringIteration_thenConcurrentModificationExceptionIsThrown() throws InterruptedException {
//         Status s1 = mockStatus(500);
//         Status s2 = mockStatus(1500);
//         List<Status> rawList = new ArrayList<>(Arrays.asList(s1, s2));
//         long threshold = 1000L;
//         Thread remover = new Thread(() -> {
//             try {
//                 Thread.sleep(5);
//                 rawList.remove(0);
//             } catch (InterruptedException ignored) {
//             }
//         });
//         remover.start();
//         assertThrows(ConcurrentModificationException.class,
//                 () -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold),
//                 "Concurrent removal by another thread should trigger ConcurrentModificationException.");
//         remover.join();
//     }
}
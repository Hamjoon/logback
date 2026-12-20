package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_filterStatusListByTimeThreshold_Test {

    /**
     * A reusable list that can be cleared/filled in each test.
     */
    private List<Status> rawList;

    @BeforeEach
    void setupBeforeEach() {
        rawList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover state leaks between tests.
        rawList.clear();
    }

    /**
     * Helper to create a {@link Status} mock that returns the supplied timestamp.
     *
     * @param timestamp the value that {@code getTimestamp()} should return
     * @return a mocked {@link Status}
     */
    private static Status mockStatusWithTimestamp(long timestamp) {
        Status status = mock(Status.class);
        // The filter logic only cares about the timestamp, so we only stub that method.
        when(status.getTimestamp()).thenReturn(timestamp);
        return status;
    }

    @Test
    void filterWithEmptyListReturnsEmptyList() {
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(Collections.emptyList(), System.currentTimeMillis());
        assertTrue(filtered.isEmpty(), "Filtering an empty list should yield an empty list");
    }

    @Test
    void filterWhenAllTimestampsBelowThresholdReturnsEmptyList() {
        long now = System.currentTimeMillis();
        // All timestamps are older than the threshold (now + 1000)
        rawList.add(mockStatusWithTimestamp(now - 10_000));
        rawList.add(mockStatusWithTimestamp(now - 5_000));
        rawList.add(mockStatusWithTimestamp(now - 1));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, now + 1_000);
        assertTrue(filtered.isEmpty(), "All elements are older than the threshold, list should be empty");
    }

    @Test
    void filterWhenAllTimestampsAboveOrEqualThresholdReturnsSameList() {
        long threshold = 1_000L;
        rawList.add(mockStatusWithTimestamp(1_000L));
        rawList.add(mockStatusWithTimestamp(2_000L));
        rawList.add(mockStatusWithTimestamp(3_000L));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertEquals(rawList.size(), filtered.size(), "All elements meet the threshold, size must match");
        assertTrue(filtered.containsAll(rawList), "Filtered list should contain all original elements");
    }

    @Test
    void filterSelectivelyKeepsOnlyElementsWithTimestampGreaterOrEqualThreshold() {
        long threshold = 5_000L;
        // below
        Status s1 = mockStatusWithTimestamp(1_000L);
        // equal
        Status s2 = mockStatusWithTimestamp(5_000L);
        // above
        Status s3 = mockStatusWithTimestamp(7_500L);
        // below
        Status s4 = mockStatusWithTimestamp(4_999L);
        rawList.add(s1);
        rawList.add(s2);
        rawList.add(s3);
        rawList.add(s4);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        // Expected: s2 and s3
        assertEquals(2, filtered.size(), "Exactly two elements should survive the filter");
        assertTrue(filtered.contains(s2), "Element with timestamp equal to threshold must be kept");
        assertTrue(filtered.contains(s3), "Element with timestamp greater than threshold must be kept");
        assertFalse(filtered.contains(s1), "Element below threshold must be discarded");
        assertFalse(filtered.contains(s4), "Element below threshold must be discarded");
    }

    @Test
    void originalListIsNotModifiedByFilterMethod() {
        long threshold = 10L;
        Status s1 = mockStatusWithTimestamp(5L);
        Status s2 = mockStatusWithTimestamp(15L);
        rawList.add(s1);
        rawList.add(s2);
        List<Status> copyBefore = new ArrayList<>(rawList);
        StatusUtil.filterStatusListByTimeThreshold(rawList, threshold);
        assertEquals(copyBefore, rawList, "The original list must remain unchanged after filtering");
    }

    @Test
    @DisplayName("filterStatusListByTimeThreshold throws NPE when rawList is null")
    void testFilterStatusListByTimeThreshold_NullRawList() {
        // Arrange
        List<Status> nullList = null;
        long anyThreshold = 0L;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> StatusUtil.filterStatusListByTimeThreshold(nullList, anyThreshold), "Passing a null rawList should cause a NullPointerException");
    }

    @Test
    @DisplayName("filterStatusListByTimeThreshold throws NPE when list contains a null element")
    void testFilterStatusListByTimeThreshold_NullElementInList() {
        // Arrange
        // a single null element
        rawList.add(null);
        long threshold = 1_234_567_890L;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> StatusUtil.filterStatusListByTimeThreshold(rawList, threshold), "When the rawList contains a null element, a NullPointerException should be thrown");
    }
}

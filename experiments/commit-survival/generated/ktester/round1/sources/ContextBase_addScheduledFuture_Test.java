package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_addScheduledFuture_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal structures.
        context = new ContextBase();
    }

    @Test
    void scheduledFuturesInitiallyEmpty() {
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertNotNull(futures, "The returned list should never be null");
        assertTrue(futures.isEmpty(), "Scheduled futures list should be empty before any addition");
    }

    @Test
    void addSingleScheduledFuture(@Mock ScheduledFuture<?> mockFuture) {
        // Act
        context.addScheduledFuture(mockFuture);
        // Assert
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "Exactly one future should have been added");
        assertSame(mockFuture, futures.get(0), "The stored future should be the same instance that was added");
    }

    @Test
    void addMultipleScheduledFutures(@Mock ScheduledFuture<?> mockFuture1, @Mock ScheduledFuture<?> mockFuture2) {
        // Act
        context.addScheduledFuture(mockFuture1);
        context.addScheduledFuture(mockFuture2);
        // Assert
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "Two futures should have been added");
        assertTrue(futures.contains(mockFuture1), "First future should be present in the list");
        assertTrue(futures.contains(mockFuture2), "Second future should be present in the list");
    }

    @Test
    void addScheduledFutureDoesNotAllowNull() {
        // The contract of ContextBase does not explicitly forbid null,
        // but adding a null would break later callers that expect a non‑null element.
        // This test documents the current behaviour (it will throw a NullPointerException
        // from the underlying list implementation).
        assertThrows(NullPointerException.class, () -> context.addScheduledFuture(null));
    }

    @Test
    void addNullScheduledFuture_isStoredAsNull() {
        // Act
        context.addScheduledFuture(null);
        context.addScheduledFuture(null);
        // Assert
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "Two null entries should have been stored");
        assertNull(futures.get(0), "First element must be null");
        assertNull(futures.get(1), "Second element must be null");
    }

    @Test
    void addMultipleNullScheduledFutures_preservesInsertionOrder() {
        // Act
        context.addScheduledFuture(null);
        context.addScheduledFuture(null);
        context.addScheduledFuture(null);
        // Assert
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(3, futures.size(), "Three null entries should be present");
        assertTrue(futures.stream().allMatch(e -> e == null), "All entries must be null");
    }

    @Test
    void addAfterReset_clearsPreviousEntries() {
        // Arrange – add a future, then reset
        ScheduledFuture<?> first = mock(ScheduledFuture.class);
        context.addScheduledFuture(first);
        assertEquals(1, context.getCopyOfScheduledFutures().size(), "Pre‑condition: list should contain one element before reset");
        // Act
        // expected to clear scheduledFutures
        context.reset();
        assertTrue(context.getCopyOfScheduledFutures().isEmpty(), "Reset should clear the scheduled futures list");
        ScheduledFuture<?> afterReset = mock(ScheduledFuture.class);
        context.addScheduledFuture(afterReset);
        // Assert
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "After reset, adding a future should result in a list of size 1");
        assertSame(afterReset, futures.get(0), "The stored future must be the one added after reset");
    }

    @Test
    void getCopyOfScheduledFutures_returnsNewInstanceEachCall() {
        ScheduledFuture<?> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> firstCopy = context.getCopyOfScheduledFutures();
        List<ScheduledFuture<?>> secondCopy = context.getCopyOfScheduledFutures();
        assertNotSame(firstCopy, secondCopy, "Each call should return a distinct List instance");
        assertEquals(firstCopy, secondCopy, "Both copies must contain the same elements");
    }

    @Test
    void modificationsToReturnedListDoNotAffectInternalState() {
        ScheduledFuture<?> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // mutate the copy
        copy.clear();
        // The internal list must remain unchanged
        List<ScheduledFuture<?>> afterMutation = context.getCopyOfScheduledFutures();
        assertEquals(1, afterMutation.size(), "Internal list should still contain the added future after external mutation");
        assertSame(mockFuture, afterMutation.get(0), "The element inside the internal list must be unchanged");
    }

    @Test
    void capacityExpansion_addTenFutures() {
        // Create ten distinct mock futures
        ScheduledFuture<?>[] mocks = new ScheduledFuture[10];
        for (int i = 0; i < 10; i++) {
            mocks[i] = mock(ScheduledFuture.class, "mockFuture" + (i + 1));
            context.addScheduledFuture(mocks[i]);
        }
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(10, futures.size(), "List should contain ten entries after adding ten futures");
        assertEquals(List.of(mocks), futures, "Insertion order must be preserved for all ten elements");
    }

    @Test
    void addScheduledFuture_afterStart() {
        // transition to started state
        context.start();
        ScheduledFuture<?> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "Future should be stored even after ContextBase.start()");
        assertSame(mockFuture, futures.get(0));
    }

    @Test
    void addScheduledFuture_afterStop() {
        // transition to stopped state
        context.stop();
        ScheduledFuture<?> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "Future should be stored even after ContextBase.stop()");
        assertSame(mockFuture, futures.get(0));
    }

    @Test
    void addDuplicateFutureEntries() {
        ScheduledFuture<?> dup = mock(ScheduledFuture.class);
        context.addScheduledFuture(dup);
        // same instance added twice
        context.addScheduledFuture(dup);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "Both duplicate entries should be stored");
        assertSame(dup, futures.get(0));
        assertSame(dup, futures.get(1));
    }
}

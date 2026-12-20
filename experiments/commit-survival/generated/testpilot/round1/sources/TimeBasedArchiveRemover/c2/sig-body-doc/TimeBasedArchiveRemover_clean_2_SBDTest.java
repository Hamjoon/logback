package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_clean_2_SBDTest {

    /**
     * Verify that {@code TimeBasedArchiveRemover#clean(Instant)} iterates the correct
     * number of periods, asks the {@link RollingCalendar} for the correct end‑of‑period
     * instants and finally delegates to {@code cleanPeriod(Instant)} with those
     * instants.
     */
    @Test
    public void testClean() {
        // ----- arrange -------------------------------------------------------
        Instant now = Instant.ofEpochMilli(12_345L);

        // mock RollingCalendar – it will be asked for two different offsets
        RollingCalendar mockRc = mock(RollingCalendar.class);
        // first iteration: offset = 3 (getPeriodOffsetForDeletionTarget() - 0)
        when(mockRc.getEndOfNextNthPeriod(eq(now), eq(3)))
                .thenReturn(Instant.ofEpochMilli(1_000L));
        // second iteration: offset = 2 (3 - 1)
        when(mockRc.getEndOfNextNthPeriod(eq(now), eq(2)))
                .thenReturn(Instant.ofEpochMilli(2_000L));

        // a concrete remover that overrides the three protected hooks
        TestRemover remover = new TestRemover();
        remover.setRollingCalendar(mockRc);   // inject the mock

        // ----- act -----------------------------------------------------------
        remover.clean(now);

        // ----- assert --------------------------------------------------------
        List<Instant> cleaned = remover.getCleanedInstants();
        assertEquals("cleanPeriod should have been called twice", 2, cleaned.size());
        assertEquals(Instant.ofEpochMilli(1_000L), cleaned.get(0));
        assertEquals(Instant.ofEpochMilli(2_000L), cleaned.get(1));

        // verify that the RollingCalendar was queried with the expected offsets
        verify(mockRc).getEndOfNextNthPeriod(eq(now), eq(3));
        verify(mockRc).getEndOfNextNthPeriod(eq(now), eq(2));
        verifyNoMoreInteractions(mockRc);
    }

    /**
     * A thin concrete subclass that supplies deterministic behaviour for the
     * protected methods used by {@code clean(Instant)}.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        private final List<Instant> cleaned = new ArrayList<>();

        /** Simulate that two periods have elapsed since the last clean. */
        @Override
        protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
            return 2;
        }

        /** The offset that the remover uses as a starting point for deletion. */
        @Override
        protected int getPeriodOffsetForDeletionTarget() {
            return 3;
        }

        /** Record each instant that the remover tries to clean. */
        @Override
        protected void cleanPeriod(Instant instant) {
            cleaned.add(instant);
        }

        /** Helper to inject a mock {@link RollingCalendar}. */
        void setRollingCalendar(RollingCalendar rc) {
            this.rc = rc;
        }

        /** Expose the instants that were passed to {@code cleanPeriod}. */
        List<Instant> getCleanedInstants() {
            return cleaned;
        }
    }
}

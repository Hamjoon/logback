package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_SBDTest {

    /**
     * A concrete subclass that overrides the protected hooks of {@link TimeBasedArchiveRemover}
     * so that we can control the algorithm and capture the Instants passed to {@code cleanPeriod}.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        // expose the RollingCalendar that will be injected from the test
        RollingCalendar rc;

        // capture the Instants that cleanPeriod is asked to delete
        final List<Instant> cleanedInstants = new ArrayList<>();

        /** construct the superclass with dummy arguments – they will be ignored */
        TestableTimeBasedArchiveRemover() {
            super(new FileNamePattern("dummy", null), null);
        }

        @Override
        protected RollingCalendar getRollingCalendar() {
            return rc;
        }

        @Override
        protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
            // force two periods to be cleaned
            return 2;
        }

        @Override
        protected int getPeriodOffsetForDeletionTarget() {
            // arbitrary offset that will be used together with the loop index
            return 5;
        }

        @Override
        public void cleanPeriod(Instant instant) {
            cleanedInstants.add(instant);
        }
    }

    @Test
    public void testClean() {
        // Arrange
        Instant now = Instant.parse("2023-01-01T00:00:00Z");

        // Mock the RollingCalendar that TimeBasedArchiveRemover relies on
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        // Offsets that the algorithm will request: 5 (i=0) and 4 (i=1)
        Instant instantForOffset5 = Instant.parse("2023-01-01T00:05:00Z");
        Instant instantForOffset4 = Instant.parse("2023-01-01T00:04:00Z");
        Mockito.when(mockRc.getEndOfNextNthPeriod(now, 5)).thenReturn(instantForOffset5);
        Mockito.when(mockRc.getEndOfNextNthPeriod(now, 4)).thenReturn(instantForOffset4);

        // Create the testable remover and inject the mock RollingCalendar
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        remover.rc = mockRc; // direct field access because it is package‑private in the test subclass

        // Act
        remover.clean(now);

        // Assert
        // Verify that cleanPeriod was called exactly twice with the expected Instants
        assertEquals("cleanPeriod should have been invoked twice", 2, remover.cleanedInstants.size());
        assertEquals("First cleaned instant should correspond to offset 5", instantForOffset5,
                remover.cleanedInstants.get(0));
        assertEquals("Second cleaned instant should correspond to offset 4", instantForOffset4,
                remover.cleanedInstants.get(1));

        // Verify that the RollingCalendar was queried with the correct arguments
        Mockito.verify(mockRc).getEndOfNextNthPeriod(now, 5);
        Mockito.verify(mockRc).getEndOfNextNthPeriod(now, 4);
        Mockito.verifyNoMoreInteractions(mockRc);
    }
}

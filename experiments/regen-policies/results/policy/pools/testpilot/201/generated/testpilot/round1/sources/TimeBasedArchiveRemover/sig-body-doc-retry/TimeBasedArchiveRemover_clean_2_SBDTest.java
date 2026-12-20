package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests the {@link TimeBasedArchiveRemover#clean(java.time.Instant)} method.
 * The test creates a concrete subclass that overrides the period‑calculation
 * helpers so that the behaviour can be observed deterministically.
 */
public class TimeBasedArchiveRemover_clean_2_SBDTest {

    @Test
    public void testClean() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        final Instant now = Instant.ofEpochMilli(1_000L);

        // Mock the RollingCalendar used by the remover.
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        // For any offset, return a distinct Instant that encodes the offset.
        Mockito.when(mockRc.getEndOfNextNthPeriod(Mockito.eq(now), Mockito.anyInt()))
                .thenAnswer(invocation -> {
                    int offset = invocation.getArgument(1);
                    // Produce a predictable Instant: 2000 + offset milliseconds.
                    return Instant.ofEpochMilli(2_000L + offset);
                });

        // Capture the Instants passed to cleanPeriod.
        final List<Instant> cleanedInstants = new ArrayList<>();

        // Minimal required constructor arguments.
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern dummyPattern = new FileNamePattern("dummy", mockContext);

        // Subclass TimeBasedArchiveRemover to control its internal calculations.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyPattern, mockRc) {
            @Override
            protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
                // Simulate that two periods have elapsed since the last clean.
                return 2;
            }

            @Override
            protected int getPeriodOffsetForDeletionTarget() {
                // Base offset for the first deletion target.
                return 5;
            }

            @Override
            public void cleanPeriod(Instant instant) {
                // Record each instant that would be cleaned.
                cleanedInstants.add(instant);
            }
        };

        // Inject the mocked RollingCalendar via reflection (rc is private in the real class).
        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(remover, mockRc);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        remover.clean(now);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Two periods should have been cleaned.
        assertEquals("Exactly two cleanPeriod calls expected", 2, cleanedInstants.size());

        // Expected offsets: (getPeriodOffsetForDeletionTarget() - i) for i = 0,1
        // => offsets 5 and 4, which map to Instants 2005 and 2004 ms.
        Instant expectedFirst  = Instant.ofEpochMilli(2_005L);
        Instant expectedSecond = Instant.ofEpochMilli(2_004L);

        assertThat("cleanPeriod should be called with the correct Instants",
                cleanedInstants,
                containsInAnyOrder(expectedFirst, expectedSecond));
    }
}

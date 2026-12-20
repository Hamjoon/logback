package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link TimeBasedArchiveRemover#clean(Instant)} method.
 * The test verifies that the correct number of periods are cleaned and that the
 * {@code cleanPeriod} method receives the expected {@link Instant} values.
 */
public class TimeBasedArchiveRemover_clean_2_SBTest {

    /**
     * A concrete subclass that overrides the protected hooks used by {@code clean}
     * so that we can control the flow and capture the arguments passed to
     * {@code cleanPeriod}.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {
        // values that the overridden methods will return
        int periodsElapsed;
        int periodOffsetForDeletionTarget;

        // captures the Instants passed to cleanPeriod
        final List<Instant> cleanedInstants = new ArrayList<>();

        TestableRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        @Override
        protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
            return periodsElapsed;
        }

        @Override
        protected int getPeriodOffsetForDeletionTarget() {
            return periodOffsetForDeletionTarget;
        }

        @Override
        public void cleanPeriod(Instant instant) {
            cleanedInstants.add(instant);
        }
    }

    @Test
    public void testClean() {
        // Arrange -------------------------------------------------------------
        Instant now = Instant.now();

        // mock RollingCalendar to return now + offset seconds
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        Mockito.when(mockRc.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenAnswer(invocation -> {
                    Instant base = invocation.getArgument(0);
                    int offset = invocation.getArgument(1);
                    return base.plusSeconds(offset);
                });

        // mock FileNamePattern – its behaviour is irrelevant for this test
        FileNamePattern mockFnp = Mockito.mock(FileNamePattern.class);

        TestableRemover remover = new TestableRemover(mockFnp, mockRc);
        remover.periodsElapsed = 3;               // we want three cleaning cycles
        remover.periodOffsetForDeletionTarget = 5; // initial offset

        // Act -----------------------------------------------------------------
        remover.clean(now);

        // Assert --------------------------------------------------------------
        // Expect three calls to cleanPeriod with offsets 5,4,3 (in that order)
        List<Instant> expected = new ArrayList<>();
        expected.add(now.plusSeconds(5));
        expected.add(now.plusSeconds(4));
        expected.add(now.plusSeconds(3));

        assertThat("cleanPeriod should be called exactly three times",
                remover.cleanedInstants, hasSize(3));
        assertThat("Instants passed to cleanPeriod are as expected",
                remover.cleanedInstants, contains(expected.toArray()));
    }
}

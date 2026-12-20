package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_clean_2_SBTest {

    /**
     * Verifies that {@link TimeBasedArchiveRemover#clean(java.time.Instant)} iterates the
     * correct number of periods, computes the proper offset for each deletion target and
     * forwards the resulting {@link Instant} to {@code cleanPeriod}.
     *
     * The test uses a concrete subclass that overrides the helper methods so that we can
     * control the number of elapsed periods and the period‑offset. A mocked {@link RollingCalendar}
     * supplies deterministic {@code Instant} values for each offset.
     */
    @Test
    public void testClean() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a deterministic "now"
        Instant now = Instant.ofEpochMilli(10_000L);

        // mock RollingCalendar – it will be asked for three different offsets
        RollingCalendar mockRc = mock(RollingCalendar.class);
        // for offset N we return now + N * 1_000 ms (just a simple deterministic scheme)
        for (int offset = 3; offset <= 5; offset++) {
            when(mockRc.getEndOfNextNthPeriod(eq(now), eq(offset)))
                    .thenReturn(now.plusMillis(offset * 1_000L));
        }

        // mock FileNamePattern – the remover does not use it in this test
        FileNamePattern mockPattern = mock(FileNamePattern.class);

        // concrete subclass that lets us control the internal calculations
        class TestableRemover extends TimeBasedArchiveRemover {
            final List<Instant> cleanedInstants = new ArrayList<>();

            TestableRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
                super(fileNamePattern, rc);
            }

            @Override
            protected int computeElapsedPeriodsSinceLastClean(long nowInMillis) {
                // simulate that three periods have elapsed
                return 3;
            }

            @Override
            protected int getPeriodOffsetForDeletionTarget() {
                // the base offset from which we start counting down
                return 5;
            }

            @Override
            public void cleanPeriod(Instant instantOfPeriodToClean) {
                // capture the instant for later verification
                cleanedInstants.add(instantOfPeriodToClean);
            }
        }

        TestableRemover remover = new TestableRemover(mockPattern, mockRc);

        // ----- act -------------------------------------------------------------
        remover.clean(now);

        // ----- assert ----------------------------------------------------------
        // we expect three calls to cleanPeriod
        assertEquals("cleanPeriod should be invoked three times", 3, remover.cleanedInstants.size());

        // expected offsets: 5, 4, 3 (in that order)
        List<Instant> expected = new ArrayList<>();
        expected.add(now.plusMillis(5_000L)); // offset 5
        expected.add(now.plusMillis(4_000L)); // offset 4
        expected.add(now.plusMillis(3_000L)); // offset 3

        assertEquals("Instants passed to cleanPeriod are not as expected",
                expected, remover.cleanedInstants);
    }
}

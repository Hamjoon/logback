package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SizeAndTimeBasedFNATP_start_1_SBTest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Build a minimal but functional SizeAndTimeBasedFNATP instance.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<Object>() {

            // Bypass the complex token validation – we know the test data is fine.
            @Override
            protected boolean validateDateAndIntegerTokens() {
                return true;
            }

            // No need to compute counters for this unit test.
            @Override
            protected void computeCurrentPeriodsHighestCounterValue(String stemRegex) {
                // intentionally left blank
            }
        };

        // -----------------------------------------------------------------
        // 2. Populate the fields that the super.start() implementation expects.
        // -----------------------------------------------------------------
        // a) Context – required by the base LifeCycle implementation.
        ContextBase context = new ContextBase();
        fnatp.setContext(context);

        // b) Mandatory maxFileSize property.
        fnatp.maxFileSize = new FileSize(10L); // 10 bytes – any non‑null value works.

        // c) The rolling policy reference (tbrp) – only needed for the
        //    computeCurrentPeriodsHighestCounterValue call which we have stubbed.
        fnatp.tbrp = mock(TimeBasedRollingPolicy.class);

        // d) The date that represents the current period.
        //    In recent Logback versions this field is an Instant.
        fnatp.dateInCurrentPeriod = Instant.EPOCH;

        // e) Provide a mock ArchiveRemover so we can verify interaction.
        fnatp.archiveRemover = mock(ArchiveRemover.class);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        fnatp.start();

        // -----------------------------------------------------------------
        // 4. Verify the expected outcomes.
        // -----------------------------------------------------------------
        // a) The policy should be marked as started.
        assertTrue("Policy should be started", fnatp.isStarted());

        // b) An ArchiveRemover must have been created and stored.
        assertNotNull("archiveRemover must not be null after start()", fnatp.archiveRemover);
        assertTrue("archiveRemover should be a mock (instance of ArchiveRemover)",
                fnatp.archiveRemover instanceof ArchiveRemover);

        // c) The ArchiveRemover must have received the same context.
        verify(fnatp.archiveRemover, times(1)).setContext(context);

        // d) No error status should have been added.
        assertTrue("There should be no error status entries",
                fnatp.getStatusManager().getCopyOfStatusList().stream()
                        .noneMatch(s -> s.getLevel() == Status.ERROR));
    }
}

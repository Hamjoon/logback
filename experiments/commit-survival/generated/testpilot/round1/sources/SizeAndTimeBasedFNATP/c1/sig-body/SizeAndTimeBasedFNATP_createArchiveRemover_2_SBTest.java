package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the protected {@code createArchiveRemover()} method of
 * {@link SizeAndTimeBasedFNATP}. The test verifies that the method returns a
 * {@link SizeAndTimeBasedArchiveRemover} that is constructed with the same
 * {@code fileNamePattern} and {@code RollingPolicy} that are stored in the
 * {@code SizeAndTimeBasedFNATP} instance.
 */
public class SizeAndTimeBasedFNATP_createArchiveRemover_2_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code createArchiveRemover()}
     * method and provides setters for the protected fields used by the method.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {
        // expose the protected method
        ArchiveRemover exposeCreateArchiveRemover() {
            return super.createArchiveRemover();
        }

        // setters for the protected fields
        void setTbrp(TimeBasedRollingPolicy<E> tbrp) {
            this.tbrp = tbrp;
        }

        void setRc(RollingPolicy rc) {
            this.rc = rc;
        }
    }

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // --- arrange ---------------------------------------------------------
        // create the testable FNATP instance
        TestableSizeAndTimeBasedFNATP<Object> fnatp = new TestableSizeAndTimeBasedFNATP<>();

        // mock a RollingPolicy (the actual type is not used by the remover)
        RollingPolicy mockRc = Mockito.mock(RollingPolicy.class);
        fnatp.setRc(mockRc);

        // create a real TimeBasedRollingPolicy and inject a fileNamePattern
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        // the field in TimeBasedRollingPolicy is named "fileNamePattern"
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        String expectedPattern = "test-%d{yyyy-MM-dd}.log";
        patternField.set(tbrp, expectedPattern);

        fnatp.setTbrp(tbrp);

        // --- act -------------------------------------------------------------
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();

        // --- assert ----------------------------------------------------------
        assertNotNull("ArchiveRemover should not be null", remover);
        assertTrue("Should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);

        // Verify that the remover received the same pattern
        Field removerPatternField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("fileNamePattern");
        removerPatternField.setAccessible(true);
        String actualPattern = (String) removerPatternField.get(remover);
        assertEquals("File name pattern should be propagated to the remover",
                expectedPattern, actualPattern);

        // Verify that the remover received the same RollingPolicy instance
        Field removerRcField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("rc");
        removerRcField.setAccessible(true);
        Object actualRc = removerRcField.get(remover);
        assertSame("RollingPolicy should be the same instance passed to FNATP",
                mockRc, actualRc);
    }
}

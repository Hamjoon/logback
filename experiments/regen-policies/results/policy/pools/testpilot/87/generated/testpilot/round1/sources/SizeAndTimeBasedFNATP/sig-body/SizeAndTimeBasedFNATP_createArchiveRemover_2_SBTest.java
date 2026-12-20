package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link SizeAndTimeBasedFNATP#createArchiveRemover()}.
 */
public class SizeAndTimeBasedFNATP_createArchiveRemover_2_SBTest {

    /**
     * A thin concrete subclass that makes the protected members of
     * {@link SizeAndTimeBasedFNATP} accessible for the test.
     */
    private static class TestableSizeAndTimeBasedFNATP
            extends SizeAndTimeBasedFNATP<Object> {

        void setTbrp(TimeBasedRollingPolicy<Object> tbrp) {
            this.tbrp = tbrp;
        }

        void setRc(RollingPolicy rc) {
            this.rc = rc;
        }

        ArchiveRemover invokeCreateArchiveRemover() {
            return super.createArchiveRemover();
        }
    }

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // Arrange – create a real TimeBasedRollingPolicy and configure it
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        String expectedPattern = "log-%d{yyyy-MM-dd}.%i.log.gz";
        tbrp.setFileNamePattern(expectedPattern);

        // Mock the RollingPolicy that will be passed to the remover
        RollingPolicy mockRc = Mockito.mock(RollingPolicy.class);

        // Create the testable FNATP and inject the collaborators
        TestableSizeAndTimeBasedFNATP fnatp = new TestableSizeAndTimeBasedFNATP();
        fnatp.setTbrp(tbrp);
        fnatp.setRc(mockRc);

        // Act – invoke the protected method
        ArchiveRemover remover = fnatp.invokeCreateArchiveRemover();

        // Assert – the remover must be a SizeAndTimeBasedArchiveRemover
        assertTrue("Returned remover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);
        SizeAndTimeBasedArchiveRemover sizeRemover = (SizeAndTimeBasedArchiveRemover) remover;

        // Verify that the internal fileNamePattern matches the one supplied
        Field patternField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(sizeRemover);
        assertEquals("fileNamePattern should be propagated correctly",
                expectedPattern, actualPattern);

        // Verify that the internal RollingPolicy reference is the mock we supplied
        Field rcField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("rollingPolicy");
        rcField.setAccessible(true);
        Object actualRc = rcField.get(sizeRemover);
        assertSame("RollingPolicy should be the one supplied to the FNATP",
                mockRc, actualRc);
    }
}

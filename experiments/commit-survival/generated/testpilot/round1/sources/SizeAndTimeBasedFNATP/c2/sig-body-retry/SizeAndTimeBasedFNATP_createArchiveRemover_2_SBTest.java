package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_createArchiveRemover_2_SBTest {

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a SizeAndTimeBasedFNATP instance (generic type Object)
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // -----------------------------------------------------------------
        // 2. Mock the collaborators that the protected method uses:
        //    - TimeBasedRollingPolicy (tbrp) – we need its fileNamePattern field
        //    - RollingCalendar (rc)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = (TimeBasedRollingPolicy<Object>) Mockito.mock(TimeBasedRollingPolicy.class);
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);

        // -----------------------------------------------------------------
        // 3. Inject the mocks and the required field values via reflection.
        // -----------------------------------------------------------------
        // a) set tbrp
        Field tbrpField = SizeAndTimeBasedFNATP.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(fnatp, mockTbrp);

        // b) set rc
        Field rcField = SizeAndTimeBasedFNATP.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(fnatp, mockRc);

        // c) set the fileNamePattern on the mocked TimeBasedRollingPolicy.
        //    The field is protected in the real class, so we set it directly.
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        String expectedPattern = "log-%d{yyyy-MM-dd}.%i.gz";
        patternField.set(mockTbrp, expectedPattern);

        // -----------------------------------------------------------------
        // 4. Invoke the protected createArchiveRemover() method via reflection.
        // -----------------------------------------------------------------
        Method createArchiveRemover = SizeAndTimeBasedFNATP.class
                .getDeclaredMethod("createArchiveRemover");
        createArchiveRemover.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) createArchiveRemover.invoke(fnatp);

        // -----------------------------------------------------------------
        // 5. Verify the returned remover is of the expected concrete type.
        // -----------------------------------------------------------------
        assertTrue("Returned remover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);

        // -----------------------------------------------------------------
        // 6. Verify that the remover was constructed with the correct arguments.
        // -----------------------------------------------------------------
        // a) fileNamePattern
        Field removerPatternField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("fileNamePattern");
        removerPatternField.setAccessible(true);
        String actualPattern = (String) removerPatternField.get(remover);
        assertEquals("File name pattern should be passed unchanged",
                expectedPattern, actualPattern);

        // b) RollingCalendar instance
        Field removerRcField = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredField("rc");
        removerRcField.setAccessible(true);
        RollingCalendar actualRc = (RollingCalendar) removerRcField.get(remover);
        assertSame("RollingCalendar instance should be the one supplied to FNATP",
                mockRc, actualRc);
    }
}

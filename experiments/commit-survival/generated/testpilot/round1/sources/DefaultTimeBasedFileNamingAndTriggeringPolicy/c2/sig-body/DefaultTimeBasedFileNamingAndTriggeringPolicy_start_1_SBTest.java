package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the components used by the policy
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern patternMock = Mockito.mock(FileNamePattern.class);
        Mockito.when(patternMock.hasIntegerTokenConverter()).thenReturn(false);

        // inject the mocked FileNamePattern into the real TimeBasedRollingPolicy
        Field fnPatternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fnPatternField.setAccessible(true);
        fnPatternField.set(tbrp, patternMock);

        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        Context ctxMock = Mockito.mock(Context.class);

        // create the policy under test and wire the collaborators
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // the policy provides public setters for the required fields
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setRollingCalendar(rcMock);
        policy.setContext(ctxMock);

        // ----- act -----------------------------------------------------------
        policy.start();

        // ----- assert --------------------------------------------------------
        // the policy should be marked as started
        assertTrue("Policy should be started", policy.isStarted());

        // the archiveRemover field must have been created
        Field archiveRemoverField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("archiveRemover");
        archiveRemoverField.setAccessible(true);
        Object archiveRemoverObj = archiveRemoverField.get(policy);
        assertNotNull("archiveRemover must not be null after start()", archiveRemoverObj);
        assertTrue(archiveRemoverObj instanceof TimeBasedArchiveRemover);

        // verify that the archive remover received the same pattern and calendar
        TimeBasedArchiveRemover archiveRemover = (TimeBasedArchiveRemover) archiveRemoverObj;

        // use reflection to read the private fields of TimeBasedArchiveRemover
        Field patternField = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        Object storedPattern = patternField.get(archiveRemover);
        assertSame("FileNamePattern should be the one supplied by the rolling policy",
                patternMock, storedPattern);

        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        Object storedRc = rcField.get(archiveRemover);
        assertSame("RollingCalendar should be the one supplied to the policy",
                rcMock, storedRc);
    }
}

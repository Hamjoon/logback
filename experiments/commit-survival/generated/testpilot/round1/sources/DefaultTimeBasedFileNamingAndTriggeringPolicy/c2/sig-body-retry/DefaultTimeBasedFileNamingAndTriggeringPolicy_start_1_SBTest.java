package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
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
        // real TimeBasedRollingPolicy (no need to mock its behaviour)
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        // create a real FileNamePattern (requires a Context)
        Context ctxMock = Mockito.mock(Context.class);
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctxMock);

        // inject the pattern into the rolling policy via reflection
        Field fnPatternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fnPatternField.setAccessible(true);
        fnPatternField.set(tbrp, pattern);

        // mock RollingCalendar that we want the policy to use
        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);

        // create the policy under test
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // wire the collaborators
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setContext(ctxMock);

        // inject the mocked RollingCalendar via reflection (no public setter exists)
        Field rcFieldInPolicy = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("rollingCalendar");
        rcFieldInPolicy.setAccessible(true);
        rcFieldInPolicy.set(policy, rcMock);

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
                pattern, storedPattern);

        Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        Object storedRc = rcField.get(archiveRemover);
        assertSame("RollingCalendar should be the one supplied to the policy",
                rcMock, storedRc);
    }
}

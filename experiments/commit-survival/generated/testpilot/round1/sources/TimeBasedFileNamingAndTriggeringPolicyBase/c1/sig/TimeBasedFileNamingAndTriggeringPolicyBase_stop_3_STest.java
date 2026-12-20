package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_stop_3_STest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileName() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getElapsedPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public long getCurrentTime() {
            return 0L;
        }

        @Override
        public boolean isTriggeringEvent(Object event) {
            return false;
        }

        @Override
        public void rollover() {
            // no‑op
        }
    }

    @Test
    public void testStop() throws Exception {
        // create the policy and inject mocked collaborators
        DummyPolicy policy = new DummyPolicy();

        ArchiveRemover archiveRemover = Mockito.mock(ArchiveRemover.class);
        DateTokenConverter dateTokenConverter = Mockito.mock(DateTokenConverter.class);
        RollingCalendar rollingCalendar = Mockito.mock(RollingCalendar.class);

        // the fields are protected in the base class, so we can assign them directly
        policy.archiveRemover = archiveRemover;
        policy.dateTokenConverter = dateTokenConverter;
        policy.rollingCalendar = rollingCalendar;

        // force the policy into the "started" state (the start() method is complex,
        // so we set the private flag via reflection)
        Field startedField = ContextAwareBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, true);

        // sanity check – the policy should report as started
        assertTrue("Policy should be started before stop()", policy.isStarted());

        // invoke the method under test
        policy.stop();

        // verify that each collaborator was asked to stop
        Mockito.verify(archiveRemover).stop();
        Mockito.verify(dateTokenConverter).stop();
        Mockito.verify(rollingCalendar).stop();

        // after stop the policy must report as not started
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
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

        /**
         * The {@link TriggeringPolicy} interface (as implemented by the base class) defines
         * {@code isTriggeringEvent(File, E)}.  The original test used the older single‑argument
         * version, which caused a compilation error.  We implement the correct method here.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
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

        // The collaborators are declared in the base class (private/protected).  Use reflection
        // to set them regardless of their actual visibility.
        setField(policy, "archiveRemover", archiveRemover);
        setField(policy, "dateTokenConverter", dateTokenConverter);
        setField(policy, "rollingCalendar", rollingCalendar);

        // force the policy into the "started" state (the start() method is complex,
        // so we set the private flag via reflection)
        Field startedField = ContextAwareBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, true);

        // sanity check – the policy should report as started
        assertTrue("Policy should be started before stop()", policy.isStarted());

        // invoke the method under test
        policy.stop();

        // after stop the policy must report as not started
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    /**
     * Utility method that sets a field (even if it is private) on the given target object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        Field field = null;
        // walk the class hierarchy until we find the field
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        field.set(target, value);
    }
}

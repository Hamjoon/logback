package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getElapsedPeriodsFileName()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_5_SBTest {

    /**
     * A minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that allows us to instantiate the abstract class.
     *
     * @param <E> the type of the logging event (not used in this test)
     */
    private static class DummyPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isTriggeringEvent(E event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public void setContext(ContextAwareBase context) {
            // no‑op for test
        }

        // The remaining abstract methods from RollingPolicy are already satisfied
        // by the implementations above (or are not abstract in the current Logback version).
    }

    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        // Arrange: create a dummy policy instance and inject a known value
        DummyPolicy<Object> policy = new DummyPolicy<>();

        // Use reflection to set the protected field 'elapsedPeriodsFileName'
        Field elapsedField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedField.setAccessible(true);
        String expectedFileName = "logs/app-2023-12-15.log";
        elapsedField.set(policy, expectedFileName);

        // Act: retrieve the value via the public getter
        String actualFileName = policy.getElapsedPeriodsFileName();

        // Assert: the getter returns exactly the value we set
        assertEquals("The elapsedPeriodsFileName getter should return the value set via reflection",
                expectedFileName, actualFileName);
    }
}

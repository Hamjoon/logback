package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.File;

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

        // New method introduced in recent Logback versions
        @Override
        public boolean isTriggeringEvent(File file, E event) {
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

        // No need to override setContext – it is already provided by ContextAwareBase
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

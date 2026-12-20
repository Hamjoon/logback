package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code setAppenderFactory} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SDTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code appenderFactory} field via a getter.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for testing
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of this test no event marks end of life
            return false;
        }

        AppenderFactory<String> getAppenderFactory() {
            return this.appenderFactory;
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create the test appender and a mock factory
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the internal field should now reference the mock factory
        assertSame("AppenderFactory should be stored unchanged", mockFactory, appender.getAppenderFactory());
    }
}

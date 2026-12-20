package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)} method.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<String> {
        @Override
        public Discriminator<String> getDiscriminator() {
            // Not needed for this test; returning null is acceptable.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // Not needed for this test; simply return false.
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create a dummy sifting appender and a mock factory.
        DummySiftingAppender appender = new DummySiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory on the appender.
        appender.setAppenderFactory(mockFactory);

        // Assert: the protected field should now reference the mock we supplied.
        assertSame("AppenderFactory should be stored unchanged", mockFactory, appender.appenderFactory);
    }
}

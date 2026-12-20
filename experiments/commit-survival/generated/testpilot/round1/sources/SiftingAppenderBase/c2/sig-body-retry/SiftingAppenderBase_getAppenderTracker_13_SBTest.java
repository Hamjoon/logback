package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getAppenderTracker()}.
 */
public class SiftingAppenderBase_getAppenderTracker_13_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that can be instantiated
     * for testing purposes.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a very simple, no‑op appender.
            AppenderBase<String> appender = new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
            // The context is provided by the base class; set it and start the appender.
            appender.setContext(context);
            appender.start();
            return appender;
        }

        @Override
        public Discriminator<String> getDiscriminator() {
            // Use a Mockito mock – the discriminator is not exercised in this test.
            @SuppressWarnings("unchecked")
            Discriminator<String> mock = (Discriminator<String>) Mockito.mock(Discriminator.class);
            return mock;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of this test we do not consider any event as marking end‑of‑life.
            return false;
        }
    }

    @Test
    public void testGetAppenderTracker() {
        TestSiftingAppender sut = new TestSiftingAppender();

        // The tracker should be instantiated by the base class constructor.
        AppenderTracker<String> tracker1 = sut.getAppenderTracker();
        assertNotNull("AppenderTracker should not be null", tracker1);

        // Subsequent calls must return the same instance (no new tracker is created).
        AppenderTracker<String> tracker2 = sut.getAppenderTracker();
        assertSame("Subsequent calls must return the same AppenderTracker instance", tracker1, tracker2);
    }
}

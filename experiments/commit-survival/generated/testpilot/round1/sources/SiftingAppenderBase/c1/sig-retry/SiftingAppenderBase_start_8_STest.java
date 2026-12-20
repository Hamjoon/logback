package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_start_8_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> createAppender(String discriminatingValue) {
            // a no‑op appender – sufficient for the start() logic
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no operation
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test we simply return false.
            return false;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Happy path – both discriminator and model are supplied.
        // -----------------------------------------------------------------
        TestSiftingAppender happy = new TestSiftingAppender();

        @SuppressWarnings("unchecked")
        Discriminator<Object> disc = Mockito.mock(Discriminator.class);
        @SuppressWarnings("unchecked")
        SiftModel model = Mockito.mock(SiftModel.class);

        happy.setDiscriminator(disc);
        happy.setModel(model);
        happy.start();

        assertTrue("Appender should be started when discriminator and model are present", happy.isStarted());

        // -----------------------------------------------------------------
        // 2. Error path – discriminator is missing.
        //    Verify that start() does not mark the appender as started and
        //    that an error is logged via addError(...).
        // -----------------------------------------------------------------
        TestSiftingAppender broken = Mockito.spy(new TestSiftingAppender());

        // deliberately leave discriminator null
        broken.setDiscriminator(null);
        broken.setModel(model);
        broken.start();

        assertFalse("Appender must not be started when discriminator is null", broken.isStarted());

        // addError is a protected method in AppenderBase; because the test class
        // resides in the same package we can verify its invocation directly.
        Mockito.verify(broken).addError(Mockito.matches(".*discriminator.*"));
    }
}

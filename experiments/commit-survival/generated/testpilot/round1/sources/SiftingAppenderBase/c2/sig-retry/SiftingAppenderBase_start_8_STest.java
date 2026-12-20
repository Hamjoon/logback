package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SiftingAppenderBase#start()}.
 */
public class SiftingAppenderBase_start_8_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * records any error message passed to {@code addError}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        String capturedErrorMessage = null;

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a very simple appender that does nothing.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test we consider no event to mark end‑of‑life.
            return false;
        }

        @Override
        public void addError(String msg) {
            capturedErrorMessage = msg;
            super.addError(msg);
        }
    }

    /**
     * A trivial {@link Discriminator} implementation that always returns the same key.
     */
    private static class SimpleDiscriminator implements Discriminator<Object> {
        private String key = "default";

        @Override
        public String getDiscriminatingValue(Object event) {
            return key;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        public void setKey(String key) {
            this.key = key;
        }

        @Override
        public String getKey() {
            return key;
        }
    }

    @Test
    public void testStart() {
        // 1. Verify that start fails when no discriminator is configured.
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setName("TEST-APPENDER");
        appender.start();

        assertFalse("Appender should not be started when discriminator is missing", appender.isStarted());
        assertNotNull("An error message should be recorded", appender.capturedErrorMessage);
        assertThat(appender.capturedErrorMessage, Matchers.containsString("No discriminator"));

        // 2. Configure a discriminator and start again – it should succeed.
        SimpleDiscriminator disc = new SimpleDiscriminator();
        disc.setKey("myKey");
        appender = new TestSiftingAppender(); // fresh instance
        appender.setName("TEST-APPENDER");
        appender.setDiscriminator(disc);
        appender.start();

        assertTrue("Appender should be started when a discriminator is present", appender.isStarted());
        assertNull("No error should be recorded after successful start", appender.capturedErrorMessage);
    }
}

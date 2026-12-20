package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the abstract methods with no‑op behaviour. This allows us to
     * instantiate the class and exercise the {@code getMaxAppenderCount()}
     * accessor.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a simple no‑op appender.
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        public Discriminator<String> getDiscriminator() {
            // Return a discriminator that always yields the same key.
            return new Discriminator<String>() {
                @Override
                public String getDiscriminatingValue(String event) {
                    return "constant";
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }

                @Override
                public void setKey(String key) {
                }

                @Override
                public String getKey() {
                    return "key";
                }
            };
        }

        /**
         * In newer Logback versions {@code SiftingAppenderBase} declares this
         * method as abstract. For the purpose of the test we simply return
         * {@code false}, indicating that events do not mark the end of life.
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }
    }

    @Test
    public void testGetMaxAppenderCount() {
        DummySiftingAppender appender = new DummySiftingAppender();

        // By default Logback sets maxAppenderCount to 0 (meaning “no limit”).
        assertEquals("Default maxAppenderCount should be 0", 0, appender.getMaxAppenderCount());

        // Change the limit and verify the getter reflects the new value.
        appender.setMaxAppenderCount(5);
        assertEquals("After setting, maxAppenderCount should be 5", 5, appender.getMaxAppenderCount());

        // Setting to a different positive value should also be reflected.
        appender.setMaxAppenderCount(1);
        assertEquals("After resetting, maxAppenderCount should be 1", 1, appender.getMaxAppenderCount());

        // Setting to a negative value is allowed by the API (it will be treated as 0 internally),
        // but we still verify that the getter returns the exact value we set.
        appender.setMaxAppenderCount(-3);
        assertEquals("Getter should return the exact value set, even if negative", -3, appender.getMaxAppenderCount());
    }
}

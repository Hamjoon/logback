package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setAppenderFactory_7_STest {

    /**
     * Concrete subclass that implements the abstract methods of {@link SiftingAppenderBase}
     * and makes {@link SiftingAppenderBase#getAppenderFactory()} visible for the test.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected String getDiscriminatorValue(Object event) {
            // Simple deterministic discriminator for the test
            return "default";
        }

        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            // For the purpose of this test we never consider an event as marking end‑of‑life
            return false;
        }

        /**
         * Expose the protected {@code getAppenderFactory()} method as public for testing.
         */
        @Override
        public AppenderFactory<String> getAppenderFactory() {
            return super.getAppenderFactory();
        }
    }

    /**
     * Verify that {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)} stores the
     * supplied factory and that it can be retrieved via {@link SiftingAppenderBase#getAppenderFactory()}.
     */
    @Test
    public void testSetAppenderFactory() {
        // Create a concrete SiftingAppenderBase instance
        TestSiftingAppender appender = new TestSiftingAppender();

        // Build a minimal AppenderFactory that returns a no‑op Appender
        AppenderFactory<String> factory = new AppenderFactory<String>() {
            @Override
            public Appender<String> buildAppender(Context context, String discriminatingValue) {
                AppenderBase<String> dummy = new AppenderBase<String>() {
                    @Override
                    protected void append(String eventObject) {
                        // No operation – just a placeholder
                    }
                };
                dummy.setContext(context);
                dummy.start();
                return dummy;
            }
        };

        // Set the factory on the appender
        appender.setAppenderFactory(factory);

        // Retrieve the factory and verify it is the same instance we supplied
        AppenderFactory<String> retrieved = appender.getAppenderFactory();
        assertSame("The retrieved AppenderFactory should be the same instance that was set",
                factory, retrieved);
    }
}

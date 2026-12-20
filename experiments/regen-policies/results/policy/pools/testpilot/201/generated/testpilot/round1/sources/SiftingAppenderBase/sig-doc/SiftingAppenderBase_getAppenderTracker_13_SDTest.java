package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getAppenderTracker_13_SDTest {

    @Test
    public void testGetAppenderTracker() {
        // Create a minimal concrete SiftingAppenderBase implementation
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                return new Discriminator<Object>() {
                    @Override
                    public String getDiscriminatingValue(Object event) {
                        return "static-key";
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
                };
            }

            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                AppenderBase<Object> a = new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
                a.setContext(getContext());
                a.start();
                return a;
            }
        };

        // Provide a context (required for the base class)
        sut.setContext(new ContextBase());

        // Start the appender – this lazily creates the AppenderTracker
        sut.start();

        // First retrieval must be non‑null
        SiftingAppenderBase.AppenderTracker<Object> tracker1 = sut.getAppenderTracker();
        assertNotNull("First call to getAppenderTracker() should not return null", tracker1);

        // Subsequent calls must return the same instance
        SiftingAppenderBase.AppenderTracker<Object> tracker2 = sut.getAppenderTracker();
        assertSame("Subsequent calls should return the same AppenderTracker instance", tracker1, tracker2);

        // The tracker should still be accessible after stopping the appender
        sut.stop();
        SiftingAppenderBase.AppenderTracker<Object> trackerAfterStop = sut.getAppenderTracker();
        assertNotNull("AppenderTracker should still be accessible after stop()", trackerAfterStop);
        assertSame("Tracker instance should remain the same after stop()", tracker1, trackerAfterStop);
    }
}

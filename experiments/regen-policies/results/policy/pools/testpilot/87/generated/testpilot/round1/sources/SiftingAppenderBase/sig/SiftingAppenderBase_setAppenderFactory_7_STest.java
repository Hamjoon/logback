package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_setAppenderFactory_7_STest {

    /**
     * Verify that {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)} stores the
     * supplied factory and that it can be retrieved via {@link SiftingAppenderBase#getAppenderFactory()}.
     */
    @Test
    public void testSetAppenderFactory() {
        // Create a concrete SiftingAppenderBase instance (the class is abstract)
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            protected String getDiscriminatorValue(Object event) {
                // Simple deterministic discriminator for the test
                return "default";
            }

            @Override
            public void start() {
                // No‑op start – we only need the object to exist
                super.start();
            }
        };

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

package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setAppenderFactory_7_SBDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code getOrCreateAppender} method for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        public Discriminator<String> getDiscriminator() {
            // A dummy discriminator – it will never be used in this test.
            return new Discriminator<String>() {
                @Override
                public String getDiscriminatingValue(String event) {
                    return null;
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
                public String getKey() {
                    return "dummy";
                }
            };
        }

        /** Required abstract method in recent Logback versions. */
        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            // For the purpose of this test we never want the appender to be removed.
            return false;
        }

        /** Expose the protected method for the test (via reflection to be safe). */
        public Appender<String> getOrCreate(String discriminatingValue) {
            try {
                java.lang.reflect.Method m = SiftingAppenderBase.class
                        .getDeclaredMethod("getOrCreateAppender", String.class);
                m.setAccessible(true);
                @SuppressWarnings("unchecked")
                Appender<String> app = (Appender<String>) m.invoke(this, discriminatingValue);
                return app;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Mock objects
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        Context mockContext = Mockito.mock(Context.class);

        // AppenderFactory that returns the mock appender and records the arguments
        AppenderFactory<String> factory = new AppenderFactory<String>() {
            @Override
            public Appender<String> buildAppender(Context context, String discriminatingValue) {
                // Verify that the context passed in is the one we set on the appender
                assertSame("Context passed to factory should be the appender's context",
                        mockContext, context);
                // Verify that the discriminating value is forwarded correctly
                assertEquals("Discriminating value should be forwarded unchanged",
                        "testKey", discriminatingValue);
                return mockAppender;
            }
        };

        // Create the concrete sifting appender and configure it
        TestSiftingAppender siftingAppender = new TestSiftingAppender();
        siftingAppender.setContext(mockContext);
        siftingAppender.setAppenderFactory(factory);

        // Trigger creation of an appender for a specific discriminating value
        Appender<String> createdAppender = siftingAppender.getOrCreate("testKey");

        // The returned appender must be the one produced by the factory
        assertSame("The appender returned by getOrCreate must be the one supplied by the factory",
                mockAppender, createdAppender);
    }
}

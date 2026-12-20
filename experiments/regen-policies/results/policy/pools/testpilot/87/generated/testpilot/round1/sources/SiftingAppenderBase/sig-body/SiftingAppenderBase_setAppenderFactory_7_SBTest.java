package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_setAppenderFactory_7_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code getOrCreateAppender} method for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        public Discriminator<String> getDiscriminator() {
            // Simple discriminator that always returns the same key.
            return new Discriminator<String>() {
                @Override public String getDiscriminatingValue(String event) { return "fixedKey"; }
                @Override public String getKey() { return "testKey"; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
            };
        }

        // Expose the protected method so the test can invoke it.
        public Appender<String> exposeGetOrCreate(String discriminatingValue) {
            return super.getOrCreateAppender(discriminatingValue);
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create mocks for the factory and the appender it should produce.
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = mock(AppenderFactory.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);

        // The factory should return the mock appender for any discriminating value.
        when(mockFactory.buildAppender(anyString())).thenReturn(mockAppender);

        // Instantiate the concrete test appender and inject the mock factory.
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setAppenderFactory(mockFactory);

        // Act: request an appender for a specific discriminating value.
        String discriminatingValue = "myValue";
        Appender<String> result = appender.exposeGetOrCreate(discriminatingValue);

        // Assert: the factory was invoked with the correct argument and the returned
        // appender is exactly the one supplied by the factory.
        verify(mockFactory, times(1)).buildAppender(eq(discriminatingValue));
        assertSame("The appender returned by getOrCreateAppender should be the one produced by the factory",
                mockAppender, result);
    }
}

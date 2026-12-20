package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_setAppenderFactory_7_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * supplies the required abstract methods and exposes the protected
     * {@code getOrCreateAppender} method for testing.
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

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test we never consider an event as
            // marking the end of life of an appender.
            return false;
        }

        // Expose the protected method so the test can invoke it.
        public Appender<String> exposeGetOrCreate(String discriminatingValue) {
            return super.getOrCreateAppender(discriminatingValue);
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create mocks for the factory, the appender it should produce,
        // and a dummy Context that will be passed to the factory.
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = mock(AppenderFactory.class);
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        Context dummyContext = mock(Context.class);

        // The factory should return the mock appender for any discriminating value.
        when(mockFactory.buildAppender(any(Context.class), anyString()))
                .thenReturn(mockAppender);

        // Instantiate the concrete test appender, inject the mock factory and the dummy context.
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setContext(dummyContext);
        appender.setAppenderFactory(mockFactory);

        // Act: request an appender for a specific discriminating value.
        String discriminatingValue = "myValue";
        Appender<String> result = appender.exposeGetOrCreate(discriminatingValue);

        // Assert: the factory was invoked with the correct arguments and the returned
        // appender is exactly the one supplied by the factory.
        verify(mockFactory, times(1))
                .buildAppender(eq(dummyContext), eq(discriminatingValue));
        assertSame(
                "The appender returned by getOrCreateAppender should be the one produced by the factory",
                mockAppender,
                result);
    }
}

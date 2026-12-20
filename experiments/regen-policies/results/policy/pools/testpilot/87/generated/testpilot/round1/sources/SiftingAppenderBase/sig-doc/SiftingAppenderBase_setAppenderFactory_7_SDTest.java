package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code setAppenderFactory} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SDTest {

    /**
     * Verifies that {@code setAppenderFactory} stores the supplied factory
     * in the internal {@code appenderFactory} field.
     */
    @Test
    public void testSetAppenderFactory() throws Exception {
        // Create a concrete (minimal) SiftingAppenderBase instance for String events.
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            public Discriminator<String> getDiscriminator() {
                // A trivial discriminator that always returns the same key.
                return new Discriminator<String>() {
                    @Override public String getDiscriminatingValue(String event) { return "key"; }
                    @Override public boolean isStarted() { return true; }
                    @Override public void start() {}
                    @Override public void stop() {}
                };
            }
        };

        // Mock an AppenderFactory – its behaviour is irrelevant for this test.
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);
        Mockito.when(mockFactory.buildAppender(Mockito.anyString())).thenReturn(Mockito.mock(Appender.class));

        // Invoke the method under test.
        appender.setAppenderFactory(mockFactory);

        // Use reflection to read the private field that stores the factory.
        Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object storedFactory = factoryField.get(appender);

        // The stored instance must be the same one we passed in.
        assertSame("The appenderFactory field should contain the factory supplied to setAppenderFactory",
                mockFactory, storedFactory);
    }
}

package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code setAppenderFactory} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SDTest {

    /**
     * Verifies that {@code setAppenderFactory} stores the supplied factory
     * in the private {@code appenderFactory} field.
     */
    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                // For this test the discriminator is irrelevant.
                return null;
            }

            @Override
            public boolean eventMarksEndOfLife(Object event) {
                // Simple implementation for testing – no event marks end of life.
                return false;
            }
        };

        // Create a mock AppenderFactory
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field should now reference the mock
        Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object fieldValue = factoryField.get(appender);
        assertSame(
                "The appenderFactory field should contain the factory passed to setAppenderFactory",
                mockFactory,
                fieldValue);
    }
}

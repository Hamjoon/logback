package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_STest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<String> {

        @Override
        public Discriminator<String> getDiscriminator() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Not needed for this test
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // Not needed for this test – simply indicate that the event does not mark end‑of‑life.
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create the appender and a mock factory
        DummySiftingAppender appender = new DummySiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field 'appenderFactory' now holds the mock instance
        Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object fieldValue = factoryField.get(appender);
        assertSame("AppenderFactory should be stored correctly", mockFactory, fieldValue);
    }
}

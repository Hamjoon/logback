package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SiftingAppenderBase#setTimeout(Duration)}.
 */
public class SiftingAppenderBase_setTimeout_2_SBTest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object discriminatingValue) {
                // No real appender needed for this test
                return null;
            }

            @Override
            public String getDiscriminatorKey() {
                // The visibility must be at least as wide as the method in the superclass
                return "testKey";
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test the lifecycle handling is irrelevant
                return false;
            }
        };

        // Mock a Duration instance – the actual value is irrelevant for the setter test
        Duration mockDuration = Mockito.mock(Duration.class);

        // Invoke the method under test
        appender.setTimeout(mockDuration);

        // Use reflection to read the private 'timeout' field and verify it was set correctly
        Field timeoutField = SiftingAppenderBase.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        Object actualTimeout = timeoutField.get(appender);

        assertSame("The timeout field should reference the Duration passed to setTimeout",
                mockDuration, actualTimeout);
    }
}

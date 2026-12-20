package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#start()} method.
 */
public class SiftingAppenderBase_start_8_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> sut = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test – return false to keep the appender alive
                return false;
            }
        };
        sut.setName("test-sifting-appender");

        // Mock a discriminator that reports itself as started after start()
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        // Simulate a successful start – the method itself does nothing
        Mockito.doNothing().when(mockDiscriminator).start();
        // After start() the discriminator should be considered started
        Mockito.when(mockDiscriminator.isStarted()).thenReturn(true);

        // Mock an appender factory – no lifecycle methods are required
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = (AppenderFactory<Object>) Mockito.mock(AppenderFactory.class);
        // The factory's buildAppender method is never called in this test, so we leave it untouched

        // Wire the mocks into the sifting appender
        sut.setDiscriminator(mockDiscriminator);
        sut.setAppenderFactory(mockFactory);

        // Invoke the method under test
        sut.start();

        // Verify that start() was delegated to the discriminator
        Mockito.verify(mockDiscriminator, Mockito.times(1)).start();

        // The sifting appender itself should now be started
        assertTrue("SiftingAppenderBase should be started when the discriminator starts successfully",
                sut.isStarted());
    }
}

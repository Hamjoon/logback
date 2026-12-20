package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        };
        sut.setName("test-sifting-appender");

        // Mock a discriminator that reports itself as started after start()
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.doAnswer(invocation -> {
            // simulate successful start
            return null;
        }).when(mockDiscriminator).start();
        Mockito.when(mockDiscriminator.isStarted()).thenReturn(true);

        // Mock an appender factory that reports itself as started after start()
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = (AppenderFactory<Object>) Mockito.mock(AppenderFactory.class);
        Mockito.doAnswer(invocation -> {
            // simulate successful start
            return null;
        }).when(mockFactory).start();
        Mockito.when(mockFactory.isStarted()).thenReturn(true);

        // Wire the mocks into the sifting appender
        sut.setDiscriminator(mockDiscriminator);
        sut.setAppenderFactory(mockFactory);

        // Invoke the method under test
        sut.start();

        // Verify that start() was delegated to both collaborators
        Mockito.verify(mockDiscriminator, Mockito.times(1)).start();
        Mockito.verify(mockFactory, Mockito.times(1)).start();

        // The sifting appender itself should now be started
        assertTrue("SiftingAppenderBase should be started when both discriminator and factory start successfully",
                sut.isStarted());
    }
}

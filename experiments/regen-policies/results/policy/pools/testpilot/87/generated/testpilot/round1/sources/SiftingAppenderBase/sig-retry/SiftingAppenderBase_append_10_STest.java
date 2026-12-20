package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code append(E)} method of {@link SiftingAppenderBase}.
 * The test creates a concrete anonymous subclass that returns a mocked child
 * appender. A mocked {@link Discriminator} supplies a constant discriminating
 * value so that the sifting logic can be exercised. The verification checks
 * that the child appender receives the event via {@code doAppend}.
 */
public class SiftingAppenderBase_append_10_STest {

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // Arrange: mock child appender and discriminator
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<DeferredProcessingAware> mockChild =
                (Appender<DeferredProcessingAware>) Mockito.mock(Appender.class);
        // child appender must appear started for the base class to forward events
        Mockito.when(mockChild.isStarted()).thenReturn(true);

        @SuppressWarnings("unchecked")
        Discriminator<DeferredProcessingAware> mockDiscriminator =
                (Discriminator<DeferredProcessingAware>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getDiscriminatingValue(Mockito.any()))
               .thenReturn("testKey");

        // --------------------------------------------------------------------
        // Create a concrete SiftingAppenderBase that returns the mocked child
        // --------------------------------------------------------------------
        SiftingAppenderBase<DeferredProcessingAware> siftingAppender =
                new SiftingAppenderBase<DeferredProcessingAware>() {
                    @Override
                    protected Appender<DeferredProcessingAware> buildAppender(String discriminatingValue)
                            throws Exception {
                        // In a real implementation a new appender would be built.
                        // For the test we always return the same mock.
                        return mockChild;
                    }

                    @Override
                    protected boolean eventMarksEndOfLife(DeferredProcessingAware event) {
                        // For the purpose of this test the event never marks end‑of‑life.
                        return false;
                    }
                };
        siftingAppender.setDiscriminator(mockDiscriminator);
        siftingAppender.start(); // required before append can be used

        // --------------------------------------------------------------------
        // Act: create a simple event (mock) and invoke the protected append()
        // --------------------------------------------------------------------
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        siftingAppender.append(event); // protected, but accessible because we are in the same package

        // --------------------------------------------------------------------
        // Assert: the child appender should have received the event exactly once
        // --------------------------------------------------------------------
        Mockito.verify(mockChild, Mockito.times(1)).doAppend(event);
        // sanity check that the sifting appender is indeed started
        assertTrue(siftingAppender.isStarted());
    }
}

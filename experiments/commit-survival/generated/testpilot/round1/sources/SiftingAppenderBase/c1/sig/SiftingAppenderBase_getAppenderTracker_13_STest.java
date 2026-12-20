package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getAppenderTracker()}.
 */
public class SiftingAppenderBase_getAppenderTracker_13_STest {

    /**
     * Verifies that {@code getAppenderTracker()} returns a non‑null tracker,
     * that the same instance is returned on subsequent calls and that the
     * tracker is initially empty.
     */
    @Test
    public void testGetAppenderTracker() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {

            // Provide a dummy discriminator that always returns the same key
            @Override
            public Discriminator<Object> getDiscriminator() {
                @SuppressWarnings("unchecked")
                Discriminator<Object> disc = Mockito.mock(Discriminator.class);
                Mockito.when(disc.getDiscriminatingValue(Mockito.any()))
                       .thenReturn("dummyKey");
                return disc;
            }

            // Build a no‑op appender for the given discriminating value
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }
        };

        // The tracker should be lazily created; start the appender to trigger initialization
        appender.start();

        // First retrieval – must be non‑null and of the expected inner type
        SiftingAppenderBase.AppenderTracker<Object> tracker1 = appender.getAppenderTracker();
        assertThat(tracker1, is(notNullValue()));
        assertThat(tracker1, instanceOf(SiftingAppenderBase.AppenderTracker.class));

        // The tracker should be empty before any appender is added
        assertThat(tracker1.getAllAppenders().size(), is(0));

        // Subsequent retrieval – must return the same instance (identity)
        SiftingAppenderBase.AppenderTracker<Object> tracker2 = appender.getAppenderTracker();
        assertSame("getAppenderTracker() should return the same instance on repeated calls",
                   tracker1, tracker2);
    }
}

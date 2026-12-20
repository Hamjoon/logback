package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftingAppenderBase#getSiftModel()}.
 */
public class SiftingAppenderBase_getSiftModel_3_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it for testing. The generic type is {@code Object} because the
     * actual event type is irrelevant for this test.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public Discriminator<Object> getDiscriminator() {
            // Return a trivial discriminator that always yields the same key.
            return new Discriminator<Object>() {
                @Override
                public String getDiscriminatingValue(Object event) {
                    return "default";
                }

                @Override
                public void start() {
                    // No‑op.
                }

                @Override
                public void stop() {
                    // No‑op.
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test the event never marks end‑of‑life.
            return false;
        }
    }

    @Test
    public void testGetSiftModel() {
        // Arrange: create the appender and a mock SiftModel.
        DummySiftingAppender appender = new DummySiftingAppender();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Pre‑condition: the sift model should be null before we set it.
        assertNull("SiftModel should be null before being set", appender.getSiftModel());

        // Act: set the mock model.
        appender.setSiftModel(mockModel);

        // Assert: getSiftModel should return the exact instance we set.
        assertSame("getSiftModel should return the model that was set", mockModel, appender.getSiftModel());

        // Additional sanity check using Hamcrest matcher.
        assertThat(appender.getSiftModel(), Matchers.sameInstance(mockModel));
    }
}

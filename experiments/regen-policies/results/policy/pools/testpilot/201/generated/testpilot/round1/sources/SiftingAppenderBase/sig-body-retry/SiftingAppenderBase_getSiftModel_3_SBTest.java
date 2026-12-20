package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getSiftModel()}.
 */
public class SiftingAppenderBase_getSiftModel_3_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        public Discriminator<Object> getDiscriminator() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Not needed for this test.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Not needed for this test; return false to indicate the event does not mark end‑of‑life.
            return false;
        }
    }

    @Test
    public void testGetSiftModel() {
        // Arrange: create the appender and a mock SiftModel
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Pre‑condition: the sift model should be null before we set it
        assertThat("Initial sift model must be null", appender.getSiftModel(), nullValue());

        // Act: set the mock model
        appender.setSiftModel(mockModel);

        // Assert: getSiftModel should return the same instance we set
        SiftModel returned = appender.getSiftModel();
        assertThat("Returned sift model should be the same instance that was set", returned, sameInstance(mockModel));
    }
}

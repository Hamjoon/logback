package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setSiftModel_4_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code siftModel}
     * field via a public getter. The {@code start}/{@code stop} methods are
     * no‑ops because they are abstract in {@link SiftingAppenderBase}.
     *
     * The {@code eventMarksEndOfLife} method is also abstract in
     * {@link SiftingAppenderBase}; for the purpose of this test we simply
     * return {@code false}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the test we do not need any special handling.
            return false;
        }

        public SiftModel getSiftModel() {
            return this.siftModel;
        }
    }

    @Test
    public void testSetSiftModel() {
        TestSiftingAppender appender = new TestSiftingAppender();

        // Initially the model should be null
        assertNull("Initial siftModel must be null", appender.getSiftModel());

        // Set a mock SiftModel and verify it is stored
        SiftModel mockModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(mockModel);
        assertSame("siftModel should be the instance passed to setSiftModel",
                mockModel, appender.getSiftModel());

        // Setting null should clear the field
        appender.setSiftModel(null);
        assertNull("siftModel must be null after setting null", appender.getSiftModel());
    }
}

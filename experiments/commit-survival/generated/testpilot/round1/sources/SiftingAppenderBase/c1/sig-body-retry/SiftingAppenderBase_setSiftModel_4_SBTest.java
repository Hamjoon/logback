package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#setSiftModel(SiftModel)}.
 */
public class SiftingAppenderBase_setSiftModel_4_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code setSiftModel}.
     */
    private static class MinimalSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // Return a no‑op appender; the actual implementation is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * In this version of Logback the {@code eventMarksEndOfLife} method is abstract,
         * so we provide a trivial implementation that always returns {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }
    }

    @Test
    public void testSetSiftModel() {
        // Arrange: create the appender and a mock SiftModel
        MinimalSiftingAppender appender = new MinimalSiftingAppender();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Act: set the sift model
        appender.setSiftModel(mockModel);

        // Assert: the internal field should now reference the mock we passed.
        // SiftingAppenderBase provides a public getter for the model.
        assertSame("The sift model set via setSiftModel should be returned by getSiftModel",
                mockModel, appender.getSiftModel());
    }
}

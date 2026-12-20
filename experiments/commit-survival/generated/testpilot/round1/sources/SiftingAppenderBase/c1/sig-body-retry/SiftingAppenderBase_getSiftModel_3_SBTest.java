package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftingAppenderBase#getSiftModel()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>Before any configuration the sift model is {@code null}.</li>
 *   <li>After a model is set via the public {@code setSiftModel} method,
 *       {@code getSiftModel()} returns the exact same instance.</li>
 * </ul>
 */
public class SiftingAppenderBase_getSiftModel_3_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase}
     * required for instantiation. The generic type parameter is {@code Object}
     * because the test does not depend on any specific logging event type.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected AppenderBase<Object> buildAppender(String discriminatingValue) {
            // For the purpose of this test the actual appender is irrelevant.
            // Return a no‑op appender to satisfy the abstract contract.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // The test does not need any special end‑of‑life handling.
            // Returning false indicates that the event does not mark the end of the appender's life.
            return false;
        }
    }

    @Test
    public void testGetSiftModel() {
        // Arrange: create the appender and a mock SiftModel.
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Act & Assert: initially the model should be null.
        assertNull("SiftModel should be null before it is set", appender.getSiftModel());

        // Set the mock model.
        appender.setSiftModel(mockModel);

        // Verify that getSiftModel returns the exact instance we set.
        assertSame("getSiftModel should return the model that was set", mockModel, appender.getSiftModel());
    }
}

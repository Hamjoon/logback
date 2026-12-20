package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftingAppenderBase#getSiftModel()}.
 */
public class SiftingAppenderBase_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() {
        // Arrange: create a mock SiftModel and a concrete instance of the abstract class
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Simple implementation for testing purposes
                return false;
            }
        };

        // Act: set the mock model and retrieve it via the getter
        appender.setSiftModel(mockModel);
        SiftModel retrievedModel = appender.getSiftModel();

        // Assert: the retrieved model should be the same instance that was set
        assertSame(
                "The SiftModel returned by getSiftModel() should be the one that was set",
                mockModel,
                retrievedModel
        );
    }
}

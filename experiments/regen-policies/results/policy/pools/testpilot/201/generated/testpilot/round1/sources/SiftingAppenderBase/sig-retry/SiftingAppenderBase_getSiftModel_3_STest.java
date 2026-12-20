package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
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
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test – simply return false
                return false;
            }
        };

        // Initially the sift model should be null
        assertNull("SiftModel should be null before it is set", appender.getSiftModel());

        // Create a mock SiftModel and set it on the appender
        SiftModel mockModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(mockModel);

        // Verify that getSiftModel returns the same instance that was set
        assertSame("getSiftModel should return the model that was set", mockModel, appender.getSiftModel());
    }
}

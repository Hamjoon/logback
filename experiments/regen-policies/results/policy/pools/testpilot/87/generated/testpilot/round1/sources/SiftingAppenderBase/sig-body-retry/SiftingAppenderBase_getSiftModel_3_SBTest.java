package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#getSiftModel()}.
 */
public class SiftingAppenderBase_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase.
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> createAppender(String discriminatingValue) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test; simply return false.
                return false;
            }
        };

        // By default the sift model should be null.
        assertNull("SiftModel should be null before it is set", appender.getSiftModel());

        // Create a mock SiftModel and set it on the appender.
        SiftModel mockModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(mockModel);

        // The getter must return the exact instance that was set.
        assertSame("SiftModel returned by getSiftModel() must be the one that was set",
                mockModel, appender.getSiftModel());
    }
}

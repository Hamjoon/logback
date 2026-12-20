package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SiftingAppenderBase_getSiftModel_3_SBTest {

    @Test
    public void testGetSiftModel() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Minimal dummy appender implementation
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test we consider no event marks end of life
                return false;
            }
        };

        // Initially the sift model should be null
        assertNull("SiftModel should be null before being set", appender.getSiftModel());

        // Create a mock SiftModel and set it on the appender
        SiftModel mockModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(mockModel);

        // Verify that getSiftModel returns the same instance that was set
        assertSame("getSiftModel should return the model that was set", mockModel, appender.getSiftModel());
    }
}

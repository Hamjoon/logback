package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Minimal dummy appender – its behaviour is irrelevant for this test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test the lifecycle handling is irrelevant.
                // Returning false indicates that the event does not mark the end of life.
                return false;
            }
        };

        // By default the sift model should be null
        assertNull("SiftModel should be null before any assignment", appender.getSiftModel());

        // Prepare a mock SiftModel
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Use reflection to inject the mock into the private field
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        siftModelField.set(appender, mockModel);

        // Verify that getSiftModel returns the injected mock instance
        assertSame("getSiftModel should return the injected mock", mockModel, appender.getSiftModel());
    }
}

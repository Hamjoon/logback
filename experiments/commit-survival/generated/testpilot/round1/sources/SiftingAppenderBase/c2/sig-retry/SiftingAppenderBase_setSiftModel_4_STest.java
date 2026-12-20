package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setSiftModel(SiftModel)}.
 */
public class SiftingAppenderBase_setSiftModel_4_STest {

    /**
     * Verifies that {@code setSiftModel} stores the supplied {@link SiftModel}
     * instance and that a subsequent call replaces the previously stored model.
     */
    @Test
    public void testSetSiftModel() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete SiftingAppenderBase implementation.
        // --------------------------------------------------------------------
        class DummySiftingAppender extends SiftingAppenderBase<Object> {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Return a no‑op appender; its behaviour is irrelevant for this test.
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test the lifecycle of an event is irrelevant.
                // Returning false means the event does not mark the end of its life.
                return false;
            }
        }

        DummySiftingAppender appender = new DummySiftingAppender();

        // --------------------------------------------------------------------
        // Act – set a mock SiftModel and verify the internal field.
        // --------------------------------------------------------------------
        SiftModel firstModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(firstModel);

        // Use reflection to read the private 'siftModel' field.
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        Object storedFirst = siftModelField.get(appender);
        assertSame("The first model should be stored inside the appender", firstModel, storedFirst);

        // --------------------------------------------------------------------
        // Act – replace the model with a second mock and verify replacement.
        // --------------------------------------------------------------------
        SiftModel secondModel = Mockito.mock(SiftModel.class);
        appender.setSiftModel(secondModel);
        Object storedSecond = siftModelField.get(appender);
        assertSame("The second model should replace the first one", secondModel, storedSecond);
        assertNotSame("The stored model should no longer be the first instance", firstModel, storedSecond);
    }
}

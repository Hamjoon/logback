package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setSiftModel_4_SBTest {

    // Minimal concrete subclass required to instantiate the abstract SiftingAppenderBase
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // A no‑op appender sufficient for the test
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        // The newer Logback version makes this method abstract; a simple implementation is enough for the test.
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test we never consider an event to mark the end of life.
            return false;
        }
    }

    @Test
    public void testSetSiftModel() throws Exception {
        // Arrange
        TestSiftingAppender appender = new TestSiftingAppender();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Act – set a non‑null model
        appender.setSiftModel(mockModel);

        // Assert – the private field should now reference the supplied model
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        Object storedModel = siftModelField.get(appender);
        assertSame("The siftModel field should contain the model that was set", mockModel, storedModel);

        // Act – set null to clear the model
        appender.setSiftModel(null);

        // Assert – the field should now be null
        Object clearedModel = siftModelField.get(appender);
        assertNull("The siftModel field should be null after setting null", clearedModel);
    }
}

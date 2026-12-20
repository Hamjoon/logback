package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SiftingAppenderBase#setSiftModel(SiftModel)}.
 */
public class SiftingAppenderBase_setSiftModel_4_STest {

    @Test
    public void testSetSiftModel() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        TestSiftingAppender appender = new TestSiftingAppender();

        // Create a mock SiftModel
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Act: set the sift model
        appender.setSiftModel(mockModel);

        // Assert: the private field 'siftModel' now holds the mock we passed
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        Object actual = siftModelField.get(appender);

        assertSame("The siftModel field should be set to the provided mock", mockModel, actual);
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> getAppender(String discriminatingValue) {
            // For this test we don't need a real appender; returning null is sufficient.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // The test does not depend on this behavior; return false by default.
            return false;
        }
    }
}

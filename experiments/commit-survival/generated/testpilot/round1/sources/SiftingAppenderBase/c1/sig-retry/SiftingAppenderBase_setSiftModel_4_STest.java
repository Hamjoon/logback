package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setSiftModel_4_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code setSiftModel}. The {@code buildAppender}
     * method is not used in this test.
     */
    private static class DummySiftingAppender<E> extends SiftingAppenderBase<E> {

        @Override
        protected Appender<E> buildAppender(String discriminatingValue) {
            // Not needed for this test – return a no‑op appender.
            return new AppenderBase<E>() {
                @Override
                protected void append(E eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * Indicates whether the supplied event marks the end of life for the
         * underlying appender. For the purposes of this test we simply return
         * {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(E event) {
            return false;
        }
    }

    @Test
    public void testSetSiftModel() throws Exception {
        // Arrange: create a concrete appender and a mock SiftModel.
        DummySiftingAppender<Object> appender = new DummySiftingAppender<>();
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Use reflection to access the private 'siftModel' field.
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);

        // Pre‑condition: the field should be null before setting.
        assertNull("siftModel should be null before setSiftModel()", siftModelField.get(appender));

        // Act: set the sift model.
        appender.setSiftModel(mockModel);

        // Assert: the private field now holds the same instance we passed.
        Object storedModel = siftModelField.get(appender);
        assertSame("siftModel should be the instance supplied to setSiftModel", mockModel, storedModel);

        // Act again with a different mock to ensure the setter replaces the value.
        SiftModel anotherMock = Mockito.mock(SiftModel.class);
        appender.setSiftModel(anotherMock);
        Object replacedModel = siftModelField.get(appender);
        assertSame("siftModel should be replaced by the new instance", anotherMock, replacedModel);
        assertNotSame("siftModel should no longer reference the first mock", mockModel, replacedModel);
    }
}

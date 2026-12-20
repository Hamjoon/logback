package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setSiftModel_4_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it in the test. The {@code buildAppender} method simply returns a
     * no‑op {@link AppenderBase} instance. The abstract {@code eventMarksEndOfLife}
     * method is implemented to always return {@code false} (the default behaviour for
     * most appenders in the test suite).
     */
    private static class DummySiftingAppender<E> extends SiftingAppenderBase<E> {

        @Override
        protected Appender<E> buildAppender(String discriminatingValue) {
            // Return a dummy appender that does nothing.
            return new AppenderBase<E>() {
                @Override
                protected void append(E eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(E event) {
            // For the purpose of this test the appender never marks an event as end‑of‑life.
            return false;
        }
    }

    @Test
    public void testSetSiftModel() throws Exception {
        // Arrange: create a mock SiftModel and a concrete SiftingAppenderBase instance.
        SiftModel mockModel = Mockito.mock(SiftModel.class);
        DummySiftingAppender<String> appender = new DummySiftingAppender<>();

        // Act: set the sift model.
        appender.setSiftModel(mockModel);

        // Assert: the private field 'siftModel' now holds the same reference we passed.
        Field siftModelField = SiftingAppenderBase.class.getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        Object fieldValue = siftModelField.get(appender);
        assertSame("The siftModel field should reference the mock passed to setSiftModel",
                mockModel, fieldValue);
    }
}

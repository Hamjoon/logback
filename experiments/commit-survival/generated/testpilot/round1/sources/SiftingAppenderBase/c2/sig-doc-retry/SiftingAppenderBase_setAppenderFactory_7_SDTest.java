package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)}.
 * The test creates a concrete subclass of {@link SiftingAppenderBase},
 * injects a mock {@link AppenderFactory} via the setter and verifies that the
 * internal field is correctly updated using reflection.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SDTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required
     * for instantiation. The {@code buildAppender} method is never invoked in
     * this test, so a simple stub implementation is sufficient.
     */
    private static class DummySiftingAppender<E> extends SiftingAppenderBase<E> {
        @Override
        protected Appender<E> buildAppender(String discriminatingValue) {
            // Return a no‑op appender; it will never be used in this test.
            return new AppenderBase<E>() {
                @Override
                protected void append(E eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * {@link SiftingAppenderBase} declares this method as abstract.
         * For the purposes of this test we can simply return {@code false},
         * indicating that the event does not mark the end of the appender's life.
         */
        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create the SiftingAppenderBase instance and a mock factory.
        DummySiftingAppender<String> appender = new DummySiftingAppender<>();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: invoke the setter under test.
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field 'appenderFactory' must now reference the mock.
        Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object fieldValue = factoryField.get(appender);

        assertSame("AppenderFactory should be set to the mock instance",
                mockFactory, fieldValue);
    }
}

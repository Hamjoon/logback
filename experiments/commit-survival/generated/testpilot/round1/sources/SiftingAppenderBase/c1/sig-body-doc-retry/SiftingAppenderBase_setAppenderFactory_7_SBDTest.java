package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBDTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * does not depend on any real logging infrastructure.  The abstract
     * methods are stubbed out because the test only exercises the
     * {@code setAppenderFactory} method.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        public Discriminator<Object> getDiscriminator() {
            // Not used in this test.
            return null;
        }

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Not used in this test.
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Not used in this test.
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create the appender and a mock factory.
        DummySiftingAppender appender = new DummySiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: invoke the setter.
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field "appenderFactory" now holds the mock instance.
        Field field = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        field.setAccessible(true);
        Object fieldValue = field.get(appender);
        assertSame("AppenderFactory should be set to the mock instance", mockFactory, fieldValue);
    }
}

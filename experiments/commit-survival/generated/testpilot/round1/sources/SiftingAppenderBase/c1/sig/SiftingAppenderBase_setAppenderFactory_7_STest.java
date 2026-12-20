package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it and exercise {@code setAppenderFactory}.
     */
    private static class MinimalSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(Object event) {
            // Return a no‑op appender; it will never be used in this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }
    }

    @Test
    public void testSetAppenderFactory() {
        // Arrange: create the sifting appender and a mock factory
        MinimalSiftingAppender appender = new MinimalSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory
        appender.setAppenderFactory(mockFactory);

        // Assert: the internal factory reference is the one we supplied
        AppenderFactory<Object> retrievedFactory = appender.getAppenderFactory();
        assertThat("AppenderFactory should be the same instance that was set",
                retrievedFactory, sameInstance(mockFactory));

        // Additionally, verify that calling setAppenderFactory again replaces the reference
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> anotherMock = Mockito.mock(AppenderFactory.class);
        appender.setAppenderFactory(anotherMock);
        assertThat("AppenderFactory should be replaced by the new instance",
                appender.getAppenderFactory(), sameInstance(anotherMock));
    }
}

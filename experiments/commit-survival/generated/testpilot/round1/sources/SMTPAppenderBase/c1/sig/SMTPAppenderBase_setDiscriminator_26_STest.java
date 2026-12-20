package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SMTPAppenderBase_setDiscriminator_26_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code setDiscriminator}.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject(Object event) {
            return "subject";
        }

        @Override
        protected String getBody(Object event) {
            return "body";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String getTo() {
            return "to@example.com";
        }

        @Override
        protected Layout<Object> getLayout() {
            return null;
        }

        @Override
        protected Layout<Object> getSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the appender and a mock discriminator
        MinimalSMTPAppender appender = new MinimalSMTPAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the discriminator is stored and its start() method is invoked
        assertSame("Discriminator should be stored in the appender", mockDiscriminator, appender.getDiscriminator());
        verify(mockDiscriminator, times(1)).start();

        // Act: set a null discriminator
        appender.setDiscriminator(null);

        // Assert: the discriminator field is cleared and no further start() call occurs
        assertNull("Discriminator should be null after setting null", appender.getDiscriminator());
        // No additional interaction with the mock beyond the first start()
        verifyNoMoreInteractions(mockDiscriminator);
    }
}

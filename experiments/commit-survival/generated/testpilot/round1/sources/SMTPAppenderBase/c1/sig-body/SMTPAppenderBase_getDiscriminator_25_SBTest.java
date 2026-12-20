package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SMTPAppenderBase_getDiscriminator_25_SBTest {

    @Test
    public void testGetDiscriminator() {
        // Minimal concrete subclass of the abstract SMTPAppenderBase
        class TestAppender extends SMTPAppenderBase<String> {
            @Override
            protected void sendBuffer(CyclicBuffer<String> cb) {
                // No‑op implementation for testing purposes
            }
        }

        TestAppender appender = new TestAppender();

        // Before any discriminator is set, the getter should return null
        assertNull("Discriminator should be null before being set", appender.getDiscriminator());

        // Create a mock discriminator and assign it to the appender
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);
        appender.setDiscriminator(mockDiscriminator);

        // The getter must return the exact instance that was set
        assertSame("getDiscriminator() should return the discriminator that was set",
                mockDiscriminator, appender.getDiscriminator());
    }
}

package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setDiscriminator_12_STest {

    // Minimal concrete implementation of SiftingAppenderBase for testing purposes
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a no‑op appender
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected String getDiscriminatingValue(Object event) {
            // Simple deterministic discriminator value
            return "testValue";
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For this test we never consider an event as marking end‑of‑life
            return false;
        }
    }

    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create the appender and a mock discriminator
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Assert 1: the internal discriminator field is the mock we supplied
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object fieldValue = discriminatorField.get(appender);
        assertSame("Discriminator field should reference the mock set via setDiscriminator",
                mockDiscriminator, fieldValue);

        // Act 2: start the appender – this should trigger discriminator.start()
        appender.start();

        // Assert 2: verify that the discriminator's start() method was invoked
        Mockito.verify(mockDiscriminator).start();

        // Additional sanity check: the appender should now be started
        assertTrue("Appender should be started after calling start()", appender.isStarted());
    }
}

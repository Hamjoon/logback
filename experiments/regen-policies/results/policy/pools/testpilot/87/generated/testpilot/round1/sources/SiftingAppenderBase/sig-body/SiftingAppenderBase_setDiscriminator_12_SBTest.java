package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setDiscriminator_12_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * only needs to implement the abstract {@code getAppender} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected AppenderBase<Object> getAppender(Object discriminatingValue) {
            // For this test the method is never called, so we can return null.
            return null;
        }
    }

    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create a concrete sifting appender and a mock discriminator
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the private field "discriminator" now holds the same instance
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object fieldValue = discriminatorField.get(appender);
        assertSame("The discriminator field should contain the instance passed to setDiscriminator",
                mockDiscriminator, fieldValue);
    }
}

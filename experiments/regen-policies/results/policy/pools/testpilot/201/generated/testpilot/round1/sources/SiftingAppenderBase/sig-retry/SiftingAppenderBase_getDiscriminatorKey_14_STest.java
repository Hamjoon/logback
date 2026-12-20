package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_STest {

    /**
     * Verifies that {@code getDiscriminatorKey()} returns the key supplied by the
     * configured {@link Discriminator}.
     */
    @Test
    public void testGetDiscriminatorKey() {
        // Arrange – create a mock discriminator that returns a known key.
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myTestKey");

        // Create a concrete instance of the abstract SiftingAppenderBase.
        TestSiftingAppender appender = new TestSiftingAppender();
        appender.setDiscriminator(mockDiscriminator);

        // Act – retrieve the discriminator key.
        String key = appender.getDiscriminatorKey();

        // Assert – the key should be exactly what the mock supplied.
        assertEquals("myTestKey", key);
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Return a no‑op appender; its behaviour is irrelevant for this test.
            return new AppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // For the purpose of this test the event never marks end‑of‑life.
            return false;
        }
    }
}

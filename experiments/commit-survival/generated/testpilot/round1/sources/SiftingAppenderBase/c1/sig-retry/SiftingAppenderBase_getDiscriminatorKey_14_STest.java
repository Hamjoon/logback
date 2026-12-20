package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_STest {

    /**
     * Verifies that {@code getDiscriminatorKey()} returns the key supplied by the
     * configured {@link Discriminator}. The test uses a Mockito mock to ensure the
     * method simply delegates to {@code Discriminator#getKey()}.
     */
    @Test
    public void testGetDiscriminatorKey() {
        // Arrange: create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender appender = new TestSiftingAppender();

        // Create a mock Discriminator that returns a known key
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("expectedKey");

        // Inject the mock into the appender
        appender.setDiscriminator(mockDiscriminator);

        // Act: retrieve the discriminator key via the method under test
        String actualKey = appender.getDiscriminatorKey();

        // Assert: the returned key matches the mock's key and the mock was consulted
        assertEquals("expectedKey", actualKey);
        Mockito.verify(mockDiscriminator).getKey();
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for instantiation.
     * The {@code buildAppender} method is not exercised in this test, so it returns {@code null}.
     * The {@code eventMarksEndOfLife} method is also required; for the purpose of this test
     * it simply returns {@code false}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) throws Exception {
            // Not needed for this test
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Not needed for this test – indicate that the event does not mark end‑of‑life.
            return false;
        }
    }
}

package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code setAppenderFactory} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBDTest {

    /**
     * Verifies that the supplied {@link AppenderFactory} is stored inside the
     * {@link SiftingAppenderBase} instance. The test accesses the private
     * {@code appenderFactory} field via reflection and checks object identity.
     */
    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create a concrete SiftingAppenderBase instance and a mock factory.
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<String> mockFactory = (AppenderFactory<String>) Mockito.mock(AppenderFactory.class);

        // Act: invoke the setter under test.
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field must reference the same object we passed.
        Field field = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        field.setAccessible(true);
        Object storedFactory = field.get(appender);
        assertSame("The appenderFactory field should contain the factory passed to setAppenderFactory",
                mockFactory, storedFactory);
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} required for testing.
     * The discriminator is a no‑op implementation because the test does not depend
     * on its behaviour.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        public Discriminator<String> getDiscriminator() {
            return new Discriminator<String>() {
                @Override
                public String getKey() {
                    return "testKey";
                }

                @Override
                public String getDiscriminatingValue(String event) {
                    return "testValue";
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test the event does not mark end‑of‑life.
            return false;
        }
    }
}

package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AppenderFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link SiftingAppenderBase#setAppenderFactory(AppenderFactory)} method.
 */
public class SiftingAppenderBase_setAppenderFactory_7_SBTest {

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} required for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected String getDiscriminatorKey(Object event) {
            // Simple deterministic discriminator for the test – never used in this particular test.
            return "test";
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // For the purpose of this test the event never marks end‑of‑life.
            return false;
        }
    }

    @Test
    public void testSetAppenderFactory() throws Exception {
        // Arrange: create a concrete sifting appender and a mock factory.
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = Mockito.mock(AppenderFactory.class);

        // Act: set the factory via the public setter.
        appender.setAppenderFactory(mockFactory);

        // Assert: the private field 'appenderFactory' now holds the same instance.
        Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object actualFactory = factoryField.get(appender);

        assertSame("The appenderFactory field should reference the mock passed to setAppenderFactory",
                mockFactory, actualFactory);
    }
}

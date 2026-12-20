package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_8_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and inspect the protected {@code parent} field.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create a dummy rolling policy and a mocked FileAppender
        DummyRollingPolicy policy = new DummyRollingPolicy();
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);

        // Act: set the parent appender
        policy.setParent(mockAppender);

        // Use reflection to read the protected 'parent' field
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object parentValue = parentField.get(policy);

        // Assert: the field should reference the mock we passed
        assertSame("parent field should be the same instance passed to setParent", mockAppender, parentValue);

        // Act again: set parent to null
        policy.setParent(null);
        Object parentAfterNull = parentField.get(policy);

        // Assert: the field should now be null
        assertNull("parent field should be null after setting null", parentAfterNull);
    }
}

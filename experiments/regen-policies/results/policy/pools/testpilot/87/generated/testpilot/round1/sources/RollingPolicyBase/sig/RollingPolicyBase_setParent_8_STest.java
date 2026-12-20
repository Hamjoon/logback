package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_8_STest {

    /**
     * Verifies that {@code setParent} stores the supplied appender in the
     * {@code parent} field of {@link RollingPolicyBase}. The test uses a
     * concrete anonymous subclass of {@code RollingPolicyBase} because the
     * class itself is abstract. Reflection is employed to read the protected
     * {@code parent} field.
     */
    @Test
    public void testSetParent() throws Exception {
        // Arrange: create a mock FileAppender and a concrete RollingPolicyBase instance
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        RollingPolicyBase<Object> policy = new RollingPolicyBase<Object>() {
            @Override
            public void rollover() {
                // no‑op for testing
            }
        };

        // Act: set the parent appender
        policy.setParent(mockAppender);

        // Assert: the internal 'parent' field must reference the same mock
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(policy);
        assertSame("The parent field should contain the appender passed to setParent()", mockAppender, actualParent);

        // Act again: clear the parent by passing null
        policy.setParent(null);

        // Assert: the field should now be null
        Object clearedParent = parentField.get(policy);
        assertNull("The parent field should be null after setParent(null)", clearedParent);
    }
}

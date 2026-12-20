package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.RolloverFailure;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingPolicyBase_setParent_9_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Create a minimal concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void rollover() throws RolloverFailure {
                // no‑op for the purpose of this test
            }
        };

        // Mock a FileAppender
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);

        // Set the parent and verify via reflection that the field was assigned
        policy.setParent(mockAppender);
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object storedParent = parentField.get(policy);
        assertSame("The parent field should reference the mock appender", mockAppender, storedParent);

        // Set the parent to null and verify the field is cleared
        policy.setParent(null);
        assertNull("The parent field should be null after setting null", parentField.get(policy));
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class RollingPolicyBase_setParent_8_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Create a minimal concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase<Object> policy = new RollingPolicyBase<Object>() {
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

            @Override
            public void rollover() {
                // no‑op
            }

            @Override
            public String getActiveFileName() {
                return null;
            }
        };

        // Mock a FileAppender
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);

        // Invoke the method under test
        policy.setParent(mockAppender);

        // Verify that the protected 'parent' field now holds the mock appender
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(policy);

        assertSame("The parent field should reference the appender passed to setParent",
                mockAppender, actualParent);
    }
}

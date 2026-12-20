package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Test for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_9_STest {

    // Minimal concrete implementation of the abstract RollingPolicyBase
    private static class DummyRollingPolicy extends RollingPolicyBase<Object> {
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public void rollover() { /* no‑op */ }

        @Override
        public String getActiveFileName() { return null; }
    }

    @Test
    public void testSetParent() throws Exception {
        // Arrange: mock a FileAppender and its Context
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockAppender.getContext()).thenReturn(mockContext);

        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Act: set the parent appender
        policy.setParent(mockAppender);

        // Assert: the protected 'parent' field is set to the mock appender
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object parentValue = parentField.get(policy);
        assertSame("Parent field should reference the supplied appender", mockAppender, parentValue);

        // NOTE: In the current Logback version, setParent does not automatically
        // propagate the appender's context to the policy. Therefore we only
        // verify that the parent reference is correctly stored.
    }
}

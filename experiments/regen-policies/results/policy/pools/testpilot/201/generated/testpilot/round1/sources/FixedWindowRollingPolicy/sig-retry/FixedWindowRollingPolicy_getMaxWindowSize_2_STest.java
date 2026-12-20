package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_STest {

    /**
     * A minimal {@link FileAppender} implementation that can be used as the
     * parent of a {@link FixedWindowRollingPolicy}.  The only requirement for the
     * policy to start is that {@code isPrudent()} returns {@code false} and that
     * the appender has a non‑null {@link ch.qos.logback.core.Context}.
     */
    private static class DummyFileAppender<E> extends FileAppender<E> {
        @Override
        public boolean isPrudent() {
            // The rolling policy under test does not support prudent mode.
            return false;
        }
    }

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create a dummy appender and attach the rolling policy to it
        // -----------------------------------------------------------------
        DummyFileAppender<Object> dummyAppender = new DummyFileAppender<>();
        dummyAppender.setContext(new ContextBase());
        dummyAppender.setFile("dummy.log");          // required for FileAppender.start()
        dummyAppender.start();

        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(new ContextBase());
        policy.setParent(dummyAppender);             // <-- crucial for start()
        policy.setFileNamePattern("test.%i.log");    // pattern must contain %i
        policy.setMaxIndex(3);                       // expected window size = maxIndex + 1 = 4
        policy.start();                              // now safe – parent is non‑null

        // ---------------------------------------------------------------
        // Act: invoke the protected getMaxWindowSize() via reflection
        // ---------------------------------------------------------------
        Method getMaxWindowSizeMethod = FixedWindowRollingPolicy.class
                .getDeclaredMethod("getMaxWindowSize");
        getMaxWindowSizeMethod.setAccessible(true);
        int maxWindowSize = (Integer) getMaxWindowSizeMethod.invoke(policy);

        // ---------------------------------------------------------------
        // Assert: the computed window size matches the expectation
        // ---------------------------------------------------------------
        assertEquals("maxWindowSize should be maxIndex + 1", 4, maxWindowSize);
    }
}

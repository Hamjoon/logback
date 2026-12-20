package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_23_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it in the test. The generic type is {@link String} because the
     * base class does not impose any restrictions on the event type.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // No‑op – not needed for this test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testDetachAppender() throws Exception {
        // Arrange
        String nameSuccess = "successAppender";
        String nameFailure = "failureAppender";

        // Mock the internal AppenderAttachableImpl that AsyncAppenderBase delegates to.
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<String> mockAai = Mockito.mock(AppenderAttachableImpl.class);
        Mockito.when(mockAai.detachAppender(nameSuccess)).thenReturn(true);
        Mockito.when(mockAai.detachAppender(nameFailure)).thenReturn(false);

        // Create the AsyncAppenderBase instance and inject the mock via reflection.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        aaiField.set(asyncAppender, mockAai);

        // Act & Assert – successful detach
        assertTrue("detachAppender should return true for a successful detach",
                asyncAppender.detachAppender(nameSuccess));
        Mockito.verify(mockAai).detachAppender(nameSuccess);

        // Act & Assert – unsuccessful detach
        assertFalse("detachAppender should return false when the underlying detach fails",
                asyncAppender.detachAppender(nameFailure));
        Mockito.verify(mockAai).detachAppender(nameFailure);
    }
}

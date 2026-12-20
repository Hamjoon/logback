package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests for {@link AsyncAppenderBase#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_21_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and replace its internal {@code aai} field with a mock.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be concrete.
        }
    }

    @Test
    public void testDetachAndStopAllAppenders() throws Exception {
        // Arrange: create the appender and a mock AppenderAttachableImpl.
        TestAsyncAppender appender = new TestAsyncAppender();
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<Object> mockAai = Mockito.mock(AppenderAttachableImpl.class);

        // Use reflection to inject the mock into the private/protected field 'aai'.
        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        aaiField.set(appender, mockAai);

        // Act: invoke the method under test.
        appender.detachAndStopAllAppenders();

        // Assert: the call should be delegated to the mock's method exactly once.
        verify(mockAai).detachAndStopAllAppenders();
        verifyNoMoreInteractions(mockAai);
    }
}

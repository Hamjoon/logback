package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AsyncAppenderBase_detachAndStopAllAppenders_20_SBTest {

    /**
     * Concrete subclass of {@link AsyncAppenderBase} that allows us to inject a
     * mocked {@link AppenderAttachableImpl}. The {@code append} method is a no‑op
     * because the test only concerns the {@code detachAndStopAllAppenders}
     * delegation logic.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        TestAsyncAppender(AppenderAttachableImpl<Object> aai) {
            // The field is protected in the superclass, so we can assign it directly.
            this.aai = aai;
        }

        @Override
        protected void append(Object eventObject) {
            // No operation needed for this test.
        }
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create a mock AppenderAttachableImpl and inject it into the appender.
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<Object> mockAai = mock(AppenderAttachableImpl.class);
        TestAsyncAppender asyncAppender = new TestAsyncAppender(mockAai);

        // Act: invoke the method under test.
        asyncAppender.detachAndStopAllAppenders();

        // Assert: verify that the call was delegated to the underlying AppenderAttachableImpl.
        verify(mockAai, times(1)).detachAndStopAllAppenders();
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockAai);
    }
}

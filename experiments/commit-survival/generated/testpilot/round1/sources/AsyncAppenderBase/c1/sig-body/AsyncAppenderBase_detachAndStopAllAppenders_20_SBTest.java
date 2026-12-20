package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;

/**
 * Tests that {@link AsyncAppenderBase#detachAndStopAllAppenders()} correctly
 * delegates to the underlying {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_20_SBTest {

    /**
     * Verifies that calling {@code detachAndStopAllAppenders()} on the async appender
     * results in a single invocation of {@code detachAndStopAllAppenders()} on its
     * internal {@code AppenderAttachableImpl} instance.
     */
    @Test
    public void testDetachAndStopAllAppenders() {
        // Create a mock of the internal AppenderAttachableImpl
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<Object> mockAai = Mockito.mock(AppenderAttachableImpl.class);

        // Instantiate a concrete AsyncAppenderBase that uses the mock
        TestAsyncAppender appender = new TestAsyncAppender(mockAai);

        // Invoke the method under test
        appender.detachAndStopAllAppenders();

        // Verify that the delegate method was called exactly once
        Mockito.verify(mockAai, times(1)).detachAndStopAllAppenders();
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} that allows injection
     * of a mocked {@link AppenderAttachableImpl}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        TestAsyncAppender(AppenderAttachableImpl<Object> aai) {
            // The field is protected in the superclass, so we can replace it directly.
            this.aai = aai;
        }

        // No additional behaviour needed for this test.
    }
}

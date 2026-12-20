package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link AsyncAppenderBase#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_20_STest {

    /**
     * Verifies that {@code detachAndStopAllAppenders()} detaches every attached
     * appender and invokes {@code stop()} on each of them.
     */
    @Test
    public void testDetachAndStopAllAppenders() {
        // Create a concrete AsyncAppenderBase instance (the abstract method `append`
        // is not used in this test, so a no‑op implementation is sufficient).
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op
            }
        };

        // Create a mock appender and give it a deterministic name.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("MOCK");

        // Attach the mock appender to the async appender.
        asyncAppender.addAppender(mockAppender);
        assertNotNull("Appender should be attached before detaching",
                asyncAppender.getAppender("MOCK"));

        // Invoke the method under test.
        asyncAppender.detachAndStopAllAppenders();

        // Verify that the mock appender's stop() method was called exactly once.
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // Verify that the appender is no longer attached.
        assertNull("Appender should be detached after detachAndStopAllAppenders()",
                asyncAppender.getAppender("MOCK"));
    }
}

package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code error(SAXParseException)} method of {@link SaxEventRecorder}.
 */
public class SaxEventRecorder_error_13_STest {

    @Test
    public void testError() {
        // Arrange – create a recorder with a mocked Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // SaxEventRecorder does not have a no‑arg constructor; use the constructor that
        // accepts a Context (the simplest one provided by the library).
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Create a SAXParseException to pass to the method under test
        SAXParseException spe = new SAXParseException("test error", null, null, 1, 2);

        // Act – invoke error and capture the thrown exception
        SAXException thrown = null;
        try {
            recorder.error(spe);
            fail("Expected a SAXException to be thrown");
        } catch (SAXException e) {
            thrown = e;
        }

        // Assert – the thrown exception should be the same instance that was passed in
        assertSame("The method should re‑throw the original SAXParseException", spe, thrown);

        // Verify that an error Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("The status level should be ERROR", Status.ERROR, capturedStatus.getLevel());
        assertThat("The status message should contain the original error message",
                capturedStatus.getMessage(), containsString("test error"));
        assertSame("The throwable attached to the status should be the original exception",
                spe, capturedStatus.getThrowable());
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_closeOutputStream_6_SBTest {

    /**
     * A thin concrete subclass that exposes the protected {@code closeOutputStream()}
     * method as a public one so that it can be invoked from the test.
     */
    private static class TestableAppender<E> extends OutputStreamAppender<E> {
        public void publicCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // ---------- SUCCESS CASE ----------
        TestableAppender<Object> successAppender = new TestableAppender<>();

        // mock the output stream and encoder
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<Object> mockEncoder = (LayoutWrappingEncoder<Object>) Mockito.mock(LayoutWrappingEncoder.class);

        // inject mocks
        successAppender.setOutputStream(mockOut);
        successAppender.setEncoder(mockEncoder);

        // invoke the method under test
        successAppender.publicCloseOutputStream();

        // verify that encoder.close() and outputStream.close() were called
        Mockito.verify(mockEncoder).close();
        Mockito.verify(mockOut).close();

        // the internal outputStream field should have been cleared (set to null)
        java.lang.reflect.Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        assertNull("outputStream should be null after successful close", outField.get(successAppender));

        // no error status should have been added – we can verify that by spying on the appender
        TestableAppender<Object> spySuccess = Mockito.spy(successAppender);
        spySuccess.publicCloseOutputStream(); // nothing to close, should be a no‑op
        Mockito.verify(spySuccess, Mockito.never()).addStatus(Mockito.any());

        // ---------- FAILURE CASE ----------
        TestableAppender<Object> failureAppender = new TestableAppender<>();

        // mock a stream whose close() throws IOException
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOut).close();

        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<Object> badEncoder = (LayoutWrappingEncoder<Object>) Mockito.mock(LayoutWrappingEncoder.class);

        failureAppender.setOutputStream(badOut);
        failureAppender.setEncoder(badEncoder);

        // spy to capture the status added
        TestableAppender<Object> spyFailure = Mockito.spy(failureAppender);

        // invoke – this should catch the IOException and add an ErrorStatus
        spyFailure.publicCloseOutputStream();

        // encoder should still be closed
        Mockito.verify(badEncoder).close();

        // verify that an ErrorStatus with the expected message was added
        Mockito.verify(spyFailure).addStatus(Mockito.argThat(new ArgumentMatcher<ch.qos.logback.core.status.Status>() {
            @Override
            public boolean matches(ch.qos.logback.core.status.Status status) {
                return status instanceof ErrorStatus &&
                        status.getMessage().contains("Could not close output stream for OutputStreamAppender.");
            }
        }));

        // the outputStream field should remain non‑null because closing failed
        outField.setAccessible(true);
        assertNotNull("outputStream should remain non‑null after failed close", outField.get(spyFailure));
    }
}

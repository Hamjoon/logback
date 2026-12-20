package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_STest {

    /**
     * A minimal concrete subclass that exposes the protected {@code outputStream}
     * field via a public getter. No real encoding is performed – the encoder is
     * only required to satisfy the generic type constraints of {@link OutputStreamAppender}.
     */
    private static class TestableAppender extends OutputStreamAppender<Object> {
        public OutputStream getProtectedOutputStream() {
            return this.outputStream;
        }
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // Arrange: create a fresh appender and a dummy output stream.
        TestableAppender appender = new TestableAppender();

        // The encoder is mandatory for the generic type but is not used in this test.
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(event -> "dummy");
        appender.setEncoder(encoder);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: set the output stream.
        appender.setOutputStream(baos);

        // Assert: the protected field should now reference the same instance.
        assertSame("outputStream should be the instance passed to setOutputStream",
                baos, appender.getProtectedOutputStream());

        // Act again with a different stream (including null) to verify replacement.
        OutputStream another = new ByteArrayOutputStream();
        appender.setOutputStream(another);
        assertSame("outputStream should be replaced by the new instance",
                another, appender.getProtectedOutputStream());

        // Finally, setting null should clear the reference.
        appender.setOutputStream(null);
        assertNull("outputStream should be null after setting null",
                appender.getProtectedOutputStream());
    }
}

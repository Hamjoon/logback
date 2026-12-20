package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_STest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Arrange: create a fresh appender and a dummy output stream.
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // The encoder is mandatory for the generic type but is not used in this test.
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "dummy";
            }
        });
        appender.setEncoder(encoder);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: set the output stream.
        appender.setOutputStream(baos);

        // Assert: the getter should now reference the same instance.
        assertSame(
                "outputStream should be the instance passed to setOutputStream",
                baos,
                appender.getOutputStream()
        );

        // Act again with a different stream (including null) to verify replacement.
        OutputStream another = new ByteArrayOutputStream();
        appender.setOutputStream(another);
        assertSame(
                "outputStream should be replaced by the new instance",
                another,
                appender.getOutputStream()
        );

        // Finally, setting null should clear the reference.
        appender.setOutputStream(null);
        assertNull(
                "outputStream should be null after setting null",
                appender.getOutputStream()
        );
    }
}

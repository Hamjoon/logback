package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link OutputStreamAppender#writeByteArrayToOutputStreamWithPossibleFlush(byte[])}.
 */
public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBTest {

    /**
     * A thin concrete subclass that exposes the protected method for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        TestableOutputStreamAppender(OutputStream os, boolean immediateFlush) {
            this.outputStream = os;
            this.immediateFlush = immediateFlush;
        }

        /** expose the protected method */
        void invokeWrite(byte[] bytes) throws IOException {
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // Arrange common data
        byte[] payload = "test".getBytes("UTF-8");

        // ---- Scenario 1: immediateFlush = true ----
        OutputStream mockOsFlush = Mockito.mock(OutputStream.class);
        TestableOutputStreamAppender<Object> appenderFlush = new TestableOutputStreamAppender<>(mockOsFlush, true);

        // Act
        appenderFlush.invokeWrite(payload);

        // Assert
        Mockito.verify(mockOsFlush, Mockito.times(1)).write(Mockito.eq(payload));
        Mockito.verify(mockOsFlush, Mockito.times(1)).flush();

        // ---- Scenario 2: immediateFlush = false ----
        OutputStream mockOsNoFlush = Mockito.mock(OutputStream.class);
        TestableOutputStreamAppender<Object> appenderNoFlush = new TestableOutputStreamAppender<>(mockOsNoFlush, false);

        // Act
        appenderNoFlush.invokeWrite(payload);

        // Assert
        Mockito.verify(mockOsNoFlush, Mockito.times(1)).write(Mockito.eq(payload));
        // flush must not be called
        Mockito.verify(mockOsNoFlush, Mockito.never()).flush();
    }
}

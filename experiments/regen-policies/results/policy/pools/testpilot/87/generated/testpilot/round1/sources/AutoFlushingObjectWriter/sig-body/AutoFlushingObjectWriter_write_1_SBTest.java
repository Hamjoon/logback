package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import org.mockito.Mockito;

/**
 * Tests the {@link AutoFlushingObjectWriter#write(Object)} method.
 * The test verifies that:
 * <ul>
 *   <li>The object is written to the underlying {@link ObjectOutputStream}.</li>
 *   <li>The stream is flushed after the write.</li>
 *   <li>The {@code preventMemoryLeak()} hook is invoked.</li>
 * </ul>
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    /**
     * A concrete subclass that exposes the {@code preventMemoryLeak()} hook
     * so we can assert that it has been called.
     */
    private static class TestWriter extends AutoFlushingObjectWriter {
        boolean preventMemoryLeakCalled = false;

        TestWriter(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        protected void preventMemoryLeak() {
            preventMemoryLeakCalled = true;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange ------------------------------------------------------------
        // a dummy output stream – the real bytes are irrelevant for this test
        ByteArrayOutputStream dummySink = new ByteArrayOutputStream();

        // create the writer under test
        TestWriter writer = new TestWriter(dummySink);

        // replace the internal ObjectOutputStream with a Mockito spy
        ObjectOutputStream realOos = new ObjectOutputStream(dummySink);
        ObjectOutputStream spyOos = Mockito.spy(realOos);

        // the field name used by AutoFlushingObjectWriter (as shown in the comment)
        Field oosField = AutoFlushingObjectWriter.class.getDeclaredField("objectOutputStream");
        oosField.setAccessible(true);
        oosField.set(writer, spyOos);

        String payload = "test-payload";

        // Act ----------------------------------------------------------------
        writer.write(payload);

        // Assert -------------------------------------------------------------
        // 1. The object was written to the underlying ObjectOutputStream
        Mockito.verify(spyOos, Mockito.times(1)).writeObject(payload);

        // 2. The stream was flushed after the write
        Mockito.verify(spyOos, Mockito.times(1)).flush();

        // 3. The preventMemoryLeak hook was invoked
        assertThat("preventMemoryLeak should have been called", writer.preventMemoryLeakCalled, is(true));
    }
}

package ch.qos.logback.core.net;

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
 *   <li>The internal {@code reset()} (the memory‑leak‑prevention hook) is invoked.</li>
 * </ul>
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------
        // a dummy output stream – the real bytes are irrelevant for this test
        ByteArrayOutputStream dummySink = new ByteArrayOutputStream();

        // create the writer under test using the constructor that accepts an
        // ObjectOutputStream and a buffer size (the buffer size is not used by
        // the implementation we are testing, so we can pass any int, e.g. 0)
        ObjectOutputStream realOos = new ObjectOutputStream(dummySink);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(realOos, 0);

        // replace the internal ObjectOutputStream with a Mockito spy
        ObjectOutputStream spyOos = Mockito.spy(realOos);
        Field oosField = AutoFlushingObjectWriter.class.getDeclaredField("objectOutputStream");
        oosField.setAccessible(true);
        oosField.set(writer, spyOos);

        String payload = "test-payload";

        // --------------------------------------------------------------
        // Act
        // --------------------------------------------------------------
        writer.write(payload);

        // --------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------
        // 1. The object was written to the underlying ObjectOutputStream
        Mockito.verify(spyOos, Mockito.times(1)).writeObject(payload);

        // 2. The stream was flushed after the write
        Mockito.verify(spyOos, Mockito.times(1)).flush();

        // 3. The memory‑leak‑prevention hook (reset) was invoked
        Mockito.verify(spyOos, Mockito.times(1)).reset();

        // Additional sanity check – the writer should still be usable
        assertThat(writer, notNullValue());
    }
}

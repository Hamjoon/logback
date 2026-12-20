package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link AutoFlushingObjectWriter#write(Object)}.
 */
public class AutoFlushingObjectWriter_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a real byte array output stream wrapped with a Mockito spy
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // ObjectOutputStream that writes to the spied OutputStream
        ObjectOutputStream oos = new ObjectOutputStream(spyOut);

        // AutoFlushingObjectWriter writes objects and flushes after each write.
        // The second argument is the flush interval; 1 means flush after every write.
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 1);

        String expected = "testMessage";

        // Act: write the object
        writer.write(expected);

        // Ensure all data is flushed and the stream is closed so we can read it back
        oos.flush();
        oos.close();   // this also closes spyOut

        // Assert 1: the underlying stream was flushed at least once
        Mockito.verify(spyOut, Mockito.atLeastOnce()).flush();

        // Assert 2: the serialized form can be deserialized and equals the original object
        ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(realOut.toByteArray()));
        Object actual = ois.readObject();
        assertEquals("Deserialized object should match the original", expected, actual);
    }
}

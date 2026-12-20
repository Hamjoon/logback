package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AutoFlushingObjectWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class AutoFlushingObjectWriter_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a byte array output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(baos);

        // Act: write a simple, serializable object
        String payload = "logback-test-string";
        writer.write(payload);
        // Ensure the writer is closed so that the stream is in a consistent state
        writer.close();

        // Assert: the underlying byte array should contain data (i.e., the write flushed)
        assertTrue("The underlying stream should contain data after write()", baos.size() > 0);

        // Deserialize the data back and verify it matches the original object
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object readObject = ois.readObject();
            assertEquals("The deserialized object should equal the original payload", payload, readObject);
        }
    }
}

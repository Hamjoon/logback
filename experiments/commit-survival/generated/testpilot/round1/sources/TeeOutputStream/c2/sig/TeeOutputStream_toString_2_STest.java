package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class TeeOutputStream_toString_2_STest {

    @Test
    public void testToString() throws IOException {
        // Arrange: two independent ByteArrayOutputStreams
        ByteArrayOutputStream primary = new ByteArrayOutputStream();
        ByteArrayOutputStream copy = new ByteArrayOutputStream();

        TeeOutputStream tee = new TeeOutputStream(primary, copy);

        // Act: write a known string
        String payload = "Hello World!";
        tee.write(payload.getBytes("UTF-8"));
        tee.flush();

        // Assert: the TeeOutputStream's toString() should reflect the data written
        // (the implementation forwards to the second stream which is used for capture)
        assertEquals(payload, tee.toString());

        // Additionally, both underlying streams must contain the same data
        assertEquals(payload, primary.toString("UTF-8"));
        assertEquals(payload, copy.toString("UTF-8"));
    }
}

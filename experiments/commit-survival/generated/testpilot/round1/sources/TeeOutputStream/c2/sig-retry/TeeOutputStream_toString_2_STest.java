package ch.qos.logback.core.testUtil;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class TeeOutputStream_toString_2_STest {

    @Test
    public void testToString() throws IOException {
        // Arrange: two independent ByteArrayOutputStreams wrapped in PrintStreams
        ByteArrayOutputStream primary = new ByteArrayOutputStream();
        ByteArrayOutputStream copy = new ByteArrayOutputStream();

        PrintStream primaryPs = new PrintStream(primary, true, StandardCharsets.UTF_8.name());
        PrintStream copyPs = new PrintStream(copy, true, StandardCharsets.UTF_8.name());

        TeeOutputStream tee = new TeeOutputStream(primaryPs, copyPs);

        // Act: write a known string
        String payload = "Hello World!";
        tee.write(payload.getBytes(StandardCharsets.UTF_8));
        tee.flush();

        // Assert: the TeeOutputStream's toString() should reflect the data written
        // (the implementation forwards to the second stream which is used for capture)
        assertEquals(payload, tee.toString());

        // Additionally, both underlying streams must contain the same data
        assertEquals(payload, primary.toString(StandardCharsets.UTF_8.name()));
        assertEquals(payload, copy.toString(StandardCharsets.UTF_8.name()));
    }
}

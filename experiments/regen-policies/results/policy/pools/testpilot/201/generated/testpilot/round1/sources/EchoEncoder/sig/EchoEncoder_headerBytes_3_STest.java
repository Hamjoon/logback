package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoEncoder_headerBytes_3_STest {

    @Test
    public void testHeaderBytes() {
        // Create an EchoEncoder instance. The generic type is irrelevant for headerBytes().
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // The encoder must be started before use, as per EncoderBase contract.
        encoder.start();

        // EchoEncoder does not define any header, so headerBytes() should return null.
        byte[] header = encoder.headerBytes();

        // Verify that the returned header is null.
        assertThat("EchoEncoder.headerBytes() should return null", header, nullValue());

        // Clean up.
        encoder.stop();
    }
}

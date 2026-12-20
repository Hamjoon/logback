package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class EncoderBase_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a minimal concrete EncoderBase instance
        EncoderBase<String> encoder = new EncoderBase<String>() {
            @Override
            public byte[] encode(String event) {
                return new byte[0];
            }

            @Override
            public byte[] headerBytes() {
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                return new byte[0];
            }
        };

        // Force the protected 'started' flag to true via reflection
        Field startedField = EncoderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(encoder, true);

        // Verify the flag is true before invoking stop()
        assertTrue((Boolean) startedField.get(encoder));

        // Invoke the method under test
        encoder.stop();

        // After stop(), the flag must be false
        assertFalse((Boolean) startedField.get(encoder));
    }
}

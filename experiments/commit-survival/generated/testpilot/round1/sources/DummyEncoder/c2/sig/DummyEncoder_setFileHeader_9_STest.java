package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DummyEncoder_setFileHeader_9_STest {

    @Test
    public void testSetFileHeader() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Initially the file header should be null
        assertNull("Initial file header should be null", encoder.getFileHeader());

        // Set a non‑empty header and verify it is stored correctly
        String header = "MyFileHeader";
        encoder.setFileHeader(header);
        assertEquals("File header should match the value set", header, encoder.getFileHeader());

        // Set an empty string as header and verify
        encoder.setFileHeader("");
        assertEquals("File header should be an empty string", "", encoder.getFileHeader());

        // Set null as header and verify that it resets to null
        encoder.setFileHeader(null);
        assertNull("File header should be null after setting null", encoder.getFileHeader());
    }
}

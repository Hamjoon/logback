package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.testUtil.DummyEncoder
// public void setFileHeader(String fileHeader)
public class DummyEncoder_setFileHeader_9_STest {

    @Test
    public void testSetFileHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a non‑null header is stored correctly
        String header = "TestHeader";
        encoder.setFileHeader(header);
        assertEquals("The file header should be set to the provided value", header, encoder.getFileHeader());

        // Verify that setting a null header clears the stored value
        encoder.setFileHeader(null);
        assertNull("The file header should be null after setting a null value", encoder.getFileHeader());
    }
}

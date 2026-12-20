package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DummyEncoder_setFileHeader_9_SBTest {

    @Test
    public void testSetFileHeader() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // set a non‑null header and verify the internal state
        String header = "MyFileHeader";
        encoder.setFileHeader(header);

        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        Object storedHeader = fileHeaderField.get(encoder);
        assertEquals("The fileHeader field should contain the value passed to setFileHeader",
                     header, storedHeader);

        // set a null header and verify the internal state becomes null
        encoder.setFileHeader(null);
        Object storedHeaderAfterNull = fileHeaderField.get(encoder);
        assertNull("The fileHeader field should be null after setting a null header",
                   storedHeaderAfterNull);
    }
}

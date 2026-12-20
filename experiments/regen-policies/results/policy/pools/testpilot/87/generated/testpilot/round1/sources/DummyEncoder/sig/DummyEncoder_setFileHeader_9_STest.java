package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DummyEncoder_setFileHeader_9_STest {

    @Test
    public void testSetFileHeader() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a non‑null header is stored correctly
        String header = "MyHeader";
        encoder.setFileHeader(header);
        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        assertEquals(header, fileHeaderField.get(encoder));

        // Verify that a null header clears the stored value
        encoder.setFileHeader(null);
        assertNull(fileHeaderField.get(encoder));
    }
}

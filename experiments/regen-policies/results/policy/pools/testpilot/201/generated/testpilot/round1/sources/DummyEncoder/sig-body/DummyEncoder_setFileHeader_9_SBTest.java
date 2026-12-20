package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_setFileHeader_9_SBTest {

    @Test
    public void testSetFileHeader() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // first, set a non‑null header and verify the private field is updated
        String header = "MyHeader";
        encoder.setFileHeader(header);

        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        Object actualHeader = fileHeaderField.get(encoder);
        assertEquals("The fileHeader field should contain the value passed to setFileHeader", header, actualHeader);

        // second, set a null header and verify the field becomes null
        encoder.setFileHeader(null);
        Object actualHeaderAfterNull = fileHeaderField.get(encoder);
        assertNull("The fileHeader field should be null after setting a null header", actualHeaderAfterNull);
    }
}

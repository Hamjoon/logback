package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        DummyEncoder encoder = new DummyEncoder();
        String header = encoder.getFileHeader();

        // The header should never be null
        assertNotNull("Header should not be null", header);
        // DummyEncoder is defined to return the literal string "dummy"
        assertEquals("dummy", header);
    }
}

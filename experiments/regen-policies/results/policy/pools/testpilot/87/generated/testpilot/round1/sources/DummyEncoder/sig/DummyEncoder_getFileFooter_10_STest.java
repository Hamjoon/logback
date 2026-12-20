package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_STest {

    @Test
    public void testGetFileFooter() {
        DummyEncoder encoder = new DummyEncoder();
        String footer = encoder.getFileFooter();
        assertNull("File footer should be null by default", footer);
    }
}

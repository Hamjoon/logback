package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the footer bytes
        byte[] footer = encoder.footerBytes();

        // Assert: by default DummyEncoder does not provide a footer, so the result should be null
        assertNull("DummyEncoder.footerBytes() should return null when no footer is defined", footer);
    }
}

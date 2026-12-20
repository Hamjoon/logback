package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_header_5_STest {

    @Test
    public void testHeader() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] header = encoder.header();

        // Assert
        assertNotNull("Header should not be null", header);
        assertArrayEquals("Header should match CoreConstants.BOM_UTF8", CoreConstants.BOM_UTF8, header);
    }
}

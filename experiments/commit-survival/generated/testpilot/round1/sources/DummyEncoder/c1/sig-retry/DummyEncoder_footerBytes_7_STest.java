package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] footer = encoder.footerBytes();

        // Assert
        // By default DummyEncoder does not provide a footer, so the method should return null.
        assertNull("footerBytes() should return null by default", footer);
    }
}

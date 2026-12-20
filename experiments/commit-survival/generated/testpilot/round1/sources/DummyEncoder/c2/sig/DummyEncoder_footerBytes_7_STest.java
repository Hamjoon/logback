package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class DummyEncoder_footerBytes_7_STest {

    @Test
    public void testFooterBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] footer = encoder.footerBytes();

        // Assert
        assertNotNull("footerBytes() should not return null", footer);
        byte[] expected = "footer".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("footerBytes() should return the expected byte sequence", expected, footer);
        // Additional sanity check: length should match
        assertEquals("footer length should match expected", expected.length, footer.length);
    }
}

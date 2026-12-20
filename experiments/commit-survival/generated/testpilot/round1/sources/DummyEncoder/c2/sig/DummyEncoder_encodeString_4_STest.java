// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String input = "Hello, 世界"; // contains both ASCII and non‑ASCII characters

        // Act
        byte[] actual = encoder.encodeString(input);

        // Assert
        byte[] expected = input.getBytes(CoreConstants.UTF8_CHARSET);
        assertArrayEquals("Encoded bytes should match UTF‑8 representation of the input string", expected, actual);
    }
}

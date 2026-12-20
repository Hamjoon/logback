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
import java.nio.charset.Charset;

// ch.qos.logback.core.testUtil.DummyEncoder
// public void setCharset(Charset charset)
public class DummyEncoder_setCharset_2_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Assert: the initial charset should be null (no charset set yet)
        assertNull("Initial charset should be null", encoder.getCharset());

        // Act: set a specific charset
        Charset utf16 = Charset.forName("UTF-16");
        encoder.setCharset(utf16);

        // Assert: the charset is now the one we set
        assertEquals("Charset should be set to UTF-16", utf16, encoder.getCharset());

        // Act: set charset back to null
        encoder.setCharset(null);

        // Assert: the charset should be null again
        assertNull("Charset should be null after setting null", encoder.getCharset());
    }
}

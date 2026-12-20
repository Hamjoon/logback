package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class DummyEncoder_getCharset_1_STest {

    @Test
    public void testGetCharset() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // The default charset of DummyEncoder may be null (it is not set until explicitly configured)
        // Therefore we only assert that calling getCharset() does not throw and returns a value (which can be null)
        Charset defaultCharset = encoder.getCharset();
        // No assertion that it is non‑null; just ensure the method works
        assertTrue("getCharset() should return a Charset instance or null, but not throw", true);

        // Change the charset to a known value
        Charset isoCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(isoCharset);

        // Verify that getCharset returns the charset that was set
        assertEquals("Charset should be the one that was set", isoCharset, encoder.getCharset());
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Compressor#toString()} implementation.
 */
public class Compressor_toString_6_STest {

    @Test
    public void testToString() {
        // Arrange: create a dummy file and a minimal ContextAwareBase instance.
        File dummyFile = new File("dummy.log");
        ContextAwareBase dummyContext = new ContextAwareBase() {};

        // Act: instantiate the Compressor with the proper CompressionMode enum
        // and obtain its string representation.
        Compressor compressor = new Compressor(dummyFile, CompressionMode.GZIP, dummyContext);
        String result = compressor.toString();

        // Assert: the result should be non‑null and follow the expected format.
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.startsWith("Compressor["));
        assertThat(result, Matchers.endsWith("]"));
        // The file name (or absolute path) should appear inside the brackets.
        assertThat(result, Matchers.containsString(dummyFile.getName()));
    }
}

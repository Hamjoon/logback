package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link DummyEncoder#getFileHeader()}.
 */
public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        // Arrange: create a DummyEncoder instance and start it so that the header is initialized
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.start();   // <-- important: initialise internal state

        try {
            // Act: retrieve the file header
            String header = encoder.getFileHeader();

            // Assert: the header should be the expected constant and not null
            assertNotNull("File header should not be null", header);
            assertThat("File header should match the expected value",
                    header, Matchers.equalTo("dummyHeader"));
        } finally {
            // Clean‑up: stop the encoder to release any resources
            encoder.stop();
        }
    }
}

package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DummyEncoder#getFileHeader()}.
 */
public class DummyEncoder_getFileHeader_8_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a fresh encoder instance.
        DummyEncoder encoder = new DummyEncoder();

        // By default the file header should be null.
        assertThat("Default file header should be null", encoder.getFileHeader(), Matchers.nullValue());

        // Define a header and set it via the public setter.
        String expectedHeader = "MyTestHeader";
        encoder.setFileHeader(expectedHeader);

        // The getter should now return the value that was set.
        assertThat("File header should match the value set via setFileHeader()", 
                   encoder.getFileHeader(), Matchers.is(expectedHeader));
    }
}

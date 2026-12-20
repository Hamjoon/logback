// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        // Arrange: create a DummyEncoder instance
        DummyEncoder<Object> encoder = new DummyEncoder<>();

        // Act: retrieve the file header
        String header = encoder.getFileHeader();

        // Assert: the header should be the expected constant and not null
        assertNotNull("File header should not be null", header);
        assertThat("File header should match the expected value",
                header, Matchers.equalTo("dummyHeader"));
    }
}

package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DummyEncoder#getFileFooter()}.
 */
public class DummyEncoder_getFileFooter_10_STest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create a fresh DummyEncoder instance and set a footer.
        DummyEncoder encoder = new DummyEncoder();
        encoder.setFileFooter(CoreConstants.LINE_SEPARATOR);

        // Act: retrieve the file footer.
        String footer = encoder.getFileFooter();

        // Assert: the footer should be the line separator defined by CoreConstants.
        assertNotNull("Footer should not be null", footer);
        assertThat("Footer should match CoreConstants.LINE_SEPARATOR",
                footer, Matchers.equalTo(CoreConstants.LINE_SEPARATOR));
    }
}

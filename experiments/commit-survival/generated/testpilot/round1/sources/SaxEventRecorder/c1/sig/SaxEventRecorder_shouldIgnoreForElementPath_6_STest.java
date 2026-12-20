package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_STest {

    @Test
    public void testShouldIgnoreForElementPath() {
        // Arrange: create a recorder with a simple Context implementation
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act & Assert: the recorder should ignore the special "ignore" tag defined in CoreConstants
        assertTrue("The recorder must ignore the tag defined by CoreConstants.XML_PARSING_IGNORE",
                recorder.shouldIgnoreForElementPath(CoreConstants.XML_PARSING_IGNORE));

        // Act & Assert: any other tag name must not be ignored
        assertFalse("The recorder must not ignore arbitrary tag names",
                recorder.shouldIgnoreForElementPath("someRandomTag"));
    }
}

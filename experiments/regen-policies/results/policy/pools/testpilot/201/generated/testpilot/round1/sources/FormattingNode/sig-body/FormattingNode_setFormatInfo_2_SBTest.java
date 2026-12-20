package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FormattingNode_setFormatInfo_2_SBTest {

    @Test
    public void testSetFormatInfo() throws Exception {
        // Arrange: create a FormattingNode with a mocked Token (constructor requires a Token)
        Token mockToken = Mockito.mock(Token.class);
        FormattingNode node = new FormattingNode(mockToken);

        // Create a FormatInfo instance to set
        FormatInfo formatInfo = new FormatInfo(5, 10, true);

        // Act: set the formatInfo on the node
        node.setFormatInfo(formatInfo);

        // Assert: the private field 'formatInfo' should now reference the same object
        Field field = FormattingNode.class.getDeclaredField("formatInfo");
        field.setAccessible(true);
        Object actual = field.get(node);
        assertSame("formatInfo should be set to the provided instance", formatInfo, actual);

        // Also verify that setting null works as expected
        node.setFormatInfo(null);
        Object afterNull = field.get(node);
        assertNull("formatInfo should be null after setting null", afterNull);
    }
}

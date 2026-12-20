package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code printHeader(StringBuilder)} method of {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_printHeader_4_SBTest {

    @Test
    public void testPrintHeader() {
        // Arrange: a real StringBuilder and a mock that calls real methods
        StringBuilder sb = new StringBuilder();
        ViewStatusMessagesServletBase servlet = Mockito.mock(
                ViewStatusMessagesServletBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Act: invoke the method under test
        servlet.printHeader(sb);

        // Assert: the builder contains exactly the expected HTML fragment
        String expected = ""
                + "  <tr class=\"header\">\r\n"
                + "    <th>Date </th>\r\n"
                + "    <th>Level</th>\r\n"
                + "    <th>Origin</th>\r\n"
                + "    <th>Message</th>\r\n"
                + "  </tr>\r\n";

        assertEquals("Header HTML should match the expected output", expected, sb.toString());
    }
}

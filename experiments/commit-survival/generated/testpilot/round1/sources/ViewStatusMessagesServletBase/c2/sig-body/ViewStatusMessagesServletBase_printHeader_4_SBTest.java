package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code printHeader(StringBuilder)} method of {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_printHeader_4_SBTest {

    @Test
    public void testPrintHeader() {
        // Create a mock of the abstract class that calls real methods
        ViewStatusMessagesServletBase servletBase =
                Mockito.mock(ViewStatusMessagesServletBase.class, Mockito.CALLS_REAL_METHODS);

        StringBuilder sb = new StringBuilder();
        servletBase.printHeader(sb);

        String expected = ""
                + "  <tr class=\"header\">\r\n"
                + "    <th>Date </th>\r\n"
                + "    <th>Level</th>\r\n"
                + "    <th>Origin</th>\r\n"
                + "    <th>Message</th>\r\n"
                + "  </tr>\r\n";

        assertEquals("Header HTML should match the expected format", expected, sb.toString());
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_STest {

    @Test
    public void testGetToList() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }
        };

        // 1. When the "to" property is null, the returned list should be empty
        appender.setTo(null);
        List<String> emptyList = appender.getToList();
        assertNotNull("List must never be null", emptyList);
        assertTrue("List should be empty when 'to' is null", emptyList.isEmpty());

        // 2. When the "to" property contains a comma‑separated list,
        //    getToList() must return the trimmed individual addresses.
        String addresses = "alice@example.com, bob@example.com ,carol@example.com";
        appender.setTo(addresses);
        List<String> toList = appender.getToList();

        assertNotNull(toList);
        assertEquals("Should parse three addresses", 3, toList.size());
        assertEquals("alice@example.com", toList.get(0));
        assertEquals("bob@example.com", toList.get(1));
        assertEquals("carol@example.com", toList.get(2));
    }
}

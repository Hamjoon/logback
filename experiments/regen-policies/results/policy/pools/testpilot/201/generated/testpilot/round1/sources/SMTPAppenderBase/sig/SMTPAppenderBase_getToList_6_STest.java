package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_STest {

    @Test
    public void testGetToList() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Configure the "to" property with a comma‑separated list of e‑mail addresses.
        appender.setTo("alice@example.com, bob@example.org ,carol@example.net");

        // Invoke the method under test.
        List<String> toList = appender.getToList();

        // Verify that the list is correctly parsed and trimmed.
        assertEquals(3, toList.size());
        assertThat(toList, contains(
                "alice@example.com",
                "bob@example.org",
                "carol@example.net"
        ));
    }
}

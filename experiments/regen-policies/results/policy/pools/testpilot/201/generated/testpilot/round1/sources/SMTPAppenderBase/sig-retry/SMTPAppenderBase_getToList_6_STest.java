package ch.qos.logback.core.net;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_STest {

    @Test
    public void testGetToList() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // The real SMTPAppenderBase does not expose a public setter for the "to" field in this
        // test environment, so we set the private field directly via reflection.
        Field toField = SMTPAppenderBase.class.getDeclaredField("to");
        toField.setAccessible(true);
        toField.set(appender, "alice@example.com, bob@example.org ,carol@example.net");

        // Invoke the method under test.
        List<?> toList = appender.getToList();

        // Verify that the list is correctly parsed and trimmed.
        assertEquals(3, toList.size());
        assertThat(toList, contains(
                "alice@example.com",
                "bob@example.org",
                "carol@example.net"
        ));
    }
}

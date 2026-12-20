package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class SMTPAppenderBase_setUsername_37_SBTest {

    @Test
    public void testSetUsername() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete setter
        SMTPAppenderBase<?> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify that a normal value is stored correctly
        String expectedUser = "testUser";
        appender.setUsername(expectedUser);

        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);
        Object actualUser = usernameField.get(appender);
        assertEquals("Username should be set to the provided value", expectedUser, actualUser);

        // Verify that setting null works as expected (clears the field)
        appender.setUsername(null);
        Object clearedUser = usernameField.get(appender);
        assertNull("Username should be null after setting null", clearedUser);
    }
}

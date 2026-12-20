package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBDTest {

    /**
     * Verifies that {@link SMTPAppenderBase#setSubject(String)} stores the supplied
     * value in the internal {@code subjectStr} field. The test uses a concrete
     * subclass of the abstract {@code SMTPAppenderBase} and reflection to read the
     * private field.
     */
    @Test
    public void testSetSubject() throws Exception {
        // Create a minimal concrete implementation of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> buildLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> getSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null; // not needed for this test
            }
        };

        // First, set a non‑null subject and verify the internal state.
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        Object actual = subjectField.get(appender);
        assertEquals("The subjectStr field should contain the value passed to setSubject",
                expectedSubject, actual);

        // Next, set a null subject and verify that the field is cleared.
        appender.setSubject(null);
        Object cleared = subjectField.get(appender);
        assertNull("The subjectStr field should be null after setting a null subject", cleared);
    }
}

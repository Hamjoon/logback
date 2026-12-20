package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#getSubject()}.
 */
public class SMTPAppenderBase_getSubject_10_STest {

    @Test
    public void testGetSubject() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. When a concrete subject string is set, getSubject() must return it.
        // -----------------------------------------------------------------
        appender.setSubject("DirectSubject");
        assertEquals("DirectSubject", appender.getSubject());

        // -----------------------------------------------------------------
        // 2. When the concrete subject is null but a subject layout is supplied,
        //    getSubject() must return the layout's result.
        // -----------------------------------------------------------------
        // clear the explicit subject
        appender.setSubject(null);

        // mock a Layout that returns a fixed string
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn("LayoutSubject");

        // The current Logback version used in the kata does not expose a public
        // setSubjectLayout(...) method.  We therefore inject the mock layout
        // directly via reflection.
        Field subjectLayoutField = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        subjectLayoutField.setAccessible(true);
        subjectLayoutField.set(appender, layout);

        // verify that the layout is used
        assertEquals("LayoutSubject", appender.getSubject());
    }
}

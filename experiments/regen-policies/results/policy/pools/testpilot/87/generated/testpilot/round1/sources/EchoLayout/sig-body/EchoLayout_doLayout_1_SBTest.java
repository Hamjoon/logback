package ch.qos.logback.core.layout;

import ch.qos.logback.core.layout.EchoLayout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_SBTest {

    @Test
    public void testDoLayout() {
        // Arrange: create an EchoLayout instance (generic type can be Object)
        EchoLayout<Object> layout = new EchoLayout<>();

        // Act & Assert: verify normal string handling
        String lineSep = CoreConstants.LINE_SEPARATOR;
        String result = layout.doLayout("hello");
        assertEquals("hello" + lineSep, result);

        // Act & Assert: verify handling of a null event (toString() on null yields "null")
        String nullResult = layout.doLayout(null);
        assertEquals("null" + lineSep, nullResult);
    }
}

package ch.qos.logback.core.layout;

import ch.qos.logback.core.layout.EchoLayout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_SBTest {

    @Test
    public void testDoLayout() {
        // Arrange
        EchoLayout<Object> layout = new EchoLayout<>();
        String lineSep = CoreConstants.LINE_SEPARATOR;

        // Act & Assert – non‑null event
        Object event = "sample";
        String result = layout.doLayout(event);
        assertEquals("sample" + lineSep, result);

        // Act & Assert – null event (String concatenation yields "null")
        Object nullEvent = null;
        String nullResult = layout.doLayout(nullEvent);
        assertEquals("null" + lineSep, nullResult);
    }
}

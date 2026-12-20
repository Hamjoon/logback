package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_SBTest {

    @Test
    public void testDoLayout() {
        // Arrange
        EchoLayout<Object> layout = new EchoLayout<>();
        String event1 = "sample event";
        String event2 = null;

        // Act
        String result1 = layout.doLayout(event1);
        String result2 = layout.doLayout(event2);

        // Assert
        assertEquals(event1 + CoreConstants.LINE_SEPARATOR, result1);
        assertEquals("null" + CoreConstants.LINE_SEPARATOR, result2);
    }
}

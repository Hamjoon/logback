package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_STest {

    @Test
    public void testDoLayout() {
        // Arrange: a simple event whose toString() returns a known value
        class TestEvent {
            private final String payload;
            TestEvent(String payload) { this.payload = payload; }
            @Override
            public String toString() {
                return payload;
            }
        }
        TestEvent event = new TestEvent("expected-output");

        // Act: create the layout, start it (required by LayoutBase), and invoke doLayout
        EchoLayout<TestEvent> layout = new EchoLayout<>();
        layout.start();
        String result = layout.doLayout(event);

        // Assert: EchoLayout appends the line separator after the event's toString()
        assertEquals("expected-output" + CoreConstants.LINE_SEPARATOR, result);
    }
}

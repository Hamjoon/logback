package ch.qos.logback.core.layout;

import ch.qos.logback.core.layout.EchoLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayout_doLayout_1_STest {

    @Test
    public void testDoLayout() {
        // A simple event class whose toString() returns a predictable value.
        class TestEvent {
            private final String payload;
            TestEvent(String payload) { this.payload = payload; }
            @Override public String toString() {
                return "Event:" + payload;
            }
        }

        EchoLayout<TestEvent> layout = new EchoLayout<>();
        TestEvent event = new TestEvent("hello");

        String result = layout.doLayout(event);

        // EchoLayout should simply return the event's toString() value.
        assertEquals("Event:hello", result);
    }
}

package ch.qos.logback.core.layout;

import ch.qos.logback.core.layout.EchoLayout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Assert: EchoLayout should return exactly the event's toString()
        assertEquals("expected-output", result);
    }
}

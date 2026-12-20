package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath whose toString() returns a known value
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("mockPath");

        // Prepare a simple attribute map
        Map<String, String> attrs = new HashMap<>();
        attrs.put("foo", "bar");

        // Act: create the StartEvent and obtain its string representation
        StartEvent event = new StartEvent(mockPath, attrs);
        String result = event.toString();

        // Assert: the result should contain the class name, the mocked path and the attribute entry
        assertThat(result, Matchers.allOf(
                Matchers.containsString("StartEvent"),
                Matchers.containsString("mockPath"),
                Matchers.containsString("foo=bar")
        ));
    }
}

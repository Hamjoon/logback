package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath whose toString() returns a known value
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("MockPath");

        // Prepare a deterministic attribute map (LinkedHashMap preserves insertion order)
        Map<String, String> attrs = new LinkedHashMap<>();
        attrs.put("key1", "value1");
        attrs.put("key2", "value2");

        // Act: create the StartEvent and obtain its string representation
        StartEvent event = new StartEvent(mockPath, attrs);
        String result = event.toString();

        // Assert: the string should contain the class name, the mocked path and the attributes
        assertThat(result, startsWith("StartEvent"));
        assertThat(result, containsString("MockPath"));
        assertThat(result, containsString("key1=value1"));
        assertThat(result, containsString("key2=value2"));
        // The attribute map representation should be enclosed in braces
        assertThat(result, containsString("{key1=value1, key2=value2}"));
    }
}

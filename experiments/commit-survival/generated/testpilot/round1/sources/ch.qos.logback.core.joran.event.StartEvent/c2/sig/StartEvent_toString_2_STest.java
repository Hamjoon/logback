package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath whose toString we control
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("mock/element/path");

        // Prepare a simple attribute map
        Map<String, String> attrs = new HashMap<>();
        attrs.put("attrKey", "attrValue");

        // Act: create the StartEvent and obtain its string representation
        StartEvent event = new StartEvent(mockPath, attrs);
        String result = event.toString();

        // Assert: the result must contain the mocked path and the attribute entry
        assertThat(result, notNullValue());
        assertThat(result, allOf(
                containsString("mock/element/path"),
                containsString("attrKey=attrValue")
        ));
    }
}

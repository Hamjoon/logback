package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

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

        // Mock Attributes to return a deterministic attribute map
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getLength()).thenReturn(2);
        Mockito.when(mockAttrs.getQName(0)).thenReturn("key1");
        Mockito.when(mockAttrs.getValue(0)).thenReturn("value1");
        Mockito.when(mockAttrs.getQName(1)).thenReturn("key2");
        Mockito.when(mockAttrs.getValue(1)).thenReturn("value2");

        // Act: create the StartEvent and obtain its string representation
        // The other constructor arguments (name, value, lineNumber, locator) are not relevant for this test
        StartEvent event = new StartEvent(mockPath,
                                          "someName",
                                          "someValue",
                                          "123",
                                          mockAttrs,
                                          (Locator) null);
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

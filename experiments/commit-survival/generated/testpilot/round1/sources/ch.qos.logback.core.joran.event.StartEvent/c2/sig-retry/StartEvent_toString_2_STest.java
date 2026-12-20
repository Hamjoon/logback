package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StartEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: mock an ElementPath whose toString we control
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.toString()).thenReturn("mock/element/path");

        // Mock Attributes to return a single attribute entry
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getLength()).thenReturn(1);
        Mockito.when(mockAttributes.getQName(0)).thenReturn("attrKey");
        Mockito.when(mockAttributes.getValue(0)).thenReturn("attrValue");

        // Locator is not used by toString, so we can pass null
        Locator locator = null;

        // Act: create the StartEvent and obtain its string representation
        StartEvent event = new StartEvent(
                mockPath,          // element path
                "1",               // line number (dummy)
                "2",               // column number (dummy)
                "test.xml",        // file name (dummy)
                mockAttributes,   // attributes
                locator            // locator
        );
        String result = event.toString();

        // Assert: the result must contain the mocked path and the attribute entry
        assertThat(result, notNullValue());
        assertThat(result, allOf(
                containsString("mock/element/path"),
                containsString("attrKey=attrValue")
        ));
    }
}

package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

public class EndEvent_toString_1_STest {

    @Test
    public void testToString_containsElementName() {
        // Arrange
        String elementName = "sampleElement";
        // The other constructor arguments are not relevant for this test,
        // so we provide empty strings and a mocked Locator.
        String namespace = "";
        String prefix = "";
        Locator locator = Mockito.mock(Locator.class);
        EndEvent event = new EndEvent(elementName, namespace, prefix, locator);

        // Act
        String result = event.toString();

        // Assert
        assertNotNull("toString should not return null", result);
        // The string representation must contain the element name.
        assertThat(result, Matchers.containsString(elementName));
    }
}

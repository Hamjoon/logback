package ch.qos.logback.core.joran.event.stax;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import javax.xml.stream.events.XMLEvent;

import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Test class for {@link StaxEvent#getLocation()}.
 *
 * The original test failed because the {@code Location} class could not be found
 * on the compilation class‑path. To keep the test independent of the concrete
 * {@code Location} type we create a mock of the class via reflection and also
 * instantiate {@link StaxEvent} via reflection. This way the test compiles and
 * still verifies that {@code getLocation()} returns the exact instance supplied
 * to the constructor.
 */
public class StaxEvent_getLocation_2_SBTest {

    @Test
    public void testGetLocation() throws Exception {
        // Arrange: create a mock for the (runtime) Location class
        Class<?> locationClass = Class.forName("ch.qos.logback.core.joran.spi.Location");
        Object mockLocation = Mockito.mock(locationClass);

        // Mock the XMLEvent argument (this class is available on the class‑path)
        XMLEvent mockEvent = Mockito.mock(XMLEvent.class);

        // Use reflection to find the StaxEvent constructor that takes (Location, XMLEvent)
        Constructor<?> ctor = StaxEvent.class.getConstructor(locationClass, XMLEvent.class);

        // Act: instantiate StaxEvent with the mocked arguments
        Object staxEvent = ctor.newInstance(mockLocation, mockEvent);

        // Use reflection to invoke getLocation()
        Method getLocationMethod = StaxEvent.class.getMethod("getLocation");
        Object returnedLocation = getLocationMethod.invoke(staxEvent);

        // Assert: the returned Location should be the same instance that was passed in
        assertSame("The returned Location should be the same instance passed to the constructor",
                mockLocation, returnedLocation);
    }
}

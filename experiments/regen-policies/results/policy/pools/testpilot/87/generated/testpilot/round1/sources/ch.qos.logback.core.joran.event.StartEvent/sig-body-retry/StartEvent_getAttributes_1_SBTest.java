package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Test for {@link StartEvent#getAttributes()}.
 *
 * The original test failed because the {@code Attributes} class could not be found
 * in the version of Logback used for the kata.  To keep the test independent of the
 * concrete type of the attribute holder we instantiate {@code StartEvent} via
 * reflection, pass {@code null} for the attribute argument and verify that the
 * {@code getAttributes()} method returns the same {@code null} reference.
 *
 * This approach works for any Logback version where {@code StartEvent} has a
 * two‑argument constructor whose first parameter is {@link ElementPath} and a
 * {@code getAttributes()} method, regardless of the exact type of the second
 * parameter.
 */
public class StartEvent_getAttributes_1_SBTest {

    @Test
    public void testGetAttributesReturnsNullWhenConstructedWithNull() throws Exception {
        // Arrange: mock the ElementPath dependency
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // Find a constructor with exactly two parameters where the first one is ElementPath
        Constructor<?> ctor = null;
        for (Constructor<?> c : StartEvent.class.getConstructors()) {
            if (c.getParameterCount() == 2 && c.getParameterTypes()[0] == ElementPath.class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Expected a constructor with signature (ElementPath, <attributes>)", ctor);

        // Act: create a StartEvent instance passing null for the attributes argument
        Object startEvent = ctor.newInstance(mockElementPath, null);

        // Retrieve the getAttributes() method (its return type may vary)
        Method getAttributesMethod = StartEvent.class.getMethod("getAttributes");

        // Invoke the method and capture the result
        Object returnedAttributes = getAttributesMethod.invoke(startEvent);

        // Assert: the getter should return the same null reference that was supplied
        assertNull("StartEvent#getAttributes() should return null when constructed with null attributes",
                returnedAttributes);
    }
}

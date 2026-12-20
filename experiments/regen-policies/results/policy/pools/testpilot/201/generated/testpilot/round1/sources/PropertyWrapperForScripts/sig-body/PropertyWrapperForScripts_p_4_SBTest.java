package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyWrapperForScripts_p_4_SBTest {

    @Test
    public void testP() {
        // Arrange: create a spy of the class under test
        PropertyWrapperForScripts wrapper = spy(new PropertyWrapperForScripts());

        // Stub the protected/property method that p() delegates to
        String expectedKey = "myKey";
        String expectedValue = "myValue";
        doReturn(expectedValue).when(wrapper).property(expectedKey);

        // Act: invoke the method under test
        String actual = wrapper.p(expectedKey);

        // Assert: the returned value matches the stubbed one
        assertEquals("p() should return the value from property()", expectedValue, actual);

        // Verify that the delegated method was called exactly once with the correct argument
        verify(wrapper, times(1)).property(expectedKey);
    }
}

package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class PropertyWrapperForScripts_isNull_2_STest {

    @Test
    public void testIsNull() {
        // Arrange: create a mock PropertyContainer
        PropertyContainer mockContainer = mock(PropertyContainer.class);
        when(mockContainer.getProperty("missing")).thenReturn(null);
        when(mockContainer.getProperty("empty")).thenReturn("");
        when(mockContainer.getProperty("present")).thenReturn("someValue");

        // The class under test wraps the PropertyContainer
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(mockContainer);

        // Act & Assert
        assertThat("null property should be reported as null", wrapper.isNull("missing"), is(true));
        assertThat("empty string property should be reported as null", wrapper.isNull("empty"), is(true));
        assertThat("non‑empty property should not be reported as null", wrapper.isNull("present"), is(false));

        // Verify that the underlying container was queried exactly once per key
        verify(mockContainer, times(1)).getProperty("missing");
        verify(mockContainer, times(1)).getProperty("empty");
        verify(mockContainer, times(1)).getProperty("present");
        verifyNoMoreInteractions(mockContainer);
    }
}

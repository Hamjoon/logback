package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 */
public class PropertyWrapperForScripts_isNull_2_STest {

    @Test
    public void testIsNull() {
        // Create a real instance (the constructor accepts a PropertyContainer, we pass null)
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(null);
        // Spy on it so we can stub getProperty without affecting the real isNull logic
        PropertyWrapperForScripts spy = Mockito.spy(wrapper);

        // Stub the underlying property retrieval
        Mockito.doReturn(null).when(spy).getProperty("missingKey");
        Mockito.doReturn("").when(spy).getProperty("emptyKey");
        Mockito.doReturn("someValue").when(spy).getProperty("presentKey");

        // Verify that isNull reports true for null and empty values
        assertTrue("Expected null key to be reported as null", spy.isNull("missingKey"));
        assertTrue("Expected empty string to be reported as null", spy.isNull("emptyKey"));

        // Verify that a non‑empty value is not reported as null
        assertFalse("Expected non‑empty value to be reported as not null", spy.isNull("presentKey"));
    }
}

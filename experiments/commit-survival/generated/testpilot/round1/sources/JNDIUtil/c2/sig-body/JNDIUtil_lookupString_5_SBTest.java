package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Test class for {@link JNDIUtil#lookupString(Context, String)}.
 * This test verifies that a successful JNDI lookup returns the expected String value.
 */
public class JNDIUtil_lookupString_5_SBTest {

    @Test
    public void testLookupString() throws NamingException {
        // Arrange: create a mock Context that returns a known String for a given name
        Context mockContext = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/myProperty";
        String expectedValue = "expectedStringValue";

        Mockito.when(mockContext.lookup(jndiName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        String actualValue = JNDIUtil.lookupString(mockContext, jndiName);

        // Assert: the returned value matches the expected value
        assertEquals("The lookupString method should return the String obtained from JNDI lookup",
                     expectedValue, actualValue);

        // Verify that the Context's lookup method was called exactly once with the correct name
        Mockito.verify(mockContext, Mockito.times(1)).lookup(jndiName);
    }
}

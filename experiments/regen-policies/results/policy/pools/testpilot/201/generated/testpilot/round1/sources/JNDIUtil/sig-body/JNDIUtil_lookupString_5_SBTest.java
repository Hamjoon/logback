package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.naming.Context;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#lookupString(Context, String)}.
 */
public class JNDIUtil_lookupString_5_SBTest {

    @Test
    public void testLookupString() throws NamingException {
        // Arrange: create a mock JNDI Context that returns a known String for a given name
        Context mockContext = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/myString";
        String expectedValue = "expectedValue";

        Mockito.when(mockContext.lookup(jndiName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        String actualValue = JNDIUtil.lookupString(mockContext, jndiName);

        // Assert: the returned value matches the expected String
        assertEquals("The lookupString method should return the String obtained from the Context lookup.",
                     expectedValue, actualValue);
    }
}

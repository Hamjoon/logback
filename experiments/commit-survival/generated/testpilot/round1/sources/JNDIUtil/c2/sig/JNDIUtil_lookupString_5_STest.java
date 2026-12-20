package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;

public class JNDIUtil_lookupString_5_STest {

    @Test
    public void testLookupString() throws NamingException {
        // Arrange: create a mock Context that returns a String for the given name
        Context mockCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/myProperty";
        String expectedValue = "myValue";

        Mockito.when(mockCtx.lookup(jndiName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        String actualValue = JNDIUtil.lookupString(mockCtx, jndiName);

        // Assert: the returned value should be the same string that the mock supplied
        assertEquals(expectedValue, actualValue);
    }
}

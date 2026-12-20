package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.Context;
import javax.naming.NamingException;
import static org.mockito.Mockito.*;

public class JNDIUtil_lookupString_5_SBTest {

    @Test
    public void testLookupString() throws NamingException {
        // Arrange: create a mock Context that returns a known String for a given name
        Context mockCtx = mock(Context.class);
        String jndiName = "java:comp/env/myString";
        String expectedValue = "hello‑world";

        when(mockCtx.lookup(jndiName)).thenReturn(expectedValue);

        // Act: invoke the method under test
        String actualValue = JNDIUtil.lookupString(mockCtx, jndiName);

        // Assert: the returned value matches the expected one and the lookup was performed once
        assertEquals("The value returned by lookupString should be the same as the JNDI lookup result",
                     expectedValue, actualValue);
        verify(mockCtx, times(1)).lookup(jndiName);
    }
}

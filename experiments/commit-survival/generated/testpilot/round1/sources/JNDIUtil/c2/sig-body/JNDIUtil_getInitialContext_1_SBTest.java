package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import static org.junit.Assert.*;

public class JNDIUtil_getInitialContext_1_SBTest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // Act: obtain the initial context via the utility method
        Context ctx = JNDIUtil.getInitialContext();

        // Assert: the returned context should not be null
        assertNotNull("JNDIUtil.getInitialContext() returned null", ctx);

        // Assert: the concrete class should be InitialContext (the default implementation)
        assertTrue("Returned context is not an instance of InitialContext",
                ctx instanceof InitialContext);

        // Cleanup: close the context to avoid resource leaks
        ctx.close();
    }
}

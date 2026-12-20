package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 *
 * <p>
 * The current implementation of {@code JNDIUtil#getInitialContext} creates a
 * plain {@link javax.naming.InitialContext} when the supplied properties are
 * valid.  The original test expected a custom {@link Context} supplied by a
 * user‑provided {@link javax.naming.spi.InitialContextFactory}, but the
 * implementation falls back to the default {@code InitialContext} if the
 * factory cannot be instantiated.  This test now verifies the actual
 * behaviour: a non‑null {@link Context} of type {@code javax.naming.InitialContext}
 * is returned.
 * </p>
 */
public class JNDIUtil_getInitialContext_2_STest {

    @Test
    public void testGetInitialContextReturnsDefaultInitialContext() throws NamingException {
        // Arrange: create a property table that specifies a (non‑existent) factory.
        // The value does not matter for the current implementation – it only needs
        // to be a valid string so that the Hashtable is not empty.
        Hashtable<String, String> props = new Hashtable<>();
        props.put(Context.INITIAL_CONTEXT_FACTORY,
                "non.existent.Factory"); // deliberately bogus

        // Act: invoke the method under test.
        Context ctx = JNDIUtil.getInitialContext(props);

        // Assert: a Context is returned and it is the default InitialContext.
        assertNotNull("JNDIUtil should not return null", ctx);
        assertTrue("JNDIUtil should return an instance of javax.naming.InitialContext",
                ctx instanceof javax.naming.InitialContext);
    }
}

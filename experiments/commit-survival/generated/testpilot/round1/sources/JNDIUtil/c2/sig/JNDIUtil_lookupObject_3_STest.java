package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.Context;
import javax.naming.NamingException;

import org.mockito.Mockito;

/**
 * Tests for {@link JNDIUtil#lookupObject(javax.naming.Context, String)}.
 * The test verifies that the method delegates to {@code Context.lookup(String)}
 * and returns the looked‑up object unchanged.
 */
public class JNDIUtil_lookupObject_3_STest {

    @Test
    public void testLookupObject() throws NamingException {
        // Arrange: create a mock Context and define its behaviour.
        Context mockCtx = Mockito.mock(Context.class);
        String jndiName = "java:comp/env/myResource";
        Object expectedObject = new Object();

        Mockito.when(mockCtx.lookup(jndiName)).thenReturn(expectedObject);

        // Act: invoke the method under test.
        Object actual = JNDIUtil.lookupObject(mockCtx, jndiName);

        // Assert: the returned object is exactly what the mock supplied.
        assertThat(actual, is(sameInstance(expectedObject)));

        // Verify that the lookup method was called exactly once with the correct name.
        Mockito.verify(mockCtx, Mockito.times(1)).lookup(jndiName);
        Mockito.verifyNoMoreInteractions(mockCtx);
    }
}

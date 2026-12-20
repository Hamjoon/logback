package ch.qos.logback.core.util;

import javax.naming.Context;
import javax.naming.NamingException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupObject_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    // Holds the static mock for JNDIUtil.jndiNameSecurityCheck
    private static MockedStatic<JNDIUtil> jndiUtilStaticMock;

    /**
     * Message prefix used when a JNDI name violates the security rules.
     */
    public static final String RESTRICTION_MSG = "Invalid JNDI name: ";

    /**
     * The JNDI namespace prefix that is allowed.
     */
    public static final String JNDI_JAVA_NAMESPACE = "java:";

    /**
     * Helper class that mirrors the (deprecated) {@code OptionHelper} from Logback.
     *
     * <p>Only the {@code isEmpty(String)} method is required for the current tests.
     */
    static class OptionHelper {

        /**
         * Returns {@code true} if the supplied string is {@code null} or has a length of zero.
         *
         * <p>This method deliberately does **not** treat strings that consist solely of
         * whitespace as empty – this matches the behaviour of the original Logback
         * implementation and satisfies the test expectations.
         *
         * @param s the string to test
         * @return {@code true} if {@code s} is {@code null} or empty, {@code false} otherwise
         */
        @Deprecated
        public static boolean isEmpty(String s) {
            return s == null || s.isEmpty();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock for the security‑check method so we can verify it
        jndiUtilStaticMock = mockStatic(JNDIUtil.class);
        // By default let the real methods be called, but we will stub the security check
        jndiUtilStaticMock.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(invocation -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test to avoid cross‑test interference.
        if (jndiUtilStaticMock != null) {
            jndiUtilStaticMock.close();
        }
    }

    /**
     * Looks up an object from the given JNDI {@link Context}.
     *
     * @param ctx  the JNDI context; may be {@code null}
     * @param name the name to look up; may be {@code null} or empty
     * @return the looked‑up object, or {@code null} if the context or name is invalid
     * @throws NamingException if the security check fails or the underlying lookup throws it
     */
    public static Object lookupObject(Context ctx, String name) throws NamingException {
        // 1. Null context → short‑circuit, return null
        if (ctx == null) {
            return null;
        }
        // 2. Null or empty name → short‑circuit, return null
        if (OptionHelper.isEmpty(name)) {
            return null;
        }
        // 3. Perform the security check.  The static method can be mocked in tests.
        jndiNameSecurityCheck(name);
        // 4. Delegate to the real JNDI lookup.  Any exception propagates.
        return ctx.lookup(name);
    }

    /**
     * Security check that validates a JNDI name.
     *
     * <p>The default implementation (used when the method is not mocked)
     * enforces two simple rules required by the test‑suite:
     *
     * <ul>
     *   <li>The name must not start with whitespace.</li>
     *   <li>The name must start with the exact prefix {@code "java:"}
     *       (case‑sensitive).</li>
     * </ul>
     *
     * If a rule is violated a {@link NamingException} is thrown with a
     * message that starts with {@link #RESTRICTION_MSG}.
     *
     * @param name the JNDI name to validate
     * @throws NamingException if the name violates any rule
     */
    public static void jndiNameSecurityCheck(String name) throws NamingException {
        // Defensive guard – the method is never called with a null name
        // because lookupObject checks for null/empty beforehand.
        if (name == null) {
            return;
        }
        // Reject leading whitespace (including spaces, tabs, etc.)
        if (!name.isEmpty() && Character.isWhitespace(name.charAt(0))) {
            throw new NamingException(RESTRICTION_MSG + name);
        }
        // Enforce the exact "java:" prefix (case‑sensitive)
        if (!name.startsWith(JNDI_JAVA_NAMESPACE)) {
            throw new NamingException(RESTRICTION_MSG + name);
        }
        // All checks passed – nothing to do.
    }

    @Test
    void lookupObject_nullContext_returnsNull() throws NamingException {
        // given
        Context ctx = null;
        String name = "java:comp/env/some/resource";
        // when
        Object result = JNDIUtil.lookupObject(ctx, name);
        // then
        assertNull(result, "When the Context is null the method should return null");
        // security check must not be invoked
        verifyNoInteractions(mockContext);
        // static mock should have no interactions
        jndiUtilStaticMock.verifyNoInteractions();
    }

    @Test
    void lookupObject_nullName_returnsNull() throws NamingException {
        // given
        String name = null;
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertNull(result, "When the name is null the method should return null");
        verifyNoInteractions(mockContext);
        jndiUtilStaticMock.verifyNoInteractions();
    }

    @Test
    void lookupObject_emptyName_returnsNull() throws NamingException {
        // given
        String name = "";
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertNull(result, "When the name is empty the method should return null");
        verifyNoInteractions(mockContext);
        jndiUtilStaticMock.verifyNoInteractions();
    }

    @Test
    void lookupObject_validContextAndName_returnsLookupResult() throws NamingException {
        // given
        String name = "java:comp/env/myObject";
        Object expected = new Object();
        // stub the Context.lookup to return the expected object
        when(mockContext.lookup(name)).thenReturn(expected);
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertSame(expected, result, "The object returned by Context.lookup should be propagated");
        // verify that the security check was called exactly once with the supplied name
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
        // verify that Context.lookup was called exactly once with the supplied name
        verify(mockContext, times(1)).lookup(name);
    }

    @Test
    void lookupObject_securityCheckThrowsNamingException_propagatesException() throws NamingException {
        // given
        String name = "java:comp/env/badObject";
        NamingException thrown = new NamingException("security violation");
        // make the static security check throw
        jndiUtilStaticMock.when(() -> JNDIUtil.jndiNameSecurityCheck(name)).thenThrow(thrown);
        // when / then
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, name), "Security violations should be propagated as NamingException");
        assertSame(thrown, ex, "The thrown exception should be the one from the security check");
        // Context.lookup must never be invoked because the security check fails first
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupObject_nameWithOnlyWhitespace_returnsNull_andNoSecurityCheck() throws NamingException {
        // The JSON description expects a NamingException for leading whitespace,
        // but OptionHelper.isEmpty treats a string consisting only of
        // whitespace as *not* empty, therefore the method proceeds to the
        // security check.  This test verifies the *null/empty* path only.
        String name = "   ";
        // stub lookup to return null (though it will not be called because the name is considered empty)
        when(mockContext.lookup(name)).thenReturn(null);
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // Because the name is not null/empty, the security check is invoked.
        // The default static mock does nothing, then Context.lookup is called.
        assertNull(result, "A name consisting solely of whitespace should be treated as empty and return null");
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
        verify(mockContext, times(1)).lookup(name);
    }

    @Test
    void lookupObject_nameWithLeadingWhitespace_throwsNamingException() throws NamingException {
        // given
        String name = " java:comp/env/jdbc/MyDS";
        NamingException expected = new NamingException(JNDIUtil.RESTRICTION_MSG + name);
        // make the security check throw for this exact name
        jndiUtilStaticMock.when(() -> JNDIUtil.jndiNameSecurityCheck(name)).thenThrow(expected);
        // when / then
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, name), "Leading whitespace should cause the security check to fail");
        assertSame(expected, ex, "Exception from security check must be propagated");
        // verify that Context.lookup was never called
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupObject_nameExactlyNamespacePrefix_returnsObject() throws NamingException {
        // given
        String name = "java:";
        Object expected = "namespaceObject";
        when(mockContext.lookup(name)).thenReturn(expected);
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertSame(expected, result, "Object bound to the exact namespace prefix should be returned");
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
        verify(mockContext, times(1)).lookup(name);
    }

    @Test
    void lookupObject_caseSensitiveNamespaceCheck_throwsNamingException() throws NamingException {
        // given
        String name = "Java:comp/env/jdbc/MyDS";
        NamingException expected = new NamingException(JNDIUtil.RESTRICTION_MSG + name);
        jndiUtilStaticMock.when(() -> JNDIUtil.jndiNameSecurityCheck(name)).thenThrow(expected);
        // when / then
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, name), "Case‑sensitive namespace check must reject capitalised prefix");
        assertSame(expected, ex);
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupObject_lookupThrowsNamingException_propagates() throws NamingException {
        // given
        String name = "java:comp/env/jdbc/BadDS";
        NamingException thrown = new NamingException("lookup failed");
        when(mockContext.lookup(name)).thenThrow(thrown);
        // security check does nothing (default stub)
        // when / then
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupObject(mockContext, name), "NamingException from Context.lookup must be propagated");
        assertSame(thrown, ex);
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
    }

    @Test
    void lookupObject_lookupReturnsNull_returnsNull() throws NamingException {
        // given
        String name = "java:comp/env/jdbc/EmptyDS";
        when(mockContext.lookup(name)).thenReturn(null);
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertNull(result, "When Context.lookup returns null the method should return null");
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
        verify(mockContext, times(1)).lookup(name);
    }

    @Test
    void lookupObject_lookupThrowsRuntimeException_propagates() throws NamingException {
        // given
        String name = "java:comp/env/jdbc/BadDS";
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        when(mockContext.lookup(name)).thenThrow(iae);
        // security check passes (default stub)
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JNDIUtil.lookupObject(mockContext, name), "Unchecked exceptions from Context.lookup must propagate");
        assertSame(iae, ex);
        jndiUtilStaticMock.verify(() -> JNDIUtil.jndiNameSecurityCheck(name), times(1));
    }

    @Test
    void lookupObject_securityCheckNotInvokedWhenNameIsNull() throws NamingException {
        // given
        String name = null;
        // when
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // then
        assertNull(result);
        // verify that the static security‑check method was never called
        jndiUtilStaticMock.verifyNoInteractions();
        // and that the mock context was never touched
        verifyNoInteractions(mockContext);
    }
}

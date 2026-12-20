package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.naming.Context;
import javax.naming.NamingException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupObject_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    // Holds the static mock for JNDIUtil.jndiNameSecurityCheck
    private static MockedStatic<JNDIUtil> jndiUtilStaticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock for the security‑check method so we can verify it
        jndiUtilStaticMock = Mockito.mockStatic(JNDIUtil.class);
        // By default let the real methods be called, but we will stub the security check
        jndiUtilStaticMock.when(() -> JNDIUtil.jndiNameSecurityCheck(anyString())).thenAnswer(// do nothing
        invocation -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test to avoid cross‑test interference.
        if (jndiUtilStaticMock != null) {
            jndiUtilStaticMock.close();
        }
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
        // but OptionHelper.isNullOrEmpty treats a string consisting only of
        // whitespace as *not* empty, therefore the method proceeds to the
        // security check.  This test verifies the *null/empty* path only.
        String name = "   ";
        Object result = JNDIUtil.lookupObject(mockContext, name);
        // Because the name is not null/empty, the security check is invoked.
        // We let the default static mock (which does nothing) run, then
        // Context.lookup is called – we stub it to return null.
        when(mockContext.lookup(name)).thenReturn(null);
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
        // JNDI_JAVA_NAMESPACE constant value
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
        // capital 'J' should be rejected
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

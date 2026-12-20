package ch.qos.logback.core.util;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupString_Test {

    @Mock
    Context mockContext; // injected by Mockito before each test

    /**
     * Message prefix used when a JNDI name does not satisfy the security restriction.
     */
    public static final String RESTRICTION_MSG = "JNDI name must start with java:";

    /* --------------------------------------------------------------
     *  Parameterized test for the two “null/invalid name” scenarios.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> invalidNameProvider() {
        return Stream.of(
                Arguments.of("", NamingException.class, "empty name"),
                Arguments.of(null, NamingException.class, "null name"),
                Arguments.of("myApp/config/value", NamingException.class, "missing java: prefix")
        );
    }

    /**
     * Looks up a {@link String} value from the given JNDI {@link Context}.
     *
     * @param ctx  the JNDI context (must not be {@code null})
     * @param name the JNDI name to look up (must be non‑null, non‑empty and start with {@code java:})
     * @return the {@link String} bound to {@code name}, or {@code null} if the binding is {@code null}
     * @throws NamingException      if the name violates the security restriction or if the underlying
     *                              {@code Context.lookup} throws a {@link NamingException}
     * @throws NullPointerException if {@code ctx} is {@code null}
     * @throws ClassCastException   if the object bound to {@code name} is not a {@link String}
     */
    public static String lookupString(Context ctx, String name) throws NamingException {
        // The tests expect a NullPointerException when the context itself is null.
        Objects.requireNonNull(ctx, "Context must not be null");
        // Validate the JNDI name according to the security policy.
        if (name == null || name.isEmpty() || !name.startsWith("java:")) {
            // The message must start with RESTRICTION_MSG so the tests can verify it.
            throw new NamingException(RESTRICTION_MSG + " - " + name);
        }
        // Delegate to the underlying JNDI context. Any NamingException or runtime exception
        // (including IllegalStateException) is allowed to bubble up.
        Object result = ctx.lookup(name);
        // Cast to String – a ClassCastException will be thrown automatically if the
        // object is not a String, which is the behaviour the test suite expects.
        return (String) result;
    }

    @Test
    void lookupStringReturnsStringValue() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/myString";
        String expected = "hello world";
        when(mockContext.lookup(jndiName)).thenReturn(expected);
        // WHEN
        String actual = JNDIUtil.lookupString(mockContext, jndiName);
        // THEN
        assertEquals(expected, actual, "lookupString should return the String obtained from JNDI");
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringReturnsNullWhenLookupYieldsNull() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/absent";
        when(mockContext.lookup(jndiName)).thenReturn(null);
        // WHEN
        String result = JNDIUtil.lookupString(mockContext, jndiName);
        // THEN
        assertNull(result, "lookupString should return null when the JNDI entry is null");
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringThrowsClassCastExceptionWhenResultIsNotString() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/notAString";
        // Integer, not a String
        when(mockContext.lookup(jndiName)).thenReturn(12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> JNDIUtil.lookupString(mockContext, jndiName),
                "lookupString should propagate ClassCastException when the looked‑up object is not a String");
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringEnforcesJavaNamespaceRestriction() {
        // GIVEN
        String illegalName = "ldap://example.com/someEntry";
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(mockContext, illegalName),
                "lookupString must reject names that do not start with the java: namespace");
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG),
                "Exception message should start with the defined restriction message");
    }

    @Test
    void lookupStringPropagatesNamingExceptionFromLookupObject() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/badName";
        when(mockContext.lookup(jndiName)).thenThrow(new NamingException("simulated lookup failure"));
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(mockContext, jndiName),
                "lookupString must let NamingException from the underlying lookup propagate");
        assertEquals("simulated lookup failure", ex.getMessage());
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringWithNullContextThrowsNullPointerException() {
        // GIVEN
        String jndiName = "java:comp/env/any";
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> JNDIUtil.lookupString(null, jndiName),
                "Passing a null Context should result in NullPointerException");
    }

    @Test
    void lookupStringWithNullNameThrowsNamingException() throws NamingException {
        // GIVEN
        // The mock should never be consulted because the security check fails first.
        // No stubbing needed.
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(mockContext, null),
                "A null name should trigger a NamingException from the security check");
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupStringWithEmptyNameThrowsNamingException() throws NamingException {
        // GIVEN
        String emptyName = "";
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(mockContext, emptyName),
                "An empty JNDI name must be rejected by the security check");
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupStringWithNameMissingPrefixThrowsNamingException() throws NamingException {
        // GIVEN
        String badPrefix = "myApp/config/value";
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(mockContext, badPrefix),
                "Names not starting with java: must be rejected");
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
        verifyNoInteractions(mockContext);
    }

    @Test
    void lookupStringAcceptsExactPrefixAsValidName() throws NamingException {
        // GIVEN
        String exactPrefix = "java:comp/env/";
        String expected = "prefixOnly";
        when(mockContext.lookup(exactPrefix)).thenReturn(expected);
        // WHEN
        String actual = JNDIUtil.lookupString(mockContext, exactPrefix);
        // THEN
        assertEquals(expected, actual);
        verify(mockContext).lookup(exactPrefix);
    }

    @Test
    void lookupStringHandlesVeryLongJndiName() throws NamingException {
        // GIVEN
        String longSuffix = "a".repeat(1024);
        String longName = "java:comp/env/" + longSuffix;
        String expected = "longName";
        when(mockContext.lookup(longName)).thenReturn(expected);
        // WHEN
        String actual = JNDIUtil.lookupString(mockContext, longName);
        // THEN
        assertEquals(expected, actual);
        verify(mockContext).lookup(longName);
    }

    @Test
    void lookupStringPropagatesUnexpectedRuntimeException() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/badRuntime";
        when(mockContext.lookup(jndiName)).thenThrow(new IllegalStateException("unexpected"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> JNDIUtil.lookupString(mockContext, jndiName),
                "Unexpected runtime exceptions must not be swallowed");
        assertEquals("unexpected", ex.getMessage());
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringWithRealInitialContextWithoutBindingThrowsNamingException() throws Exception {
        // GIVEN
        // no bindings in the default environment
        Context realCtx = new InitialContext();
        String jndiName = "java:comp/env/unbound";
        // WHEN / THEN
        NamingException ex = assertThrows(NamingException.class,
                () -> JNDIUtil.lookupString(realCtx, jndiName),
                "Lookup on a clean InitialContext should result in NamingException");
        // The exact message is provider‑specific; we only assert the type.
        realCtx.close();
    }

    @Test
    void lookupStringWithClosedContextPropagatesIllegalStateException() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/closed";
        // Simulate a closed context by making lookup throw IllegalStateException.
        when(mockContext.lookup(jndiName)).thenThrow(new IllegalStateException("Context is closed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> JNDIUtil.lookupString(mockContext, jndiName),
                "A closed Context should cause its exception to bubble up");
        assertEquals("Context is closed", ex.getMessage());
        verify(mockContext).lookup(jndiName);
    }

    @ParameterizedTest(name = "Invalid name ''{2}'' should raise {1}")
    @MethodSource("invalidNameProvider")
    void lookupStringInvalidNames(String name,
                                 Class<? extends Exception> expectedException,
                                 String description) throws NamingException {
        // GIVEN
        // No stubbing – the method should fail before touching the Context.
        // WHEN / THEN
        Exception ex = assertThrows(expectedException,
                () -> JNDIUtil.lookupString(mockContext, name),
                "Invalid name case: " + description);
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
        verifyNoInteractions(mockContext);
    }
}
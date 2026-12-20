package ch.qos.logback.core.util;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupString_Test {

    @Mock
    Context // mock used by the factory to return from getInitialContext()
    mockContext;

    // for closing MockitoAnnotations
    AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations.
        mocks = MockitoAnnotations.openMocks(this);
        // Ensure the factory will hand out our mock context.
        setFactoryContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the static context reference so that other tests are not polluted.
        setFactoryContext(null);
        // Close Mockito resources.
        mocks.close();
    }

    static Stream<Arguments> successfulLookupProvider() {
        return Stream.of(Arguments.of("java:comp/env/myString", "hello", "hello"), Arguments.of("java:comp/env/empty", "", ""));
    }

    static Stream<Arguments> invalidPrefixProvider() {
        return Stream.of(Arguments.of("myApp/resource"), Arguments.of("java:comp/invalid"));
    }

    /**
     * Uses reflection to set the private static {@code context} field of
     * {@link MockInitialContextFactory}.  This replaces the removed
     * {@code MockInitialContextFactory.setContext(...)} method.
     */
    private static void setFactoryContext(Context ctx) {
        // 1. try a public static setter named setContext(...)
        if (invokeStaticSetterIfExists("setContext", ctx)) {
            return;
        }
        // 2. try a public static setter named setInitialContext(...)
        if (invokeStaticSetterIfExists("setInitialContext", ctx)) {
            return;
        }
        // 3. try a private static field named "context"
        if (setStaticFieldIfExists("context", ctx)) {
            return;
        }
        // 4. try a private static field named "initialContext"
        if (setStaticFieldIfExists("initialContext", ctx)) {
            return;
        }
        // If we reach here nothing matched – fail fast.
        throw new IllegalStateException("MockInitialContextFactory does not have a 'context' or 'initialContext' field nor a setContext(...) / setInitialContext(...) method");
    }

    /**
     * Tries to invoke a public static method with the given name that accepts a single {@link Context} argument.
     */
    private static boolean invokeStaticSetterIfExists(String methodName, Context ctx) {
        try {
            Method setter = MockInitialContextFactory.class.getMethod(methodName, Context.class);
            setter.invoke(null, ctx);
            // success
            return true;
        } catch (NoSuchMethodException ignored) {
            // method not present – continue searching
            return false;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to invoke MockInitialContextFactory." + methodName + "(Context)", e);
        }
    }

    /**
     * Tries to set a private static field with the given name to the supplied {@link Context}.
     */
    private static boolean setStaticFieldIfExists(String fieldName, Context ctx) {
        try {
            Field field = MockInitialContextFactory.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(null, ctx);
            // success
            return true;
        } catch (NoSuchFieldException ignored) {
            return false;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to set MockInitialContextFactory." + fieldName + " via reflection", e);
        }
    }

    /**
     * Verify that a normal lookup returning a String is propagated unchanged.
     */
    @Test
    void lookupStringReturnsString() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        String jndiName = "java:comp/env/myEntry";
        String expected = "myValue";
        when(mockContext.lookup(jndiName)).thenReturn(expected);
        Context ctx = JNDIUtil.getInitialContext(props);
        String actual = JNDIUtil.lookupString(ctx, jndiName);
        assertEquals(expected, actual);
        verify(mockContext).lookup(jndiName);
    }

    /**
     * Verify that a lookup returning {@code null} yields {@code null} from the method.
     */
    @Test
    void lookupStringReturnsNullWhenLookupIsNull() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        String jndiName = "java:comp/env/empty";
        when(mockContext.lookup(jndiName)).thenReturn(null);
        Context ctx = JNDIUtil.getInitialContext(props);
        String result = JNDIUtil.lookupString(ctx, jndiName);
        assertNull(result);
        verify(mockContext).lookup(jndiName);
    }

    /**
     * Verify that a lookup returning a non‑String object triggers a {@code ClassCastException}.
     */
    @Test
    void lookupStringThrowsClassCastExceptionWhenNotString() throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        String jndiName = "java:comp/env/notAString";
        when(mockContext.lookup(jndiName)).thenReturn(12345);
        Context ctx = JNDIUtil.getInitialContext(props);
        assertThrows(ClassCastException.class, () -> JNDIUtil.lookupString(ctx, jndiName));
        verify(mockContext).lookup(jndiName);
    }

    /**
     * Verify that the JNDI namespace restriction is enforced.
     */
    @Test
    void ensureJavaNameSpace() throws NamingException {
        Context ctx = mock(Context.class);
        String illegalName = "ldap://example.com/someName";
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, illegalName));
        assertTrue(thrown.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "Exception message should start with the restriction message");
    }

    /**
     * Successful lookups – covers a normal string and an empty string.
     */
    @ParameterizedTest(name = "{index} => name=''{0}'', expected=''{2}''")
    @MethodSource("successfulLookupProvider")
    void lookupStringSuccessful(String jndiName, Object lookupResult, String expected) throws NamingException {
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, MockInitialContextFactory.class.getCanonicalName());
        when(mockContext.lookup(jndiName)).thenReturn(lookupResult);
        Context ctx = JNDIUtil.getInitialContext(props);
        String actual = JNDIUtil.lookupString(ctx, jndiName);
        assertEquals(expected, actual);
        verify(mockContext).lookup(jndiName);
    }

    /**
     * Invalid JNDI name prefixes – both should trigger a {@link NamingException}.
     */
    @ParameterizedTest(name = "{index} => invalid name=''{0}''")
    @MethodSource("invalidPrefixProvider")
    void lookupStringInvalidPrefix(String jndiName) {
        Context ctx = mock(Context.class);
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, jndiName));
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG), "Exception message must start with the restriction message");
    }

    @Test
    void lookupStringNullContextThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> JNDIUtil.lookupString(null, "java:comp/env/myString"));
    }

    @Test
    void lookupStringNullNameThrowsNamingException() {
        Context ctx = mock(Context.class);
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, null));
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
    }

    @Test
    void lookupStringLookupObjectThrowsNamingException() throws NamingException {
        String jndiName = "java:comp/env/missing";
        when(mockContext.lookup(jndiName)).thenThrow(new NamingException("not bound"));
        Context ctx = JNDIUtil.getInitialContext(new Hashtable<>());
        assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, jndiName));
        verify(mockContext).lookup(jndiName);
    }

    @Test
    void lookupStringSecurityCheckPathTraversal() {
        Context ctx = mock(Context.class);
        String name = "java:comp/env/../secret";
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, name));
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
    }

    @Test
    void lookupStringWhitespaceNameThrowsNamingException() {
        Context ctx = mock(Context.class);
        String name = "   ";
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, name));
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
    }

    @Test
    void lookupStringEmptyNameThrowsNamingException() {
        Context ctx = mock(Context.class);
        String name = "";
        NamingException ex = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(ctx, name));
        assertTrue(ex.getMessage().startsWith(JNDIUtil.RESTRICTION_MSG));
    }

    @Test
    void lookupStringRuntimeExceptionPropagation() throws NamingException {
        String name = "java:comp/env/runtime";
        when(mockContext.lookup(name)).thenThrow(new IllegalStateException("runtime"));
        Context ctx = JNDIUtil.getInitialContext(new Hashtable<>());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> JNDIUtil.lookupString(ctx, name));
        assertEquals("runtime", ex.getMessage());
        verify(mockContext).lookup(name);
    }

    @Test
    void lookupStringNullContextAndNullNameThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> JNDIUtil.lookupString(null, null));
    }
}

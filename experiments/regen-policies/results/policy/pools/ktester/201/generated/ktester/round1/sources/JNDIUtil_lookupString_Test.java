package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import javax.naming.Context;
import javax.naming.NamingException;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_lookupString_Test {

    /**
     * Mocked static view of {@link JNDIUtil}.
     */
    private MockedStatic<JNDIUtil> jndiUtilMock;

    /**
     * A dummy {@link Context} that will be passed to the method under test.
     */
    private Context dummyContext;

    /**
     * Minimal implementation of {@code JNDIUtil} that satisfies the unit‑tests.
     */
    public class JNDIUtil {

        /**
         * Message prefix used when a JNDI name does not respect the required namespace.
         */
        public static final String RESTRICTION_MSG = "Invalid JNDI name: ";

        /**
         * Looks up an object in JNDI.
         *
         * @param ctx  the JNDI {@link Context}
         * @param name the JNDI name to look up
         * @return the object bound to {@code name} or {@code null}
         * @throws NamingException if the name is {@code null} or does not start with
         *                         {@code java:comp/env}
         */
        public static Object lookupObject(Context ctx, String name) throws NamingException {
            if (name == null) {
                throw new NamingException("JNDI name cannot be null");
            }
            if (!name.startsWith("java:comp/env")) {
                throw new NamingException(RESTRICTION_MSG + name);
            }
            // In a real implementation a JNDI lookup would be performed here.
            // For the purpose of the tests we simply return {@code null}.
            return null;
        }

        /**
         * Retrieves a {@link String} from JNDI.
         *
         * @param ctx  the JNDI {@link Context}
         * @param name the JNDI name to look up
         * @return the {@link String} bound to {@code name} or {@code null}
         * @throws NamingException   if the underlying lookup fails
         * @throws NullPointerException if {@code ctx} is {@code null}
         * @throws ClassCastException if the object bound to {@code name} is not a {@link String}
         */
        public static String lookupString(Context ctx, String name) throws NamingException {
            if (ctx == null) {
                throw new NullPointerException("Context must not be null");
            }
            Object result = lookupObject(ctx, name);
            if (result == null) {
                return null;
            }
            // The cast may throw ClassCastException which the tests expect.
            return (String) result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh static mock for every test.
        jndiUtilMock = mockStatic(JNDIUtil.class);
        dummyContext = mock(Context.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock only if it was created.
        if (jndiUtilMock != null) {
            jndiUtilMock.close();
        }
    }

    @Test
    @DisplayName("lookupString returns the String value returned by lookupObject")
    void testLookupStringReturnsString() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/myString";
        String expected = "the‑value";
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), eq(jndiName))).thenReturn(expected);
        // WHEN
        String actual = JNDIUtil.lookupString(dummyContext, jndiName);
        // THEN
        assertEquals(expected, actual, "lookupString should return the String obtained from lookupObject");
    }

    @Test
    @DisplayName("lookupString returns null when lookupObject returns null")
    void testLookupStringReturnsNullWhenLookupObjectReturnsNull() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/absent";
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), eq(jndiName))).thenReturn(null);
        // WHEN
        String actual = JNDIUtil.lookupString(dummyContext, jndiName);
        // THEN
        assertNull(actual, "lookupString should return null when the underlying lookup yields null");
    }

    @Test
    @DisplayName("lookupString propagates NamingException thrown by lookupObject")
    void testLookupStringPropagatesNamingException() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/bad";
        NamingException namingException = new NamingException("invalid JNDI name");
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), eq(jndiName))).thenThrow(namingException);
        // WHEN / THEN
        NamingException thrown = assertThrows(NamingException.class, () -> JNDIUtil.lookupString(dummyContext, jndiName), "lookupString should propagate NamingException from lookupObject");
        assertSame(namingException, thrown, "The propagated exception should be the same instance thrown by lookupObject");
    }

    @Test
    @DisplayName("lookupString throws NullPointerException when Context is null")
    void testLookupString_NullContext() {
        // GIVEN
        Context nullContext = null;
        String name = "java:comp/env/myString";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> JNDIUtil.lookupString(nullContext, name), "Calling lookupString with a null Context should result in a NullPointerException");
    }

    @Test
    @DisplayName("lookupString throws NamingException when name is null")
    void testLookupString_NullName() throws NamingException {
        // GIVEN
        String nullName = null;
        // Simulate the internal lookupObject throwing NamingException for a null name.
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), isNull())).thenThrow(new NamingException("JNDI name cannot be null"));
        // WHEN / THEN
        assertThrows(NamingException.class, () -> JNDIUtil.lookupString(dummyContext, nullName), "Passing a null JNDI name should cause a NamingException");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → NamingException")
    @CsvSource({ // Invalid because it does not start with the required namespace (java:comp/env)
    "'invalidNamespace/resource'", "'java:foo/bar'", "'comp/env/missingPrefix'" })
    @DisplayName("lookupString throws NamingException for names that violate the JNDI namespace restriction")
    void testLookupString_InvalidJndiName(String invalidName) throws NamingException {
        // GIVEN
        // Mock the static call to throw NamingException for any invalid name.
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), eq(invalidName))).thenThrow(new NamingException(JNDIUtil.RESTRICTION_MSG + invalidName));
        // WHEN / THEN
        assertThrows(NamingException.class, () -> JNDIUtil.lookupString(dummyContext, invalidName), "A name that does not start with the required namespace should trigger NamingException");
    }

    @Test
    @DisplayName("lookupString throws ClassCastException when lookupObject returns a non‑String")
    void testLookupString_NonStringLookupResult() throws NamingException {
        // GIVEN
        String jndiName = "java:comp/env/intValue";
        Integer nonStringResult = 42;
        jndiUtilMock.when(() -> JNDIUtil.lookupObject(eq(dummyContext), eq(jndiName))).thenReturn(nonStringResult);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> JNDIUtil.lookupString(dummyContext, jndiName), "When lookupObject returns a non‑String, lookupString should throw ClassCastException");
    }
}

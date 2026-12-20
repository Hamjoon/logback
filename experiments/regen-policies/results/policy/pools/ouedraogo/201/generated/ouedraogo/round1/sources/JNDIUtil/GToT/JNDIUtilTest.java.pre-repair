package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link JNDIUtil}.
 *
 * The test cases cover:
 * <ul>
 *   <li>normal usage of each public method</li>
 *   <li>edge‑case inputs (null, empty, whitespace, wrong namespace)</li>
 *   <li>exception propagation and security checks</li>
 *   <li>type‑casting behaviour of {@code lookupString}</li>
 * </ul>
 *
 * No external JNDI provider is required – {@link Context} instances are
 * mocked with Mockito where a real JNDI lookup would otherwise be needed.
 */
public class JNDIUtilTest {

    // -----------------------------------------------------------------------
    //  Helper / shared fixtures
    // -----------------------------------------------------------------------
    private static final String JAVA_NAMESPACE = CoreConstants.JNDI_JAVA_NAMESPACE; // usually "java:"

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // -----------------------------------------------------------------------
    //  1. getInitialContext() – no‑arg version
    // -----------------------------------------------------------------------
    @Test
    public void getInitialContext_ShouldReturnNonNullContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext();
        assertNotNull("InitialContext must not be null", ctx);
        // The returned object should be an instance of InitialContext (implementation detail)
        assertTrue(ctx instanceof InitialContext);
    }

    // -----------------------------------------------------------------------
    //  2. getInitialContext(Hashtable) – with empty properties
    // -----------------------------------------------------------------------
    @Test
    public void getInitialContext_WithEmptyHashtable_ShouldReturnNonNullContext() throws NamingException {
        Hashtable<Object, Object> emptyProps = new Hashtable<>();
        Context ctx = JNDIUtil.getInitialContext(emptyProps);
        assertNotNull("InitialContext with empty Hashtable must not be null", ctx);
        assertTrue(ctx instanceof InitialContext);
    }

    // -----------------------------------------------------------------------
    //  3. getInitialContext(Hashtable) – with null Hashtable (allowed by JNDI)
    // -----------------------------------------------------------------------
    @Test
    public void getInitialContext_WithNullHashtable_ShouldReturnNonNullContext() throws NamingException {
        Context ctx = JNDIUtil.getInitialContext(null);
        assertNotNull("InitialContext with null Hashtable must not be null", ctx);
        assertTrue(ctx instanceof InitialContext);
    }

    // -----------------------------------------------------------------------
    //  4. lookupObject – null Context returns null
    // -----------------------------------------------------------------------
    @Test
    public void lookupObject_NullContext_ShouldReturnNull() throws NamingException {
        Object result = JNDIUtil.lookupObject(null, JAVA_NAMESPACE + "foo");
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    //  5. lookupObject – null / empty / blank name returns null
    // -----------------------------------------------------------------------
    @Test
    public void lookupObject_NullName_ShouldReturnNull() throws NamingException {
        Context mockCtx = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx, null));
    }

    @Test
    public void lookupObject_EmptyName_ShouldReturnNull() throws NamingException {
        Context mockCtx = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx, ""));
    }

    @Test
    public void lookupObject_BlankName_ShouldReturnNull() throws NamingException {
        Context mockCtx = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupObject(mockCtx, "   "));
    }

    // -----------------------------------------------------------------------
    //  6. lookupObject – security check failure (wrong namespace)
    // -----------------------------------------------------------------------
    @Test
    public void lookupObject_NameWithoutJavaNamespace_ShouldReturnNullDueToSecurityCheck() throws NamingException {
        Context mockCtx = Mockito.mock(Context.class);
        // name does NOT start with "java:" → security check throws NamingException
        String badName = "bad:name";
        thrown.expect(NamingException.class);
        thrown.expectMessage(JNDIUtil.RESTRICTION_MSG + badName);
        JNDIUtil.lookupObject(mockCtx, badName);
    }

    // -----------------------------------------------------------------------
    //  7. lookupObject – successful lookup
    // -----------------------------------------------------------------------
    @Test
    public void lookupObject_ValidName_ShouldReturnLookedUpObject() throws Exception {
        Context mockCtx = Mockito.mock(Context.class);
        String goodName = JAVA_NAMESPACE + "myObject";
        String expected = "foundValue";

        Mockito.when(mockCtx.lookup(goodName)).thenReturn(expected);

        Object result = JNDIUtil.lookupObject(mockCtx, goodName);
        assertEquals("lookupObject should return the value provided by Context.lookup()", expected, result);
        // verify that the underlying Context.lookup was indeed called
        Mockito.verify(mockCtx).lookup(goodName);
    }

    // -----------------------------------------------------------------------
    //  8. lookupObject – Context.lookup throws NamingException (propagation)
    // -----------------------------------------------------------------------
    @Test
    public void lookupObject_ContextThrowsNamingException_ShouldPropagate() throws Exception {
        Context mockCtx = Mockito.mock(Context.class);
        String goodName = JAVA_NAMESPACE + "boom";

        Mockito.when(mockCtx.lookup(goodName)).thenThrow(new NamingException("boom!"));

        thrown.expect(NamingException.class);
        thrown.expectMessage("boom!");
        JNDIUtil.lookupObject(mockCtx, goodName);
    }

    // -----------------------------------------------------------------------
    //  9. jndiNameSecurityCheck – valid name passes silently
    // -----------------------------------------------------------------------
    @Test
    public void jndiNameSecurityCheck_ValidName_ShouldNotThrow() throws NamingException {
        // any name that starts with "java:" is accepted
        JNDIUtil.jndiNameSecurityCheck(JAVA_NAMESPACE + "something");
        // no exception → test passes
    }

    // -----------------------------------------------------------------------
    // 10. jndiNameSecurityCheck – invalid name throws NamingException
    // -----------------------------------------------------------------------
    @Test
    public void jndiNameSecurityCheck_InvalidName_ShouldThrowNamingException() throws NamingException {
        String invalid = "invalid:name";
        thrown.expect(NamingException.class);
        thrown.expectMessage(JNDIUtil.RESTRICTION_MSG + invalid);
        JNDIUtil.jndiNameSecurityCheck(invalid);
    }

    // -----------------------------------------------------------------------
    // 11. jndiNameSecurityCheck – name with leading spaces fails (does not startWith)
    // -----------------------------------------------------------------------
    @Test
    public void jndiNameSecurityCheck_NameWithLeadingSpaces_ShouldThrow() throws NamingException {
        String name = "   " + JAVA_NAMESPACE + "foo";
        thrown.expect(NamingException.class);
        thrown.expectMessage(JNDIUtil.RESTRICTION_MSG + name);
        JNDIUtil.jndiNameSecurityCheck(name);
    }

    // -----------------------------------------------------------------------
    // 12. lookupString – happy path (returns String)
    // -----------------------------------------------------------------------
    @Test
    public void lookupString_ValidStringObject_ShouldReturnString() throws Exception {
        Context mockCtx = Mockito.mock(Context.class);
        String name = JAVA_NAMESPACE + "stringValue";
        String expected = "myString";

        Mockito.when(mockCtx.lookup(name)).thenReturn(expected);

        String result = JNDIUtil.lookupString(mockCtx, name);
        assertEquals("lookupString should cast and return the String value", expected, result);
    }

    // -----------------------------------------------------------------------
    // 13. lookupString – underlying object is not a String → ClassCastException
    // -----------------------------------------------------------------------
    @Test
    public void lookupString_NonStringObject_ShouldThrowClassCastException() throws Exception {
        Context mockCtx = Mockito.mock(Context.class);
        String name = JAVA_NAMESPACE + "nonString";
        Integer notAString = 42;

        Mockito.when(mockCtx.lookup(name)).thenReturn(notAString);

        thrown.expect(ClassCastException.class);
        JNDIUtil.lookupString(mockCtx, name);
    }

    // -----------------------------------------------------------------------
    // 14. lookupString – null Context → returns null (delegates to lookupObject)
    // -----------------------------------------------------------------------
    @Test
    public void lookupString_NullContext_ShouldReturnNull() throws NamingException {
        String result = JNDIUtil.lookupString(null, JAVA_NAMESPACE + "anything");
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // 15. lookupString – null name → returns null (delegates to lookupObject)
    // -----------------------------------------------------------------------
    @Test
    public void lookupString_NullName_ShouldReturnNull() throws NamingException {
        Context mockCtx = Mockito.mock(Context.class);
        assertNull(JNDIUtil.lookupString(mockCtx, null));
    }
}

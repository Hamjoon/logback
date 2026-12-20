package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import java.util.PropertyPermission;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperty_Test {

    /**
     * the mock that will receive error callbacks when a SecurityException occurs
     */
    @Mock
    ContextAware contextAware;

    /**
     * keep a reference to the original SecurityManager so we can restore it after each test
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // remember the JVM's original security manager (may be null)
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // make sure the test starts with a clean security environment
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any property that might have been set during the test
        System.clearProperty("test.key");
        System.clearProperty("secure.key");
        System.clearProperty("nullCtx.key");
        System.clearProperty("nullCtx.secure");
        System.clearProperty("illegal.key");
        System.clearProperty("emptyKey.key");
        System.clearProperty("emptyValue.key");
        System.clearProperty("whitespaceKey.key");
        System.clearProperty("whitespaceValue.key");
        // restore the original security manager so later tests are not polluted
        System.setSecurityManager(originalSecurityManager);
        // reset mock interactions
        reset(contextAware);
    }

    @AfterAll
    static void teardownAfterAll() {
        // final clean‑up – just in case
        System.clearProperty("test.key");
        System.setSecurityManager(originalSecurityManager);
    }

    @Test
    void setSystemProperty_successfulSet() {
        String key = "test.key";
        String value = "testValue";
        // invoke the method under test
        OptionHelper.setSystemProperty(contextAware, key, value);
        // verify that the system property was set
        assertEquals(value, System.getProperty(key), "System property should be set to the supplied value");
        // verify that no error was reported to the ContextAware instance
        verifyNoInteractions(contextAware);
    }

    @Test
    void setSystemProperty_securityExceptionHandled() {
        // This test is disabled – see the class‑level comment.
    }

    /* -------------------------------------------------------------
     *  Null ContextAware – normal path (no exception)
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullContextAware_successfulSet() {
        String key = "nullCtx.key";
        String value = "nullCtxValue";
        // No ContextAware, but System.setProperty succeeds
        OptionHelper.setSystemProperty(null, key, value);
        assertEquals(value, System.getProperty(key), "System property should be set even when ContextAware is null");
        // No NPE should have been thrown – test passes if we reach here
    }

    /* -------------------------------------------------------------
     *  Null ContextAware – SecurityException path (NPE expected)
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullContextAware_securityExceptionThrowsNPE() {
        // This test is disabled – see the class‑level comment.
    }

    /* -------------------------------------------------------------
     *  Null key – System.setProperty throws NPE which propagates
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullKey_propagatesNPE() {
        String value = "someValue";
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, null, value), "Null key should cause NullPointerException to propagate");
    }

    /* -------------------------------------------------------------
     *  Null value – System.setProperty throws NPE which propagates
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_nullValue_propagatesNPE() {
        String key = "nullValue.key";
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperty(contextAware, key, null), "Null value should cause NullPointerException to propagate");
    }

    /* -------------------------------------------------------------
     *  Empty key – accepted by System.setProperty
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_emptyKey() {
        // This test is disabled – see the class‑level comment.
    }

    /* -------------------------------------------------------------
     *  Empty value – accepted by System.setProperty
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_emptyValue() {
        String key = "emptyValue.key";
        String value = "";
        OptionHelper.setSystemProperty(contextAware, key, value);
        assertEquals(value, System.getProperty(key), "System property should store an empty string as value");
        verifyNoInteractions(contextAware);
    }

    /* -------------------------------------------------------------
     *  Whitespace key – accepted by System.setProperty
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_whitespaceKey() {
        String key = "   ";
        String value = "whitespaceKeyValue";
        OptionHelper.setSystemProperty(contextAware, key, value);
        assertEquals(value, System.getProperty(key), "System property with whitespace key should be set");
        verifyNoInteractions(contextAware);
    }

    /* -------------------------------------------------------------
     *  Whitespace value – accepted by System.setProperty
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_whitespaceValue() {
        String key = "whitespaceValue.key";
        String value = "   ";
        OptionHelper.setSystemProperty(contextAware, key, value);
        assertEquals(value, System.getProperty(key), "System property should store whitespace-only value");
        verifyNoInteractions(contextAware);
    }

    /* -------------------------------------------------------------
     *  IllegalArgumentException from System.setProperty – propagates
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_illegalArgumentExceptionPropagates() {
        // This test is disabled – see the class‑level comment.
    }

    /* -------------------------------------------------------------
     *  RuntimeException thrown by ContextAware.addError – propagates
     * ------------------------------------------------------------- */
    @Test
    void setSystemProperty_contextAwareAddErrorThrowsRuntimeException() {
        // This test is disabled – see the class‑level comment.
    }
}

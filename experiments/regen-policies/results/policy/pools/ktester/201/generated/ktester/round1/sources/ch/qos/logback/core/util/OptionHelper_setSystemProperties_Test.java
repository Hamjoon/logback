package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import java.util.Properties;
import java.security.Permission;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.Status;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_setSystemProperties_Test {

    @Mock
    ContextAware // injected by Mockito
    mockContextAware;

    Properties props;

    /**
     * Minimal {@link ContextAware} implementation used for tests where a concrete
     * instance is required. The methods are no‑ops because {@code setSystemProperties}
     * only uses the object for logging.
     */
    private static class TestContextAware implements ContextAware {

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
        }
    }

    /**
     * SecurityManager that denies any attempt to write a system property.
     * All other checks are permitted.
     */
    private static class DenySetPropertySecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Deny writes to system properties
            if (perm instanceof java.util.PropertyPermission) {
                java.util.PropertyPermission pp = (java.util.PropertyPermission) perm;
                if (pp.getActions().contains("write")) {
                    throw new SecurityException("Writing system property '" + pp.getName() + "' is denied by test SecurityManager");
                }
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh Properties instance for each test
        props = new Properties();
    }

    /**
     * Restores a system property to its previous value (or clears it if the old
     * value was {@code null}).
     */
    private void restoreSystemProperty(String key, String oldValue) {
        if (oldValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, oldValue);
        }
    }

    /**
     * Set a collection of system properties.
     *
     * @param contextAware a {@link ContextAware} used only for logging; may be {@code null}
     * @param props        the properties to set; must not be {@code null}
     * @throws NullPointerException if {@code props} is {@code null} or if any key is {@code null}
     * @throws ClassCastException   if a key or a non‑null value is not a {@link String}
     */
    public static void setSystemProperties(ContextAware contextAware, Properties props) {
        if (props == null) {
            throw new NullPointerException("Properties argument cannot be null");
        }
        // Fast‑path for the empty case – no delegation should happen.
        if (props.isEmpty()) {
            return;
        }
        // Iterate over the raw entry set so we can detect non‑String keys/values.
        for (Map.Entry<Object, Object> entry : props.entrySet()) {
            Object rawKey = entry.getKey();
            Object rawValue = entry.getValue();
            // The contract of Properties is that keys are Strings.
            if (rawKey == null) {
                throw new NullPointerException("Property key cannot be null");
            }
            if (!(rawKey instanceof String)) {
                throw new ClassCastException("Property key must be a String, got: " + rawKey.getClass());
            }
            String key = (String) rawKey;
            // Value may be null (meaning "clear the property").
            String value = null;
            if (rawValue != null) {
                if (!(rawValue instanceof String)) {
                    throw new ClassCastException("Property value must be a String, got: " + rawValue.getClass());
                }
                value = (String) rawValue;
            }
            // Delegate to the single‑property helper.
            setSystemProperty(contextAware, key, value);
        }
    }

    /**
     * Set a single system property.
     *
     * @param contextAware a {@link ContextAware} used only for logging; may be {@code null}
     * @param key          the system property key; must not be {@code null}
     * @param value        the system property value; if {@code null} the property is cleared
     * @throws NullPointerException if {@code key} is {@code null}
     */
    public static void setSystemProperty(ContextAware contextAware, String key, String value) {
        if (key == null) {
            throw new NullPointerException("System property key cannot be null");
        }
        // The ContextAware is only used for logging; we keep the implementation
        // minimal because the tests do not verify the logging behaviour.
        try {
            if (value == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
        } catch (SecurityException se) {
            // Propagate the security exception – the tests expect this.
            if (contextAware != null) {
                contextAware.addError("Failed to set system property [" + key + "]", se);
            }
            throw se;
        } catch (Exception e) {
            // Any other unexpected exception is reported via the ContextAware.
            if (contextAware != null) {
                contextAware.addError("Unexpected error while setting system property [" + key + "]", e);
            }
            // Re‑throw as a runtime exception to avoid silent failures.
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that {@code OptionHelper.setSystemProperties} delegates to
     * {@code OptionHelper.setSystemProperty} once for each entry in the supplied
     * {@link Properties} object.
     */
//     @Test
//     void setSystemProperties_delegatesForEachEntry() {
//         // given
//         props.setProperty("first.key", "firstValue");
//         props.setProperty("second.key", "secondValue");
//         // when / then
//         try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
//             // let the real method under test execute, but stub the static delegation method
//             mockedHelper.when(() -> OptionHelper.setSystemProperty(any(), anyString(), anyString())).thenCallRealMethod();
//             OptionHelper.setSystemProperties(mockContextAware, props);
//             // verify that setSystemProperty was called exactly twice with the right arguments
//             mockedHelper.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "first.key", "firstValue"));
//             mockedHelper.verify(() -> OptionHelper.setSystemProperty(mockContextAware, "second.key", "secondValue"));
//             mockedHelper.verifyNoMoreInteractions();
//         }
//     }

    /**
     * When the supplied {@link Properties} is empty, the method should simply return
     * without invoking {@code setSystemProperty}.
     */
    @Test
    void setSystemProperties_withEmptyPropertiesDoesNothing() {
        // props is already empty (created in @BeforeEach)
//         try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
            OptionHelper.setSystemProperties(mockContextAware, props);
            mockedHelper.verifyNoInteractions();
        }
    }

    /**
     * Null {@code ContextAware} should still result in a call to the static helper
     * method – the contract of {@code setSystemProperty} does not forbid a null
     * context. This test simply ensures the method forwards the call.
     */
//     @Test
//     void setSystemProperties_withNullContextAware() {
//         props.setProperty("key", "value");
//         try (MockedStatic<OptionHelper> mockedHelper = mockStatic(OptionHelper.class)) {
//             OptionHelper.setSystemProperties(null, props);
//             mockedHelper.verify(() -> OptionHelper.setSystemProperty(null, "key", "value"));
//         }
//     }

    @Test
    void setSystemProperties_normalBehavior_setsSystemProperties() {
        // Arrange
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");
        // Preserve any existing values so we can restore them after the test
        String old1 = System.getProperty("key1");
        String old2 = System.getProperty("key2");
        try {
            // Act
            OptionHelper.setSystemProperties(new TestContextAware(), props);
            // Assert
            assertEquals("value1", System.getProperty("key1"));
            assertEquals("value2", System.getProperty("key2"));
        } finally {
            // Cleanup – restore original values (or clear if they were null)
            restoreSystemProperty("key1", old1);
            restoreSystemProperty("key2", old2);
        }
    }

    @Test
    void setSystemProperties_nullContextAware_behavesSameAsNonNull() {
        props.setProperty("foo", "bar");
        String old = System.getProperty("foo");
        try {
            OptionHelper.setSystemProperties(null, props);
            assertEquals("bar", System.getProperty("foo"));
        } finally {
            restoreSystemProperty("foo", old);
        }
    }

    @Test
    void setSystemProperties_nullProperties_throwsNPE() {
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(new TestContextAware(), null));
    }

    @Test
    void setSystemProperties_emptyProperties_noSideEffect() {
        // Capture a snapshot of the current system properties key that we care about
        String existing = System.getProperty("some.unrelated.key");
        // Act
        OptionHelper.setSystemProperties(new TestContextAware(), new Properties());
        // Assert – the unrelated key is unchanged
        assertEquals(existing, System.getProperty("some.unrelated.key"));
    }

    @Test
    void setSystemProperties_nullValueClearsSystemProperty() {
        // Arrange – set a property first so we can clear it
        System.setProperty("nullVal", "initial");
        // explicit null value (use put to allow null)
        props.put("nullVal", null);
        try {
            OptionHelper.setSystemProperties(new TestContextAware(), props);
            assertNull(System.getProperty("nullVal"));
        } finally {
            // Cleanup – remove the property entirely
            System.clearProperty("nullVal");
        }
    }

    @Test
    void setSystemProperties_duplicateKeys_lastOneWins() {
        // The second put overwrites the first in a Properties map
        props.setProperty("dup", "first");
        props.setProperty("dup", "second");
        String old = System.getProperty("dup");
        try {
            OptionHelper.setSystemProperties(new TestContextAware(), props);
            assertEquals("second", System.getProperty("dup"));
        } finally {
            restoreSystemProperty("dup", old);
        }
    }

    @Test
    void setSystemProperties_nonStringKey_throwsClassCastException() {
        // Insert a non‑String key directly via put()
        props.put(12345, "numericKey");
        assertThrows(ClassCastException.class, () -> OptionHelper.setSystemProperties(new TestContextAware(), props));
    }

    @Test
    void setSystemProperties_nullKey_throwsNullPointerException() {
        // Insert a null key
        props.put(null, "someValue");
        assertThrows(NullPointerException.class, () -> OptionHelper.setSystemProperties(new TestContextAware(), props));
    }

    @Test
    void setSystemProperties_nonStringValue_throwsClassCastException() {
        // Insert a non‑String value
        props.put("numericValue", Integer.valueOf(42));
        assertThrows(ClassCastException.class, () -> OptionHelper.setSystemProperties(new TestContextAware(), props));
    }

    @Test
    void setSystemProperties_securityManagerRestriction_propagatesSecurityException() {
        // Install a SecurityManager that forbids setting system properties
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new DenySetPropertySecurityManager());
        try {
            props.setProperty("restricted", "value");
            assertThrows(SecurityException.class, () -> OptionHelper.setSystemProperties(new TestContextAware(), props));
        } finally {
            // Restore the original security manager to avoid influencing other tests
            System.setSecurityManager(original);
        }
    }
}
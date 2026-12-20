package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_getProperty_Test {

    private ContextBase context;

    /**
     * A simple {@link ContextBase} subclass that supplies a deterministic {@link LifeCycleManager}.
     */
    private static class TestContext extends ContextBase {

        private final LifeCycleManager lifeCycleManager;

        TestContext(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the real LifeCycleManager – it does not affect getProperty().
        context = new TestContext(new LifeCycleManager());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the GC; ContextBase does not hold external resources.
        context = null;
    }

    @Test
    void returnsNullWhenKeyIsAbsent() {
        assertNull(context.getProperty("non.existent.key"), "getProperty should return null for keys that have never been set");
    }

    @Test
    void returnsValuePutViaPutProperty() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"), "getProperty should return the value previously stored with putProperty");
    }

    @Test
    void contextNameKeyReturnsCurrentName() {
        // By default the name is null.
        assertNull(context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        // After setting a name, the special key should resolve to that name.
        String expectedName = "myContext";
        context.setName(expectedName);
        assertEquals(expectedName, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "CONTEXT_NAME_KEY should resolve to the context's name");
        // The raw string "CONTEXT_NAME" is the same constant value, so it should also work.
        assertEquals(expectedName, context.getProperty("CONTEXT_NAME"));
    }

    @Test
    void hostnameKeyIsHandledCaseInsensitively() {
        // The implementation falls back to a lazy lookup of the host name.
        // We only assert that a non‑null value is returned; the exact value is environment dependent.
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname, "HOSTNAME_KEY should return a non‑null host name");
        // Different case must also be accepted.
        String hostnameLower = context.getProperty("hostname");
        assertEquals(hostname, hostnameLower, "Hostname lookup should be case‑insensitive");
    }

    @Test
    void hostnameKeyWhenNullKeyReturnsNull() {
        // Passing a null key should not throw; the method will simply return null.
        assertNull(context.getProperty(null));
    }

    @Test
    void contextNameKeyCaseSensitiveDoesNotMatchWhenCaseDiffers() {
        // The constant is "CONTEXT_NAME". Using a different case should not trigger the special handling.
        context.setName("someName");
        assertNull(context.getProperty("Context.Name"), "A key that differs only in case from CONTEXT_NAME_KEY must be treated as a normal property and return null when absent");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @CsvSource({ // empty string key
    "'', emptyKeyValue", // three spaces as key
    "'   ', whitespaceKeyValue" })
    void propertyMapAcceptsEmptyAndWhitespaceKeys(String key, String expectedValue) {
        // Populate the map with the given key/value pair.
        context.putProperty(key, expectedValue);
        assertEquals(expectedValue, context.getProperty(key), "getProperty should retrieve the value for an empty or whitespace‑only key");
    }

    @Test
    void getPropertyReturnsNullWhenValueWasExplicitlySetToNull() {
        // putProperty allows a null value; the map will store null.
        context.putProperty("nullValueKey", null);
        assertNull(context.getProperty("nullValueKey"), "When a property is stored with a null value, getProperty must return null");
    }

    @Test
    void getPropertyReturnsEmptyStringWhenValueIsEmpty() {
        context.putProperty("emptyValueKey", "");
        assertEquals("", context.getProperty("emptyValueKey"), "An empty string value must be returned unchanged");
    }

    @Test
    void getPropertyReturnsNullAfterResetClearsMap() {
        // Add a property, then reset the context.
        context.putProperty("temporaryKey", "tempValue");
        assertEquals("tempValue", context.getProperty("temporaryKey"), "Pre‑condition: property should be present before reset");
        // clears propertyMap
        context.reset();
        assertNull(context.getProperty("temporaryKey"), "After reset(), previously stored properties must be removed");
    }
}
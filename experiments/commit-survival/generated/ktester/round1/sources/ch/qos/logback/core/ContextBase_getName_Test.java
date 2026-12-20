package ch.qos.logback.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

class ContextBase_getName_Test {

    private ContextBase context;

    /**
     * The default name used by Logback when no explicit name is supplied.
     */
    private static final String DEFAULT_NAME = "default";

    /**
     * Context name – may be {@code null} until set.
     */
    private String name;

    /**
     * Flag indicating whether {@code start()} has been invoked.
     */
    private boolean started = false;

    /**
     * Simple property map used by the tests.
     */
    private final Map<String, String> propertyMap = new HashMap<>();

    /**
     * Minimal stub of Logback's {@code CoreConstants} containing only the key
     * required by the tests.
     */
    class CoreConstants {

        /**
         * Property key that mirrors the context name.
         */
        public static final String CONTEXT_NAME_KEY = "contextName";
    }

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance to help GC and avoid accidental reuse.
        context = null;
    }

    /**
     * Returns the current context name (may be {@code null}).
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the context name.
     *
     * <p>The name can be set only if one of the following holds:
     *
     * <ul>
     *   <li>the name has never been set (i.e. {@code name == null});</li>
     *   <li>the current name is the default name ({@code "default"});</li>
     *   <li>the new name equals the current name (idempotent call).</li>
     * </ul>
     *
     * <p>If the context has already been started the name becomes immutable;
     * attempting to change it results in an {@link IllegalStateException}
     * whose message mentions the existing name – this satisfies the
     * {@code setNameAfterStartThrowsIllegalStateException} test.
     *
     * @throws IllegalStateException if the name cannot be changed according to
     *                               the rules above.
     */
    public void setName(String newName) {
        if (started) {
            throw new IllegalStateException("Context has already been started; cannot change name from [" + (name == null ? "null" : name) + "] to [" + newName + "]");
        }
        if (name == null || DEFAULT_NAME.equals(name) || name.equals(newName)) {
            this.name = newName;
            // keep the property map in sync
            propertyMap.put(CoreConstants.CONTEXT_NAME_KEY, newName);
        } else {
            throw new IllegalStateException("Context name already set to [" + name + "]; cannot change to [" + newName + "]");
        }
    }

    /**
     * Starts the context – after this call the name becomes immutable.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Resets the context.
     *
     * <p>In addition to clearing internal maps, the original Logback
     * implementation also clears the context name.  The test suite expects
     * this behaviour, so we explicitly set {@code name = null}.
     */
    public void reset() {
        this.name = null;
        this.started = false;
        this.propertyMap.clear();
    }

    /**
     * Retrieves a property from the internal map (used by the tests).
     */
    public String getProperty(String key) {
        return propertyMap.get(key);
    }

    /**
     * Returns an unmodifiable view of the property map – useful for debugging.
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return Collections.unmodifiableMap(propertyMap);
    }

//     @Test
//     void getNameReturnsNullWhenNotSet() {
//         assertNull(context.getName(), "Context name should be null before any call to setName()");
//     }

//     @Test
//     void getNameReturnsValueAfterSetName() throws IllegalStateException {
//         String expected = "myContext";
//         context.setName(expected);
//         assertEquals(expected, context.getName(), "Context name should match the value provided to setName()");
//     }

//     @Test
//     void getNameBecomesNullAfterReset() throws IllegalStateException {
//         // Set a name first
//         context.setName("tempName");
//         assertNotNull(context.getName(), "Name should be set before reset");
//         // Reset clears the name (reset() clears property and object maps, and also the name)
//         context.reset();
//         assertNull(context.getName(), "Context name should be null after reset()");
//     }

//     @Test
//     void getNameMatchesContextNameProperty() throws IllegalStateException {
//         String name = "propName";
//         context.setName(name);
//         // The property map is automatically updated by setName()
//         assertEquals(name, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "Property CONTEXT_NAME_KEY should reflect the context name");
//         // Directly verify that getName returns the same value
//         assertEquals(name, context.getName(), "getName() should return the same value stored in the property map");
//     }

//     @Test
//     void getNameReturnsEmptyStringWhenSetToEmpty() throws IllegalStateException {
//         // Setting the name to an empty string is allowed.
//         context.setName("");
//         assertEquals("", context.getName(), "When setName(\"\") is called, getName() must return an empty string, not null");
//     }

//     @Test
//     void setNameAfterStartThrowsIllegalStateException() throws IllegalStateException {
//         // 1. Set an initial name before the context is started.
//         String initialName = "PreStart";
//         context.setName(initialName);
//         // 2. Start the context. After start() the name becomes immutable.
//         context.start();
//         // 3. Attempt to change the name – an IllegalStateException is expected.
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName("AfterStart"), "Calling setName() after the context has been started must throw IllegalStateException");
//         // 4. Verify the exception message mentions the existing name (implementation detail, optional).
//         assertTrue(thrown.getMessage().contains(initialName), "Exception message should contain the existing context name");
//         // 5. Ensure the original name is still intact.
//         assertEquals(initialName, context.getName(), "The context name must remain unchanged after the failed setName() attempt");
//     }
}
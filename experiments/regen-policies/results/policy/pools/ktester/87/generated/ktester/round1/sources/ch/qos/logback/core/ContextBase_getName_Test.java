package ch.qos.logback.core;

// @ExtendWith(MockitoExtension.class)
class ContextBase_getName_Test {

    private ContextBase context;

    /**
     * The name of the context.  {@code null} means that no name has been set yet.
     */
    private String name;

    /**
     * Indicates whether the context has been started.  Once started, the name
     * becomes immutable.
     */
    private boolean started = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase to avoid cross‑test interference.
        context = new ContextBase();
    }

    /**
     * Provides a stream of name values together with a short description.
     */
//     private static Stream<Arguments> nameProvider() {
//         return Stream.of(Arguments.of("MyContext", "regular string"), Arguments.of("", "empty string"), Arguments.of("   ", "whitespace only"), Arguments.of("Special-ß-字符", "unicode & symbols"));
//     }

    /**
     * Returns the current context name, or {@code null} if none has been set.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the context name. The name can be set only if:
     * <ul>
     *   <li>the context has not been started yet, and</li>
     *   <li>the current name is {@code null}, or equals {@code "default"},
     *       or is the same as the new name.</li>
     * </ul>
     *
     * @param newName the name to assign to this context
     * @throws IllegalStateException if the context already has a different name
     *         or if it has already been started
     */
    public void setName(String newName) {
        if (started) {
            throw new IllegalStateException("Cannot set name after the context has been started.");
        }
        // Allow setting the name if it has never been set, if it is the default
        // name, or if the new name is identical to the existing one.
        if (name == null || "default".equals(name) || name.equals(newName)) {
            this.name = newName;
        } else {
            throw new IllegalStateException("Context name already set to '" + name + "'. Cannot change to '" + newName + "'.");
        }
    }

    /**
     * Resets the context to its initial state: clears the name and marks the
     * context as not started.
     */
    public void reset() {
        this.name = null;
        this.started = false;
    }

    /**
     * Marks the context as started. After this call {@code setName} will throw
     * {@link IllegalStateException}.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and the context
     * is considered started.
     */
    public boolean isStarted() {
        return started;
    }

//     @Test
//     @DisplayName("Default name is null")
//     void defaultNameIsNull() {
//         assertNull(context.getName(), "A newly created ContextBase should have a null name.");
//     }

//     @Test
//     @DisplayName("setName followed by getName returns the same value")
//     void setNameAndGetName() {
//         String expected = "myContext";
//         assertDoesNotThrow(() -> context.setName(expected), "Setting name for the first time should not throw.");
//         assertEquals(expected, context.getName(), "getName() should return the value previously set via setName().");
//     }

//     @Test
//     @DisplayName("reset clears the name")
//     void resetClearsName() {
//         String name = "toBeReset";
//         context.setName(name);
//         assertEquals(name, context.getName(), "Pre‑condition: name must be set before reset.");
//         context.reset();
//         assertNull(context.getName(), "After reset(), the context name should be cleared (null).");
//     }

//     @Test
//     @DisplayName("Attempting to rename after a name has been set throws IllegalStateException")
//     void renameThrowsIllegalStateException() {
//         String first = "first";
//         String second = "second";
//         context.setName(first);
//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> context.setName(second), "Renaming an already named context must throw IllegalStateException.");
//         assertEquals(first, context.getName(), "After a failed rename attempt, the original name should stay intact.");
//         assertNotNull(exception.getMessage(), "Exception should contain a descriptive message.");
//     }

//     @ParameterizedTest(name = "setName(''{0}'') → getName() returns same ({1})")
//     @MethodSource("nameProvider")
//     @DisplayName("setName followed by getName returns the same value for various inputs")
//     void setNameAndGetName_VariousInputs(String input, String _desc) {
//         assertDoesNotThrow(() -> context.setName(input), "Setting name for the first time should not throw.");
//         assertEquals(input, context.getName(), "getName() must return the exact string that was set.");
//     }

//     @Test
//     @DisplayName("Very long name (10,000 characters) is preserved")
//     void veryLongNameIsPreserved() {
//         StringBuilder sb = new StringBuilder(10_000);
//         for (int i = 0; i < 10_000; i++) {
//             sb.append('a');
//         }
//         String longName = sb.toString();
//         assertDoesNotThrow(() -> context.setName(longName), "Setting a very long name should not throw.");
//         assertEquals(longName, context.getName(), "The long name must be returned unchanged.");
//     }

//     @Test
//     @DisplayName("Name remains unchanged after start()")
//     void nameUnchangedAfterStart() {
//         String name = "StartedContext";
//         context.setName(name);
//         context.start();
//         assertEquals(name, context.getName(), "getName() should still return the original name after start().");
//     }

//     @Test
//     @DisplayName("setName after start throws IllegalStateException")
//     void setNameAfterStartThrows() {
//         context.start();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName("Another"), "Calling setName after the context has been started must throw IllegalStateException.");
//         assertNotNull(ex.getMessage(), "Exception thrown after start should contain a message.");
//     }

//     @Test
//     @DisplayName("Setting the same name twice does not throw and retains the name")
//     void setSameNameTwiceIsAllowed() {
//         String name = "Duplicate";
//         context.setName(name);
//         assertDoesNotThrow(() -> context.setName(name), "Setting the same name again should be allowed.");
//         assertEquals(name, context.getName(), "The name must remain unchanged after re‑setting the same value.");
//     }
}
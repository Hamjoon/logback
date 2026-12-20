package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ContextBase_setName_Test {

    private InstrumentedLifeCycleManager lifeCycleManager;

    private InstrumentedContextBase context;

    /* --------------------------------------------------------------------- *
     *  Helper classes – they are identical to the ones used in the original
     *  ContextBaseTest but are kept here to keep this test class self‑contained.
     * --------------------------------------------------------------------- */
    private static class InstrumentedContextBase extends ContextBase {

        private final LifeCycleManager lifeCycleManager;

        InstrumentedContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }
    }

    private static class InstrumentedLifeCycleManager extends LifeCycleManager {

        private LifeCycle lastComponent;

        private boolean resetCalled;

        @Override
        public void register(LifeCycle component) {
            lastComponent = component;
            super.register(component);
        }

        @Override
        public void reset() {
            resetCalled = true;
            super.reset();
        }

        public LifeCycle getLastComponent() {
            return lastComponent;
        }

        public boolean isResetCalled() {
            return resetCalled;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        lifeCycleManager = new InstrumentedLifeCycleManager();
        context = new InstrumentedContextBase(lifeCycleManager);
    }

    /**
     * Supplies all test cases from the JSON matrix except the special
     * “two‑step idempotent after a successful rename” case, which is covered
     * by a dedicated test method below.
     */
    private static Stream<Arguments> provideSetNameScenarios() {
        return Stream.of(// 1. Initial naming when name is null
        arguments("Initial naming when name is null", null, "myContext", null, "myContext"), // 2. Idempotent naming – same non‑null value
        arguments("Idempotent naming – same non‑null value", "myContext", "myContext", null, "myContext"), // 3. Allow rename when current name is the default context name
        arguments("Allow rename when current name is the default context name", CoreConstants.DEFAULT_CONTEXT_NAME, "newName", null, "newName"), // 4. Illegal rename after a non‑default name has been set
        arguments("Illegal rename after a non‑default name has been set", "first", "second", IllegalStateException.class, "first"), // 5. Setting name to null when current name is null
        arguments("Setting name to null when current name is null", null, null, null, null), // 6. Setting name to null when a non‑default name already exists
        arguments("Setting name to null when a non‑default name already exists", "first", null, IllegalStateException.class, "first"), // 7. Setting name to null when current name is DEFAULT_CONTEXT_NAME
        arguments("Setting name to null when current name is DEFAULT_CONTEXT_NAME", CoreConstants.DEFAULT_CONTEXT_NAME, null, null, null), // 8. Setting name to empty string when current name is null
        arguments("Setting name to empty string when current name is null", null, "", null, ""), // 9. Setting name to empty string when current name is DEFAULT_CONTEXT_NAME
        arguments("Setting name to empty string when current name is DEFAULT_CONTEXT_NAME", CoreConstants.DEFAULT_CONTEXT_NAME, "", null, ""), //10. Setting name to empty string when current name is a non‑default value
        arguments("Setting name to empty string when current name is a non‑default value", "existing", "", IllegalStateException.class, "existing"), //11. Idempotent naming when current name is DEFAULT_CONTEXT_NAME
        arguments("Idempotent naming when current name is DEFAULT_CONTEXT_NAME", CoreConstants.DEFAULT_CONTEXT_NAME, CoreConstants.DEFAULT_CONTEXT_NAME, null, CoreConstants.DEFAULT_CONTEXT_NAME), //12. Idempotent naming when both current and supplied name are null
        arguments("Idempotent naming when both current and supplied name are null", null, null, null, null), //13. Rename to DEFAULT_CONTEXT_NAME when current name is null
        arguments("Rename to DEFAULT_CONTEXT_NAME when current name is null", null, CoreConstants.DEFAULT_CONTEXT_NAME, null, CoreConstants.DEFAULT_CONTEXT_NAME), //14. Illegal rename to DEFAULT_CONTEXT_NAME when current name is non‑default
        arguments("Illegal rename to DEFAULT_CONTEXT_NAME when current name is non‑default", "custom", CoreConstants.DEFAULT_CONTEXT_NAME, IllegalStateException.class, "custom"));
    }

    /**
     * Verify that a fresh ContextBase can be named for the first time.
     * After naming, {@link ContextBase#getName()} must return the new name
     * and the special property {@code CONTEXT_NAME} must be populated.
     */
    @Test
    void setNameFirstTimeSucceeds() {
        String newName = "myContext";
        context.setName(newName);
        assertEquals(newName, context.getName(), "Context name should be set");
        assertEquals(newName, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "Context name property should be stored");
        // raw key check – many callers use the literal string
        assertEquals(newName, context.getProperty("CONTEXT_NAME"));
    }

    /**
     * Setting the same name twice must be a no‑op and must not throw.
     */
    @Test
    void idempotentSetSameName() {
        String name = "hello";
        context.setName(name);
        // second call should simply return
        assertDoesNotThrow(() -> context.setName(name));
        assertEquals(name, context.getName());
    }

    /**
     * Renaming a context after it has already been given a non‑default name
     * must raise {@link IllegalStateException}.
     */
    @Test
    void renameNotAllowedAfterFirstAssignment() {
        context.setName("first");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> context.setName("second"));
        assertEquals("Context has been already given a name", ex.getMessage());
    }

    /**
     * The default context name is treated specially: a context that is still
     * using the default name may be renamed once.
     */
    @Test
    void renameWhenDefaultNameIsSet() {
        // first set to the framework default
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        // now rename to a custom name – this should be allowed
        String custom = "customName";
        assertDoesNotThrow(() -> context.setName(custom));
        assertEquals(custom, context.getName());
    }

    /**
     * A null argument is ignored when the context has not been named yet.
     * The internal name stays null and no exception is thrown.
     */
    @Test
    void setNameWithNullWhenUnnamed() {
        assertDoesNotThrow(() -> context.setName(null));
        assertNull(context.getName(), "Name should remain null after setting null");
    }

    /**
     * Parameterized test that drives the majority of scenarios described in the
     * supplied JSON test matrix.
     *
     * @param displayName       a readable name for the test case
     * @param initialName       the name the context has before the call under test
     * @param nameToSet         argument passed to {@code setName}
     * @param expectedException the exception we expect (null if no exception)
     * @param expectedFinalName the name we expect after the call (null is allowed)
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSetNameScenarios")
    void setNameScenarios(String displayName, String initialName, String nameToSet, Class<? extends Throwable> expectedException, String expectedFinalName) {
        // -------------------------------------------------------------
        // Arrange – give the context the required initial state
        // -------------------------------------------------------------
        if (initialName != null) {
            // The first call is always allowed (null → something or default → something)
            context.setName(initialName);
        }
        // -------------------------------------------------------------
        // Act & Assert
        // -------------------------------------------------------------
        if (expectedException != null) {
            // All expected exceptions in the matrix are IllegalStateException,
            // so we can safely cast to that type for the purpose of message checking.
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.setName(nameToSet), "Expected an exception for this scenario");
            // Verify the message for the specific IllegalStateException used by ContextBase
            assertEquals("Context has been already given a name", thrown.getMessage(), "Exception message should match the contract");
        } else {
            assertDoesNotThrow(() -> context.setName(nameToSet), "setName should not throw for this scenario");
            assertEquals(expectedFinalName, context.getName(), "Context name after setName");
            // For non‑null names we also expect the property map to contain the entry
            if (expectedFinalName != null) {
                assertEquals(expectedFinalName, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "Property map must contain the new context name");
                assertEquals(expectedFinalName, context.getProperty("CONTEXT_NAME"), "Raw key check – callers may use the literal string");
            }
        }
    }

    /**
     * Special case: after a successful first assignment, a second call with the
     * same value must be a no‑op (idempotent). This test mimics the JSON entry
     * “Idempotent naming after a successful rename”.
     */
    @Test
    void idempotentNamingAfterSuccessfulRename() {
        // first call changes name from null to "first"
        String first = "first";
        context.setName(first);
        assertEquals(first, context.getName(), "First assignment must succeed");
        // second call supplies the same value – should be a no‑op and not throw
        assertDoesNotThrow(() -> context.setName(first), "Second identical setName must not throw");
        assertEquals(first, context.getName(), "Name must remain unchanged after idempotent call");
    }
}

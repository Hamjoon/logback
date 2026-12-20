package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

// import ch.qos.logback.core.status.BasicStatusManager;
@ExtendWith(MockitoExtension.class)
class ContextBase_getStatusManager_Test {

    private ContextBase context;

    /**
     * Simple concrete {@link StatusManager} used in the “CustomStatusManager” test case.
     * Extending {@link BasicStatusManager} gives us a ready‑made implementation of the
     * {@link StatusManager} interface without having to stub out the huge number of
     * overloads that the interface defines.
     */
    static class TestStatusManager extends BasicStatusManager {
        // No additional behaviour needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises the default
        // StatusManager (a BasicStatusManager instance).
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the GC in long test suites.
        context = null;
    }

    @Test
    void getStatusManager_returnsNonNullInstance() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "StatusManager should never be null");
    }

    @Test
    void getStatusManager_returnsSameInstanceOnRepeatedCalls() {
        StatusManager first = context.getStatusManager();
        StatusManager second = context.getStatusManager();
        assertSame(first, second, "Repeated calls must return the same StatusManager instance");
    }

    @Test
    void getStatusManager_returnsBasicStatusManagerByDefault() {
        StatusManager sm = context.getStatusManager();
        assertTrue(sm instanceof BasicStatusManager, "Default StatusManager should be an instance of BasicStatusManager");
    }

    @Test
    void setStatusManager_allowsReplacement() {
        // Arrange – create a mock StatusManager
        StatusManager mockSm = mock(StatusManager.class);
        // Act – replace the default manager
        context.setStatusManager(mockSm);
        StatusManager retrieved = context.getStatusManager();
        // Assert – the retrieved manager is the one we set
        assertSame(mockSm, retrieved, "setStatusManager should replace the existing manager");
    }

    /**
     * Verifies that after calling {@code setStatusManager(null)} the getter
     * returns {@code null}. This matches the “SetNullStatusManager” group.
     */
    @Test
    void setStatusManager_allowsNull() {
        // Act
        context.setStatusManager(null);
        // Assert
        assertNull(context.getStatusManager(), "After setting a null StatusManager, getStatusManager() should return null");
    }

    @Test
    void customStatusManager_isReturnedAfterSet() {
        // Arrange – create a custom concrete StatusManager
        TestStatusManager custom = new TestStatusManager();
        // Act
        context.setStatusManager(custom);
        StatusManager retrieved = context.getStatusManager();
        // Assert – the retrieved manager is exactly the custom instance
        assertSame(custom, retrieved, "After setting a custom StatusManager, getStatusManager() should return the same instance");
    }

    @Test
    void resetRestoresDefaultBasicStatusManager() {
        // Arrange – replace with a custom manager first
        TestStatusManager custom = new TestStatusManager();
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager(), "Pre‑condition: custom manager should be set");
        // Act – reset the context
        context.reset();
        // Assert – a fresh BasicStatusManager is present
        StatusManager afterReset = context.getStatusManager();
        assertNotNull(afterReset, "StatusManager after reset must not be null");
        assertTrue(afterReset instanceof BasicStatusManager, "After reset, the StatusManager should be a BasicStatusManager");
        assertNotSame(custom, afterReset, "The manager after reset must not be the previously set custom instance");
    }

    @Test
    void getStatusManager_referenceEqualityWithPrivateField() throws Exception {
        // Use reflection to obtain the private field 'sm'
        Field smField = ContextBase.class.getDeclaredField("sm");
        smField.setAccessible(true);
        Object fieldValue = smField.get(context);
        // Compare with the public getter
        StatusManager viaGetter = context.getStatusManager();
        assertSame(fieldValue, viaGetter, "The object returned by getStatusManager() must be the same reference as the private field 'sm'");
    }

    /**
     * Verifies that {@code setStatusManager(null)} is not allowed.
     * The real {@link ContextBase} throws {@link IllegalArgumentException}
     * when a null argument is supplied.
     */
    @Test
    void setStatusManager_disallowsNull() {
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> context.setStatusManager(null), "null StatusManager should not be allowed");
        assertEquals("null StatusManager not allowed", ex.getMessage());
    }

    /**
     * In the current Logback implementation {@code reset()} does **not**
     * replace a custom {@link StatusManager} with a new {@link BasicStatusManager};
     * it merely clears the existing manager. Therefore the test checks that the
     * same instance is retained after reset.
     */
    @Test
    void resetDoesNotReplaceCustomStatusManager() {
        // Arrange – replace with a custom manager first
        TestStatusManager custom = new TestStatusManager();
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager(), "Pre‑condition: custom manager should be set");
        // Act – reset the context
        context.reset();
        // Assert – the same manager instance is still present (but cleared)
        StatusManager afterReset = context.getStatusManager();
        assertNotNull(afterReset, "StatusManager after reset must not be null");
        assertSame(custom, afterReset, "After reset, the same custom StatusManager instance should be retained");
    }
}

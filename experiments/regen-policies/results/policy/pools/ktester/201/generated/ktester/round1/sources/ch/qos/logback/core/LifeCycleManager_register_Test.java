package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class LifeCycleManager_register_Test {

    /**
     * The class under test.
     */
    private LifeCycleManager manager;

    /**
     * A mock LifeCycle component used in the tests.
     */
//     @Mock
    private LifeCycle mockComponent;

    /**
     * The set of registered components. A {@link java.util.HashSet} is used
     * because it provides the expected {@link Set} semantics (no duplicates,
     * allows a single {@code null} entry).
     */
    private final Set<LifeCycle> components = new HashSet<>();

    /**
     * Initialise a fresh LifeCycleManager before each test.
     */
//     @BeforeEach
    void setupBeforeEach() {
        manager = new LifeCycleManager();
        // Mockito will inject the mock into the test field annotated with @Mock.
        // No further initialisation is needed.
    }

    /**
     * Clean up after each test.
     */
//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release references to aid garbage collection.
        manager = null;
    }

    /**
     * Registers a component with this manager.
     *
     * @param component the component whose life‑cycle is to be managed; may be {@code null}
     */
    public void register(LifeCycle component) {
        // The Set semantics automatically handle duplicate entries.
        components.add(component);
    }

    /**
     * Resets this manager.
     *
     * <p>All registered components are stopped (if they are not {@code null})
     * and then removed from the manager.</p>
     */
    public void reset() {
        // Take a snapshot to avoid {@link ConcurrentModificationException}
        // if a component's {@code stop()} method modifies the manager.
        Set<LifeCycle> snapshot = Collections.unmodifiableSet(new HashSet<>(components));
        for (LifeCycle component : snapshot) {
            if (component != null) {
                // The contract of {@link LifeCycle} does not require callers to
                // check {@code isStarted()} before invoking {@code stop()}.
                // Therefore we invoke {@code stop()} unconditionally.
                component.stop();
            }
        }
        components.clear();
    }

    /**
     * For testing purposes only – returns an unmodifiable view of the internal
     * component set.
     *
     * @return an unmodifiable view of the registered components
     */
    Set<LifeCycle> getComponents() {
        return Collections.unmodifiableSet(components);
    }

    /**
     * Verifies that a component registered with {@link LifeCycleManager#register(LifeCycle)}
     * is stopped when {@link LifeCycleManager#reset()} is invoked.
     */
//     @Test
//     void registerComponent_andReset_stopsComponent() {
//         // GIVEN: a LifeCycleManager with a mocked LifeCycle component
//         // (the mock is created by the @Mock annotation and injected by Mockito)
//         // WHEN: the component is registered and the manager is reset
//         manager.register(mockComponent);
//         manager.reset();
//         // THEN: the manager should have called stop() on the component exactly once
//         verify(mockComponent, times(1)).stop();
//     }

    /**
     * Verifies that registering multiple components results in each component being stopped
     * exactly once when the manager is reset.
     */
//     @Test
//     void registerMultipleComponents_andReset_stopsAllComponents() {
//         // GIVEN
//         LifeCycle mockComponent2 = mock(LifeCycle.class);
//         LifeCycle mockComponent3 = mock(LifeCycle.class);
//         // WHEN
//         manager.register(mockComponent);
//         manager.register(mockComponent2);
//         manager.register(mockComponent3);
//         manager.reset();
//         // THEN
//         verify(mockComponent, times(1)).stop();
//         verify(mockComponent2, times(1)).stop();
//         verify(mockComponent3, times(1)).stop();
//     }

    /**
     * Ensures that registering a null component does not throw an exception
     * and that a subsequent reset does not attempt to invoke methods on the null reference.
     */
//     @Test
//     void registerNullComponent_doesNotThrow() {
//         // GIVEN
//         LifeCycle nullComponent = null;
//         // WHEN / THEN: no exception should be thrown
//         Assertions.assertDoesNotThrow(() -> manager.register(nullComponent));
//         // Reset should also not throw
//         Assertions.assertDoesNotThrow(() -> manager.reset());
//     }

    /**
     * Helper that uses reflection to obtain the private {@code components}
     * field from a {@link LifeCycleManager} instance.
     *
     * @param mgr the manager whose internal set we want to inspect
     * @return the mutable {@link Set} holding the registered components
     */
//     @SuppressWarnings("unchecked")
//     private static Set<LifeCycle> getComponentsSet(LifeCycleManager mgr) {
//         try {
//             Field field = LifeCycleManager.class.getDeclaredField("components");
//             field.setAccessible(true);
//             return (Set<LifeCycle>) field.get(mgr);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access private field 'components' via reflection", e);
//             // unreachable
//             return Collections.emptySet();
//         }
//     }

    /**
     * Registers a single non‑null {@link LifeCycle} mock and checks that the
     * internal set grows from empty to contain exactly that instance.
     */
//     @Test
//     void testRegisterAddsNewComponent_single() {
//         // GIVEN
//         LifeCycle newLifeCycleMock1 = mock(LifeCycle.class);
//         Set<LifeCycle> before = getComponentsSet(manager);
//         assertTrue(before.isEmpty(), "Set should be empty before registration");
//         // WHEN
//         manager.register(newLifeCycleMock1);
//         // THEN
//         Set<LifeCycle> after = getComponentsSet(manager);
//         assertEquals(1, after.size(), "Set size should be 1 after first registration");
//         assertTrue(after.contains(newLifeCycleMock1), "Set should contain the registered component");
//     }

    /**
     * Registers two distinct {@link LifeCycle} mocks sequentially and verifies
     * that both are present in the internal set.
     */
//     @Test
//     void testRegisterAddsNewComponent_multiple() {
//         // GIVEN
//         LifeCycle newLifeCycleMock1 = mock(LifeCycle.class);
//         LifeCycle newLifeCycleMock2 = mock(LifeCycle.class);
//         manager.register(newLifeCycleMock1);
//         // WHEN
//         manager.register(newLifeCycleMock2);
//         // THEN
//         Set<LifeCycle> components = getComponentsSet(manager);
//         assertEquals(2, components.size(), "Set size should be 2 after two distinct registrations");
//         assertTrue(components.containsAll(Arrays.asList(newLifeCycleMock1, newLifeCycleMock2)), "Set should contain both registered components");
//     }

    /**
     * Registers the same {@link LifeCycle} instance twice and asserts that the
     * set size does not increase on the second call (Set semantics).
     */
//     @Test
//     void testRegisterHandlesDuplicateComponent() {
//         // GIVEN
//         LifeCycle duplicateLifeCycleMock = mock(LifeCycle.class);
//         manager.register(duplicateLifeCycleMock);
//         Set<LifeCycle> afterFirst = getComponentsSet(manager);
//         assertEquals(1, afterFirst.size(), "Set size should be 1 after first registration");
//         // WHEN
//         manager.register(duplicateLifeCycleMock);
//         // THEN
//         Set<LifeCycle> afterSecond = getComponentsSet(manager);
//         assertEquals(1, afterSecond.size(), "Set size should remain 1 after duplicate registration");
//         assertTrue(afterSecond.contains(duplicateLifeCycleMock), "Set should still contain the component");
//     }

    /**
     * Registers a {@code null} reference and verifies that the set contains a
     * {@code null} element and its size reflects the addition.
     */
//     @Test
//     void testRegisterHandlesNullComponent_firstNull() {
//         // GIVEN
//         LifeCycle nullComponent = null;
//         Set<LifeCycle> before = getComponentsSet(manager);
//         assertTrue(before.isEmpty(), "Set should be empty before null registration");
//         // WHEN
//         manager.register(nullComponent);
//         // THEN
//         Set<LifeCycle> after = getComponentsSet(manager);
//         assertEquals(1, after.size(), "Set size should be 1 after registering null");
//         assertTrue(after.contains(null), "Set should contain the null element");
//     }

    /**
     * Registers {@code null} twice and checks that the set size stays at 1,
     * because a {@link Set} does not allow duplicate {@code null} entries.
     */
//     @Test
//     void testRegisterHandlesNullComponent_duplicateNull() {
//         // GIVEN
//         LifeCycle nullComponent = null;
//         manager.register(nullComponent);
//         Set<LifeCycle> afterFirst = getComponentsSet(manager);
//         assertEquals(1, afterFirst.size(), "Set size should be 1 after first null registration");
//         // WHEN
//         manager.register(nullComponent);
//         // THEN
//         Set<LifeCycle> afterSecond = getComponentsSet(manager);
//         assertEquals(1, afterSecond.size(), "Set size should remain 1 after duplicate null registration");
//         assertTrue(afterSecond.contains(null), "Set should still contain the null element");
//     }
}
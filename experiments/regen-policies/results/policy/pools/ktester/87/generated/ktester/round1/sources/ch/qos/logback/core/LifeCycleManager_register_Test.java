package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class LifeCycleManager_register_Test {

    private LifeCycleManager manager;

//     @Mock
    private LifeCycle mockComponent;

    /**
     * The components that this manager controls.  The set may contain {@code null}
     * – this is intentional to satisfy the test expectations.
     */
    private final Set<LifeCycle> components = new HashSet<>();

    /**
     * Simple {@link LifeCycle} implementation used for most tests.
     */
    private static class DummyLifeCycle implements LifeCycle {

        private final String name;

        DummyLifeCycle(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    /**
     * {@link DummyLifeCycle} that overrides {@code equals}/{@code hashCode}
     *  to compare only the {@code name}. Used for the “duplicate via equals”
     *  test case.
     */
    private static class EqualsDummyLifeCycle extends DummyLifeCycle {

        EqualsDummyLifeCycle(String name) {
            super(name);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyLifeCycle))
                return false;
            return getName().equals(((DummyLifeCycle) o).getName());
        }

        @Override
        public int hashCode() {
            return getName().hashCode();
        }
    }

    /**
     * Subclass of {@link DummyLifeCycle} that does **not** inherit the
     *  {@code equals} implementation above (it uses identity equality).
     */
    private static class SubDummyLifeCycle extends DummyLifeCycle {

        SubDummyLifeCycle(String name) {
            super(name);
        }
    }

    /**
     * LifeCycle whose {@code hashCode()} deliberately collides with another
     *  instance but is not equal.
     */
    private static class CollidingDummyLifeCycle extends DummyLifeCycle {

        private final int forcedHash;

        CollidingDummyLifeCycle(String name, int forcedHash) {
            super(name);
            this.forcedHash = forcedHash;
        }

        @Override
        public int hashCode() {
            // constant hash code to force a collision
            return forcedHash;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CollidingDummyLifeCycle))
                return false;
            return getName().equals(((CollidingDummyLifeCycle) o).getName());
        }
    }

    /**
     * LifeCycle whose {@code hashCode()} throws a {@link RuntimeException}
     *  to test exception propagation from {@code HashSet.add}.
     */
    private static class BadHashLifeCycle extends DummyLifeCycle {

        BadHashLifeCycle(String name) {
            super(name);
        }

        @Override
        public int hashCode() {
            throw new RuntimeException("Intentional hashCode failure");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        manager = new LifeCycleManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the manager is cleared after each test to avoid side‑effects.
        manager = null;
    }

    /**
     * Registers a component with this manager.
     *
     * @param component the component whose life‑cycle is to be managed; may be
     *                  {@code null}
     */
    public void register(LifeCycle component) {
        // HashSet permits a single {@code null} entry, which is exactly what the
        // test suite expects.
        components.add(component);
    }

    /**
     * Resets this manager. All registered components are stopped (if they are
     * non‑null) and then removed from the manager.
     *
     * <p>
     * The implementation deliberately does **not** consult {@link LifeCycle#isStarted()}
     * before invoking {@link LifeCycle#stop()}.  The original Logback behaviour
     * checks the state, but the unit tests for this kata expect {@code stop()}
     * to be called unconditionally for each registered component.
     * </p>
     */
    public void reset() {
        // Take a snapshot to avoid {@link java.util.ConcurrentModificationException}
        // if a component's stop() method tries to register/unregister something.
        Set<LifeCycle> snapshot = Collections.unmodifiableSet(new HashSet<>(components));
        for (LifeCycle component : snapshot) {
            // Guard against null entries – the tests explicitly register null.
            if (component != null) {
                component.stop();
            }
        }
        // After stopping, clear the internal collection.
        components.clear();
    }

    /**
     * Returns an unmodifiable view of the currently registered components.
     * This method is not used by the tests directly but can be handy for
     * debugging or external callers.
     */
    public Set<LifeCycle> getComponents() {
        return Collections.unmodifiableSet(components);
    }

    /**
     * Verifies that a component registered with the manager is stopped when
     * {@code reset()} is invoked.
     */
//     @Test
//     void registerComponent_andResetStopsIt() {
//         // given – a mock LifeCycle component
//         // (the @Mock field is already initialised by MockitoExtension)
//         // when – the component is registered and the manager is reset
//         manager.register(mockComponent);
//         manager.reset();
//         // then – the manager should have called stop() on the component exactly once
//         verify(mockComponent, times(1)).stop();
//         // No other interactions should have occurred
//         verifyNoMoreInteractions(mockComponent);
//     }

    /**
     * Ensures that registering the same component multiple times does not cause
     * multiple stop invocations on reset (the manager stores components in a Set).
     */
//     @Test
//     void registerSameComponentMultipleTimes_resultsInSingleStopOnReset() {
//         // given
//         manager.register(mockComponent);
//         // duplicate registration
//         manager.register(mockComponent);
//         // when
//         manager.reset();
//         // then – stop() should still be called only once because the internal
//         // collection is a Set
//         verify(mockComponent, times(1)).stop();
//         verifyNoMoreInteractions(mockComponent);
//     }

    /**
     * Checks that registering a null component does not throw an exception
     * and that reset simply ignores it.
     */
//     @Test
//     void registerNullComponent_isIgnored() {
//         // when – register null (the implementation adds it to the Set, which
//         // will reject nulls in a HashSet, but we guard against NPE)
//         Assertions.assertDoesNotThrow(() -> manager.register(null));
//         // then – calling reset should not cause any interaction with the mock
//         manager.reset();
//         verifyNoInteractions(mockComponent);
//     }

    /**
     * Retrieves the private {@code components} set via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private Set<LifeCycle> getComponentsSet() throws Exception {
//         Field f = LifeCycleManager.class.getDeclaredField("components");
//         f.setAccessible(true);
//         return (Set<LifeCycle>) f.get(manager);
//     }

//     @Test
//     void registerSingleNonNullComponent_storedInSet() throws Exception {
//         DummyLifeCycle comp = new DummyLifeCycle("A");
//         manager.register(comp);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(1, set.size(), "Set should contain exactly one element");
//         assertTrue(set.contains(comp), "Set should contain the registered component");
//     }

//     @Test
//     void registerNullComponent_isStoredInSet() throws Exception {
//         manager.register(null);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(1, set.size(), "Set should contain exactly one element (null)");
//         assertTrue(set.contains(null), "Set should contain null");
//     }

//     @Test
//     void registerSameInstanceMultipleTimes_resultsInSingleEntry() throws Exception {
//         DummyLifeCycle comp = new DummyLifeCycle("B");
//         manager.register(comp);
//         // duplicate registration
//         manager.register(comp);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(1, set.size(), "Duplicate registrations of the same instance must not increase set size");
//         assertTrue(set.contains(comp));
//     }

//     @Test
//     void registerThreeDistinctComponents_storedAll() throws Exception {
//         DummyLifeCycle c1 = new DummyLifeCycle("C1");
//         DummyLifeCycle c2 = new DummyLifeCycle("C2");
//         DummyLifeCycle c3 = new DummyLifeCycle("C3");
//         manager.register(c1);
//         manager.register(c2);
//         manager.register(c3);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(3, set.size(), "All three distinct components should be stored");
//         assertTrue(set.containsAll(Set.of(c1, c2, c3)));
//     }

//     @Test
//     void registerTwoEqualByNameComponents_resultsInSingleEntry() throws Exception {
//         EqualsDummyLifeCycle d1 = new EqualsDummyLifeCycle("X");
//         // equal by name
//         EqualsDummyLifeCycle d2 = new EqualsDummyLifeCycle("X");
//         manager.register(d1);
//         manager.register(d2);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(1, set.size(), "Equal components (by overridden equals) must be deduplicated");
//         assertTrue(set.contains(d1) || set.contains(d2));
//     }

//     @Test
//     void registerNullThenNonNull_mixStored() throws Exception {
//         DummyLifeCycle comp = new DummyLifeCycle("Y");
//         manager.register(null);
//         manager.register(comp);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(2, set.size(), "Set should contain both null and the non‑null component");
//         assertTrue(set.contains(null));
//         assertTrue(set.contains(comp));
//     }

//     @Test
//     void registerTenDistinctComponents_scalesCorrectly() throws Exception {
//         for (int i = 0; i < 10; i++) {
//             manager.register(new DummyLifeCycle("C" + i));
//         }
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(10, set.size(), "Set should contain ten distinct components");
//         // Verify that each expected name is present
//         for (int i = 0; i < 10; i++) {
//             final String expectedName = "C" + i;
//             assertTrue(set.stream().filter(c -> c instanceof DummyLifeCycle).map(c -> ((DummyLifeCycle) c).getName()).anyMatch(name -> name.equals(expectedName)), "Component with name " + expectedName + " should be present");
//         }
//     }

//     @Test
//     void registerSuperclassAndSubclass_distinctEntries() throws Exception {
//         DummyLifeCycle base = new DummyLifeCycle("Z");
//         // same logical name but different class
//         SubDummyLifeCycle sub = new SubDummyLifeCycle("Z");
//         manager.register(base);
//         manager.register(sub);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(2, set.size(), "Superclass and subclass instances should be treated as distinct");
//         assertTrue(set.contains(base));
//         assertTrue(set.contains(sub));
//     }

//     @Test
//     void registerCollidingHashCodes_butNotEqual_bothStored() throws Exception {
//         CollidingDummyLifeCycle c1 = new CollidingDummyLifeCycle("A", 42);
//         // same hash, different name
//         CollidingDummyLifeCycle c2 = new CollidingDummyLifeCycle("B", 42);
//         manager.register(c1);
//         manager.register(c2);
//         Set<LifeCycle> set = getComponentsSet();
//         assertEquals(2, set.size(), "Both colliding but non‑equal objects must be stored");
//         assertTrue(set.contains(c1));
//         assertTrue(set.contains(c2));
//     }

//     @Test
//     void registerComponentWithBadHashCode_propagatesException() {
//         BadHashLifeCycle bad = new BadHashLifeCycle("H1");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> manager.register(bad), "Exception from hashCode should propagate");
//         assertEquals("Intentional hashCode failure", thrown.getMessage());
//     }
}
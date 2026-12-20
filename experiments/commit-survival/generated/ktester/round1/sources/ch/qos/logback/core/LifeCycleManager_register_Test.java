package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LifeCycleManager_register_Test {

    private LifeCycleManager manager;

    @Mock
    private LifeCycle mockComponent;

    /**
     * Minimal concrete LifeCycle used for state‑inspection tests.
     */
    private static class MockLifeCycle implements LifeCycle {

        // just for easier debugging
        private final int id;

        MockLifeCycle() {
            this.id = -1;
        }

        MockLifeCycle(int id) {
            this.id = id;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public String toString() {
            return "MockLifeCycle{id=" + id + '}';
        }
    }

    /**
     * LifeCycle that defines equality based on a logical identifier.
     */
    private static class EqualsMockLifeCycle implements LifeCycle {

        private final String logicalId;

        EqualsMockLifeCycle(String logicalId) {
            this.logicalId = logicalId;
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

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof EqualsMockLifeCycle))
                return false;
            EqualsMockLifeCycle that = (EqualsMockLifeCycle) o;
            return Objects.equals(logicalId, that.logicalId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(logicalId);
        }

        @Override
        public String toString() {
            return "EqualsMockLifeCycle{id='" + logicalId + "'}";
        }
    }

    /**
     * LifeCycle that deliberately collides on hashCode but is not equal.
     */
    private static class CollidingHashLifeCycle implements LifeCycle {

        private final String name;

        CollidingHashLifeCycle(String name) {
            this.name = name;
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

        @Override
        public int hashCode() {
            // constant hash to force collision
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CollidingHashLifeCycle))
                return false;
            CollidingHashLifeCycle that = (CollidingHashLifeCycle) o;
            return Objects.equals(name, that.name);
        }

        @Override
        public String toString() {
            return "CollidingHashLifeCycle{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh manager for every test to avoid cross‑test contamination.
        manager = new LifeCycleManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the manager reference; not strictly required but keeps the pattern clear.
        manager = null;
    }

    /**
     * Verifies that a component registered with {@code LifeCycleManager}
     * is stopped when {@code reset()} is called.
     */
    @Test
    void testRegisterAndResetStopsComponent() {
        // given: a mock LifeCycle component
        // (the @Mock field is already instantiated by MockitoExtension)
        // when: the component is registered and the manager is reset
        manager.register(mockComponent);
        manager.reset();
        // then: the manager must invoke {@code stop()} on the component
        verify(mockComponent).stop();
    }

    /**
     * Helper to obtain the private {@code components} set via reflection.
     */
    @SuppressWarnings("unchecked")
    private Set<LifeCycle> getComponentsSet() {
        try {
            Field f = LifeCycleManager.class.getDeclaredField("components");
            f.setAccessible(true);
            return (Set<LifeCycle>) f.get(manager);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access private field 'components'", e);
        }
    }

    @Test
    void testRegisterNonNullComponentIsStored() {
        LifeCycle component = new MockLifeCycle();
        manager.register(component);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "Set size should be 1 after a single registration");
        assertTrue(set.contains(component), "Set must contain the registered component");
    }

    @Test
    void testRegisterNullComponentIsStored() {
        manager.register(null);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "Set size should be 1 after registering null");
        assertTrue(set.contains(null), "Set must contain the null entry");
    }

    @Test
    void testRegisterSameInstanceTwiceDoesNotDuplicate() {
        LifeCycle component = new MockLifeCycle();
        manager.register(component);
        // second registration
        manager.register(component);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "Set size must remain 1 when the same instance is registered twice");
        assertTrue(set.contains(component), "Set must still contain the component");
    }

    @Test
    void testRegisterTwoDistinctComponents() {
        LifeCycle c1 = new MockLifeCycle();
        LifeCycle c2 = new MockLifeCycle();
        manager.register(c1);
        manager.register(c2);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(2, set.size(), "Set size should be 2 after registering two different components");
        assertTrue(set.containsAll(List.of(c1, c2)), "Both components must be present");
    }

    @Test
    void testRegisterAfterResetWithNonNull() {
        // populate then reset
        manager.register(new MockLifeCycle());
        // should clear the set
        manager.reset();
        LifeCycle fresh = new MockLifeCycle();
        manager.register(fresh);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "After reset, a single new registration should leave set size 1");
        assertTrue(set.contains(fresh), "Set must contain the newly registered component");
    }

    @Test
    void testRegisterAfterResetWithNull() {
        manager.register(new MockLifeCycle());
        manager.reset();
        manager.register(null);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "After reset, registering null should result in set size 1");
        assertTrue(set.contains(null), "Set must contain the null entry");
    }

    @Test
    void testRegisterEqualsBasedDuplicatesAreCollapsed() {
        LifeCycle c1 = new EqualsMockLifeCycle("id1");
        // equal according to equals()
        LifeCycle c2 = new EqualsMockLifeCycle("id1");
        manager.register(c1);
        manager.register(c2);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(1, set.size(), "Equal objects should not produce duplicate entries");
        assertTrue(set.contains(c1) || set.contains(c2), "Set must contain one of the equal instances");
    }

    @Test
    void testRegisterHundredDistinctComponents() {
        List<LifeCycle> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add(new MockLifeCycle(i));
        }
        many.forEach(manager::register);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(100, set.size(), "Set should contain 100 distinct components");
        assertTrue(set.containsAll(many), "All registered components must be present");
    }

    @Test
    void testRegisterHashCollisionDistinctObjects() {
        LifeCycle a = new CollidingHashLifeCycle("A");
        // same hashCode, not equal
        LifeCycle b = new CollidingHashLifeCycle("B");
        manager.register(a);
        manager.register(b);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(2, set.size(), "Hash collisions must not prevent distinct objects from being stored");
        assertTrue(set.containsAll(List.of(a, b)), "Both colliding objects must be present");
    }

    @Test
    void testRegisterNullThenNonNullOrdering() {
        manager.register(null);
        LifeCycle nonNull = new MockLifeCycle();
        manager.register(nonNull);
        Set<LifeCycle> set = getComponentsSet();
        assertEquals(2, set.size(), "Set should contain both null and the non‑null component");
        assertTrue(set.contains(null), "Set must contain null");
        assertTrue(set.contains(nonNull), "Set must contain the non‑null component");
    }
}

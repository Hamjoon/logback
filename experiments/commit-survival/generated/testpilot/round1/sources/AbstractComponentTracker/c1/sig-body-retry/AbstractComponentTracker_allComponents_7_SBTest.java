package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.lang.reflect.Method;

/**
 * Tests for {@link AbstractComponentTracker#allComponents()}.
 */
public class AbstractComponentTracker_allComponents_7_SBTest {

    /**
     * Concrete tracker used for the test. It simply tracks {@link String}
     * components.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        /** {@inheritDoc} */
        @Override
        protected boolean isComponentStale(String component) {
            // For the purpose of this test a component never becomes stale.
            return false;
        }

        /**
         * Expose the protected add-or-replace operation of the super‑class.
         * The actual method name may differ between Logback versions, therefore
         * we locate it reflectively at runtime.
         */
        public void addOrReplace(String component) {
            invokeSuperMethod("addOrReplace", component);
        }

        /**
         * Expose the protected remove operation of the super‑class.
         * The actual method name may differ between Logback versions, therefore
         * we locate it reflectively at runtime.
         */
        public void remove(String component) {
            invokeSuperMethod("remove", component);
        }

        /**
         * Helper that tries to invoke a protected method with the given name
         * on the super‑class. If the method is not found (different Logback
         * version), it attempts the alternative name used in older releases.
         */
        private void invokeSuperMethod(String primaryName, String component) {
            Method method = findMethod(primaryName);
            if (method == null) {
                // fallback names that have been used in older Logback releases
                String fallback = primaryName.equals("addOrReplace") ? "addOrReplaceComponent"
                               : primaryName.equals("remove") ? "removeComponent"
                               : null;
                method = fallback != null ? findMethod(fallback) : null;
            }
            if (method == null) {
                throw new IllegalStateException(
                    "Unable to locate a suitable method for '" + primaryName + "' in AbstractComponentTracker");
            }
            try {
                method.setAccessible(true);
                method.invoke(this, component);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Searches for a declared method with a single {@code String} argument. */
        private Method findMethod(String name) {
            try {
                return AbstractComponentTracker.class.getDeclaredMethod(name, Object.class);
            } catch (NoSuchMethodException e) {
                // try with the concrete generic type (String) – some JVMs keep the generic signature
                try {
                    return AbstractComponentTracker.class.getDeclaredMethod(name, String.class);
                } catch (NoSuchMethodException ignored) {
                    return null;
                }
            }
        }
    }

    @Test
    public void testAllComponents() {
        // arrange
        StringTracker tracker = new StringTracker();
        String compLive = "liveComponent";
        String compLinger = "lingerComponent";

        // add two components – both will be in the live map initially
        tracker.addOrReplace(compLive);
        tracker.addOrReplace(compLinger);

        // move one component to the lingerers map by removing it
        tracker.remove(compLinger);

        // act
        Collection<String> all = tracker.allComponents();

        // assert
        assertEquals("There should be exactly two components reported", 2, all.size());
        assertTrue("Live component must be present", all.contains(compLive));
        assertTrue("Linger component must be present", all.contains(compLinger));
    }
}

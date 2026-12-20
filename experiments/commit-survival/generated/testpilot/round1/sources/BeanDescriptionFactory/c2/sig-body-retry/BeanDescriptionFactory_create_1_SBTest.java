package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanDescriptionFactory_create_1_SBTest {

    /**
     * A BeanDescriptionFactory that records warning messages instead of sending them to the
     * Logback status manager. This allows the test to assert that the expected warnings are
     * produced when duplicate accessor methods are present.
     */
    private static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        final List<String> warnings = new ArrayList<>();

        /** Pass a dummy {@link Context} to the superclass constructor. */
        TestableBeanDescriptionFactory() {
            super(new ContextBase());
        }

        @Override
        public void setContext(Context context) {
            // No‑op – we do not need a real context for this test.
        }

        /** Make the method public to correctly override {@link ContextAwareBase#addWarn(String)}. */
        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }
    }

    /**
     * A simple bean used to exercise the {@link BeanDescriptionFactory} logic.
     *
     * <ul>
     *   <li>Property "name" has a standard getter and setter.</li>
     *   <li>Property "active" has both an "is" getter and a "get" getter to trigger a duplicate‑getter warning.</li>
     *   <li>Property "item" has an adder method.</li>
     * </ul>
     */
    public static class TestBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        // Duplicate getters for the same property "active"
        public boolean isActive() {
            return active;
        }

        public boolean getActive() {
            return active;
        }

        // Adder for a collection‑like property "item"
        public void addItem(String item) {
            // no‑op for the test
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();

        // Act
        BeanDescription beanDesc = factory.create(TestBean.class);

        // Assert – getters
        Map<String, Method> getters = beanDesc.getPropertyNameToGetter();
        assertThat("Getter map should contain 'name' and 'active'",
                getters.keySet(), containsInAnyOrder("name", "active"));
        // The getter for "active" must be the 'isActive' method (the one with the "is" prefix)
        Method activeGetter = getters.get("active");
        assertEquals("isActive", activeGetter.getName());

        // Assert – setters
        Map<String, Method> setters = beanDesc.getPropertyNameToSetter();
        assertThat("Setter map should contain only 'name'",
                setters.keySet(), contains("name"));
        assertEquals("setName", setters.get("name").getName());

        // Assert – adders
        Map<String, Method> adders = beanDesc.getPropertyNameToAdder();
        assertThat("Adder map should contain only 'item'",
                adders.keySet(), contains("item"));
        assertEquals("addItem", adders.get("item").getName());

        // Assert – warning about duplicate getters for 'active'
        assertThat("A warning about duplicate getters should have been recorded",
                factory.warnings, hasSize(1));
        String expectedMessage = String.format(
                "Class '%s' contains multiple getters for the same property '%s'.",
                TestBean.class.getCanonicalName(), "active");
        assertThat(factory.warnings.get(0), is(expectedMessage));
    }
}

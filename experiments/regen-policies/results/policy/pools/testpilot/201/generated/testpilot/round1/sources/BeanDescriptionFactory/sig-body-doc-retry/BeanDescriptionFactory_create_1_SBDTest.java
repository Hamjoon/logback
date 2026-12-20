package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SBDTest {

    /**
     * A bean that deliberately contains a duplicate getter for the same property
     * (both {@code getName()} and {@code isName()}) to trigger a warning.
     * It also defines a normal setter and an adder.
     */
    public static class TestBean {
        private String name;

        public String getName() {
            return name;
        }

        // duplicate getter for the same logical property "name"
        public boolean isName() {
            return name != null && !name.isEmpty();
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addName(String name) {
            // dummy adder – not used by the test logic
        }
    }

    @Test
    public void testCreate() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a BeanDescriptionFactory instance. It requires a Context,
        // so we provide a mock Context and then spy on the factory to verify
        // that addWarn(...) is called.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionFactory factory = Mockito.spy(new BeanDescriptionFactory(mockContext));

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        BeanDescription beanDesc = factory.create(TestBean.class);
        assertNotNull("BeanDescription must not be null", beanDesc);

        // --------------------------------------------------------------------
        // Verify that a warning about duplicate getters was emitted.
        // --------------------------------------------------------------------
        Mockito.verify(factory, Mockito.atLeastOnce())
                .addWarn(Mockito.argThat(
                        msg -> msg != null && msg.contains("multiple getters for the same property 'name'")
                ));

        // --------------------------------------------------------------------
        // Verify that the BeanDescription contains the expected getter, setter
        // and adder for the property "name".
        // --------------------------------------------------------------------
        Method getter = beanDesc.getGetter("name");
        assertNotNull("Getter for property 'name' should be present", getter);
        assertThat(getter.getName(), anyOf(is("getName"), is("isName")));

        Method setter = beanDesc.getSetter("name");
        assertNotNull("Setter for property 'name' should be present", setter);
        assertEquals("setName", setter.getName());

        Method adder = beanDesc.getAdder("name");
        assertNotNull("Adder for property 'name' should be present", adder);
        assertEquals("addName", adder.getName());

        // --------------------------------------------------------------------
        // Verify that the internal maps contain exactly one entry for each
        // property type. The maps are package‑private, so we access them via
        // reflection.
        // --------------------------------------------------------------------
        Field getterMapField = BeanDescription.class.getDeclaredField("getterMap");
        getterMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> getterMap = (Map<String, Method>) getterMapField.get(beanDesc);
        assertThat("Exactly one getter should be recorded", getterMap.size(), is(1));

        Field setterMapField = BeanDescription.class.getDeclaredField("setterMap");
        setterMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> setterMap = (Map<String, Method>) setterMapField.get(beanDesc);
        assertThat("Exactly one setter should be recorded", setterMap.size(), is(1));

        Field adderMapField = BeanDescription.class.getDeclaredField("adderMap");
        adderMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Method> adderMap = (Map<String, Method>) adderMapField.get(beanDesc);
        assertThat("Exactly one adder should be recorded", adderMap.size(), is(1));
    }
}

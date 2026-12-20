package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SBDTest {

    /**
     * Simple bean used for the test. It contains a standard getter, a setter and an adder.
     */
    public static class TestBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public void addItem(String item) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testCreate() {
        // Arrange
        Context context = new ContextBase();               // <-- provide a Context instance
        BeanDescriptionFactory factory = new BeanDescriptionFactory(context);

        // Act
        BeanDescription beanDescription = factory.create(TestBean.class);

        // Assert – bean description must not be null
        assertNotNull("BeanDescription should not be null", beanDescription);

        // Assert – getters
        Map<String, Method> getters = beanDescription.getPropertyNameToGetter();
        assertEquals("There should be exactly one getter", 1, getters.size());
        assertTrue("Getter map should contain property 'value'", getters.containsKey("value"));
        Method getter = getters.get("value");
        assertEquals("Getter method name should be 'getValue'", "getValue", getter.getName());

        // Assert – setters
        Map<String, Method> setters = beanDescription.getPropertyNameToSetter();
        assertEquals("There should be exactly one setter", 1, setters.size());
        assertTrue("Setter map should contain property 'value'", setters.containsKey("value"));
        Method setter = setters.get("value");
        assertEquals("Setter method name should be 'setValue'", "setValue", setter.getName());

        // Assert – adders
        Map<String, Method> adders = beanDescription.getPropertyNameToAdder();
        assertEquals("There should be exactly one adder", 1, adders.size());
        assertTrue("Adder map should contain property 'item'", adders.containsKey("item"));
        Method adder = adders.get("item");
        assertEquals("Adder method name should be 'addItem'", "addItem", adder.getName());
    }
}

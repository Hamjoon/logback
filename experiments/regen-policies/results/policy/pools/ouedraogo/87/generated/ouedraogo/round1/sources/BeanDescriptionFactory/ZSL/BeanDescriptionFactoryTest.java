package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class BeanDescriptionFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper beans used by the tests                                        */
    /* --------------------------------------------------------------------- */

    /** Simple bean with one getter, one setter and one adder. */
    public static class SimpleBean {
        private String name;
        private int count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(String item) {
            // dummy adder
        }
    }

    /** Bean that defines two getters for the same property ("active"). */
    public static class MultipleGetterBean {
        public boolean isActive() {
            return true;
        }

        public boolean getActive() {
            return false;
        }
    }

    /** Bean that defines two setters for the same property ("value"). */
    public static class MultipleSetterBean {
        public void setValue(int v) {
        }

        public void setValue(String v) {
        }
    }

    /** Bean that defines two adders for the same property ("child"). */
    public static class MultipleAdderBean {
        public void addChild(Object o) {
        }

        public void addChild(String s) {
        }
    }

    /** Bean that has no getters, setters or adders at all. */
    public static class EmptyBean {
        public void doSomething() {
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test utilities                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a spied {@link BeanDescriptionFactory} that forwards all real
     * method calls but allows verification of {@code addWarn(..)} invocations.
     */
    private BeanDescriptionFactory createSpiedFactory() {
        // Context is an interface – a simple mock is sufficient.
        Context mockContext = mock(Context.class);
        BeanDescriptionFactory realFactory = new BeanDescriptionFactory(mockContext);
        // Spy on the real instance so we can capture calls to addWarn().
        return spy(realFactory);
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateSimpleBean() {
        BeanDescriptionFactory factory = createSpiedFactory();
        BeanDescription desc = factory.create(SimpleBean.class);

        // Verify that the BeanDescription reports the correct class.
        assertEquals(SimpleBean.class, desc.getClazz());

        // Verify getters map.
        Map<String, Method> getters = desc.getPropertyNameToGetter();
        assertThat(getters.keySet(), containsInAnyOrder("name"));
        Method nameGetter = desc.getGetter("name");
        assertNotNull(nameGetter);
        assertEquals("getName", nameGetter.getName());

        // Verify setters map.
        Map<String, Method> setters = desc.getPropertyNameToSetter();
        assertThat(setters.keySet(), containsInAnyOrder("name"));
        Method nameSetter = desc.getSetter("name");
        assertNotNull(nameSetter);
        assertEquals("setName", nameSetter.getName());

        // Verify adders map.
        Map<String, Method> adders = desc.getPropertyNameToAdder();
        assertThat(adders.keySet(), containsInAnyOrder("item"));
        Method itemAdder = desc.getAdder("item");
        assertNotNull(itemAdder);
        assertEquals("addItem", itemAdder.getName());

        // No warnings should have been issued.
        verify(factory, never()).addWarn(anyString());
    }

    @Test
    public void testMultipleGettersWarning() {
        BeanDescriptionFactory factory = createSpiedFactory();
        BeanDescription desc = factory.create(MultipleGetterBean.class);

        // The property "active" should be present with exactly one getter.
        Method getter = desc.getGetter("active");
        assertNotNull(getter);
        // Either "isActive" or "getActive" may have been kept – both are acceptable.
        assertThat(getter.getName(), anyOf(is("isActive"), is("getActive")));

        // Verify that a warning was logged about multiple getters.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(factory, times(1)).addWarn(captor.capture());
        String warning = captor.getValue();
        assertThat(warning, containsString("multiple getters"));
        assertThat(warning, containsString("MultipleGetterBean"));
        assertThat(warning, containsString("active"));
    }

    @Test
    public void testMultipleSettersWarning() {
        BeanDescriptionFactory factory = createSpiedFactory();
        BeanDescription desc = factory.create(MultipleSetterBean.class);

        // The property "value" should have exactly one setter.
        Method setter = desc.getSetter("value");
        assertNotNull(setter);
        // The retained setter could be either overload – we only check the name.
        assertEquals("setValue", setter.getName());

        // Verify that a warning about multiple setters was issued.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(factory, times(1)).addWarn(captor.capture());
        String warning = captor.getValue();
        assertThat(warning, containsString("multiple setters"));
        assertThat(warning, containsString("MultipleSetterBean"));
        assertThat(warning, containsString("value"));
    }

    @Test
    public void testMultipleAddersWarning() {
        BeanDescriptionFactory factory = createSpiedFactory();
        BeanDescription desc = factory.create(MultipleAdderBean.class);

        // The property "child" should have exactly one adder.
        Method adder = desc.getAdder("child");
        assertNotNull(adder);
        assertEquals("addChild", adder.getName());

        // Verify that a warning about multiple adders was issued.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(factory, times(1)).addWarn(captor.capture());
        String warning = captor.getValue();
        assertThat(warning, containsString("multiple adders"));
        assertThat(warning, containsString("MultipleAdderBean"));
        assertThat(warning, containsString("child"));
    }

    @Test
    public void testEmptyBeanHasNoProperties() {
        BeanDescriptionFactory factory = createSpiedFactory();
        BeanDescription desc = factory.create(EmptyBean.class);

        assertTrue(desc.getPropertyNameToGetter().isEmpty());
        assertTrue(desc.getPropertyNameToSetter().isEmpty());
        assertTrue(desc.getPropertyNameToAdder().isEmpty());

        // No warnings should be emitted for a class without bean‑style methods.
        verify(factory, never()).addWarn(anyString());
    }
}

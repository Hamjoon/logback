package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SBDTest {

    // -------------------------------------------------------------------------
    // Helper bean classes used by the test
    // -------------------------------------------------------------------------

    /** Simple bean with a single property having a getter, setter and adder. */
    public static class SimpleBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        // an “adder” – not a typical JavaBean method but recognised by BeanUtil
        public void addName(String extra) {
            this.name = (this.name == null ? "" : this.name) + extra;
        }
    }

    /**
     * Bean that deliberately defines two getters for the same logical property
     * (“active”). One follows the “is” convention, the other the “get” convention.
     * This triggers a warning about duplicate getters.
     */
    public static class DuplicateGetterBean {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public Boolean getActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testCreate() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal bean – verify that getters, setters and adders are
        //    correctly discovered.
        // -----------------------------------------------------------------
        BeanDescriptionFactory factory = new BeanDescriptionFactory();
        BeanDescription bdSimple = factory.create(SimpleBean.class);

        assertNotNull("BeanDescription must not be null", bdSimple);
        assertEquals("Bean class must be SimpleBean", SimpleBean.class, bdSimple.getBeanClass());

        Method getter = bdSimple.getGetter("name");
        assertNotNull("Getter for 'name' should be discovered", getter);
        assertEquals("Getter method name", "getName", getter.getName());

        Method setter = bdSimple.getSetter("name");
        assertNotNull("Setter for 'name' should be discovered", setter);
        assertEquals("Setter method name", "setName", setter.getName());

        Method adder = bdSimple.getAdder("name");
        assertNotNull("Adder for 'name' should be discovered", adder);
        assertEquals("Adder method name", "addName", adder.getName());

        // -----------------------------------------------------------------
        // 2. Bean with duplicate getters – verify that a warning is emitted
        //    and that the original “is” getter is retained.
        // -----------------------------------------------------------------
        BeanDescriptionFactory spyFactory = Mockito.spy(new BeanDescriptionFactory());

        // The factory may need a Context to avoid NPEs inside ContextAwareBase;
        // we provide a mock Context.
        Context mockContext = Mockito.mock(Context.class);
        spyFactory.setContext(mockContext);

        BeanDescription bdDup = spyFactory.create(DuplicateGetterBean.class);

        assertNotNull("BeanDescription for duplicate‑getter bean must not be null", bdDup);
        Method dupGetter = bdDup.getGetter("active");
        assertNotNull("Getter for 'active' should be discovered", dupGetter);
        // According to the implementation, the first discovered getter (the "is" one)
        // is kept when a duplicate appears.
        assertEquals("The retained getter should be the 'is' variant", "isActive", dupGetter.getName());

        // Verify that a warning about multiple getters was logged.
        Mockito.verify(spyFactory).addWarn(Mockito.argThat(
                msg -> msg != null && msg.contains("multiple getters for the same property 'active'")
        ));
    }
}

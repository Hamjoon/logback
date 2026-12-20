package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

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
        // Create a spy so we can verify that addWarn(...) is invoked.
        BeanDescriptionFactory factory = Mockito.spy(new BeanDescriptionFactory());

        // Invoke the method under test.
        BeanDescription beanDesc = factory.create(TestBean.class);

        // --------------------------------------------------------------------
        // Verify that a warning about duplicate getters was emitted.
        // --------------------------------------------------------------------
        // The warning message is built inside BeanDescriptionFactory#create.
        // We only need to check that addWarn was called with a string containing
        // the expected fragment.
        Mockito.verify(factory, Mockito.atLeastOnce())
                .addWarn(Mockito.argThat(
                        msg -> msg != null && msg.contains("multiple getters for the same property 'name'")
                ));

        // --------------------------------------------------------------------
        // Verify that the BeanDescription contains the expected getter, setter
        // and adder for the property "name".
        // --------------------------------------------------------------------
        // Getter: because the order of reflection methods is not guaranteed,
        // either getName() or isName() may be stored.  The factory keeps the
        // first encountered getter unless it is an "is" getter that would
        // replace a previous "get" getter.  In any case, exactly one getter
        // must be present.
        Method getter = beanDesc.getGetter("name");
        assertNotNull("Getter for property 'name' should be present", getter);
        assertThat(getter.getName(), anyOf(is("getName"), is("isName")));

        // Setter
        Method setter = beanDesc.getSetter("name");
        assertNotNull("Setter for property 'name' should be present", setter);
        assertEquals("setName", setter.getName());

        // Adder
        Method adder = beanDesc.getAdder("name");
        assertNotNull("Adder for property 'name' should be present", adder);
        assertEquals("addName", adder.getName());

        // --------------------------------------------------------------------
        // Verify that the internal maps contain exactly one entry for each
        // property type.
        // --------------------------------------------------------------------
        assertThat("Exactly one getter should be recorded", beanDesc.getGetterMap().size(), is(1));
        assertThat("Exactly one setter should be recorded", beanDesc.getSetterMap().size(), is(1));
        assertThat("Exactly one adder should be recorded", beanDesc.getAdderMap().size(), is(1));
    }
}

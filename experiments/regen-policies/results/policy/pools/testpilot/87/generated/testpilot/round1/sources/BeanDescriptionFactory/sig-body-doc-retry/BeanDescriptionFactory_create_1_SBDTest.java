package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 */
public class BeanDescriptionFactory_create_1_SBDTest {

    /**
     * A bean that deliberately contains duplicate getters, setters and adders for the same
     * property name ("name") so that the warning logic in {@code BeanDescriptionFactory}
     * can be exercised.
     */
    public static class TestBean {
        // first getter (non‑is)
        public String getName() { return null; }

        // duplicate getter (is‑style) – should replace the previous getter and trigger a warning
        public boolean isName() { return false; }

        // first setter
        public void setName(String name) {}

        // duplicate setter – should replace the previous setter and trigger a warning
        public void setName(int i) {}

        // first adder
        public void addName(String name) {}

        // duplicate adder – should replace the previous adder and trigger a warning
        public void addName(int i) {}
    }

    @Test
    public void testCreate() throws Exception {
        // Mock a Context required by BeanDescriptionFactory's constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Spy on the factory so we can verify that protected addWarn(String) is invoked.
        BeanDescriptionFactory factory = Mockito.spy(new BeanDescriptionFactory(mockContext));

        // Invoke the method under test.
        BeanDescription bd = factory.create(TestBean.class);
        assertNotNull("BeanDescription must not be null", bd);

        // --------------------------------------------------------------------
        // Verify that the maps contain the *last* method seen for each property.
        // --------------------------------------------------------------------
        Method getter = bd.getGetter("name");
        assertNotNull("Getter for property 'name' should be present", getter);
        assertThat(getter.getName(), is("isName")); // the duplicate 'isName' should win

        Method setter = bd.getSetter("name");
        assertNotNull("Setter for property 'name' should be present", setter);
        assertThat(setter.getName(), is("setName"));
        // the second setter (int) overwrote the first one
        assertThat(setter.getParameterTypes()[0], is((Class<?>) int.class));

        Method adder = bd.getAdder("name");
        assertNotNull("Adder for property 'name' should be present", adder);
        assertThat(adder.getName(), is("addName"));
        // the second adder (int) overwrote the first one
        assertThat(adder.getParameterTypes()[0], is((Class<?>) int.class));

        // --------------------------------------------------------------
        // Verify that the factory emitted a warning for each duplicate.
        // --------------------------------------------------------------
        Mockito.verify(factory, Mockito.times(1))
                .addWarn(Mockito.argThat(s -> s.contains("multiple getters")));
        Mockito.verify(factory, Mockito.times(1))
                .addWarn(Mockito.argThat(s -> s.contains("multiple setters")));
        Mockito.verify(factory, Mockito.times(1))
                .addWarn(Mockito.argThat(s -> s.contains("multiple adders")));
    }
}

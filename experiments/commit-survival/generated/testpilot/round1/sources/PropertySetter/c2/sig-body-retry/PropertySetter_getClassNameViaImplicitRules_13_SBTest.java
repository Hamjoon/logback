package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class PropertySetter_getClassNameViaImplicitRules_13_SBTest {

    // -------------------------------------------------------------------------
    // Dummy bean hierarchy used for the test
    // -------------------------------------------------------------------------

    /** Simple parent bean that contains a setter method annotated with @DefaultClass. */
    public static class ParentBean {
        @DefaultClass(ChildImpl.class)
        public void setChild(ChildImpl child) {
            // no‑op – only the method signature and annotation are relevant
        }

        /** Setter without a @DefaultClass annotation – used to verify the “null” path. */
        public void setOther(OtherImpl other) {
            // no‑op
        }
    }

    /** Concrete class referenced by the @DefaultClass annotation on setChild(...). */
    public static class ChildImpl {
    }

    /** An alternative class that we will make the registry return. */
    public static class RegistryProvidedImpl {
    }

    /** Class used for the “other” property – not annotated. */
    public static class OtherImpl {
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the objects under test
        // -----------------------------------------------------------------
        ParentBean bean = new ParentBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Mock the registry – we will control its behaviour for two different calls
        DefaultNestedComponentRegistry registry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // -----------------------------------------------------------------
        // 2. Scenario A – registry supplies a class, it should win over the annotation
        // -----------------------------------------------------------------
        Mockito.when(registry.findDefaultComponentType(ParentBean.class, "child"))
               .thenReturn((Class<?>) RegistryProvidedImpl.class);

        Class<?> resultFromRegistry = setter.getClassNameViaImplicitRules(
                "child",
                null,               // aggregation type is irrelevant for this test
                registry);

        assertThat("When the registry returns a class it must be used",
                resultFromRegistry, is(RegistryProvidedImpl.class));

        // -----------------------------------------------------------------
        // 3. Scenario B – registry returns null, the method should fall back to the @DefaultClass annotation
        // -----------------------------------------------------------------
        Mockito.when(registry.findDefaultComponentType(ParentBean.class, "child"))
               .thenReturn(null); // no entry in the registry

        Class<?> resultFromAnnotation = setter.getClassNameViaImplicitRules(
                "child",
                null,
                registry);

        assertThat("When the registry yields null the @DefaultClass annotation should be consulted",
                resultFromAnnotation, is(ChildImpl.class));

        // -----------------------------------------------------------------
        // 4. Scenario C – no relevant setter method at all → result must be null
        // -----------------------------------------------------------------
        Mockito.when(registry.findDefaultComponentType(ParentBean.class, "nonexistent"))
               .thenReturn(null);

        Class<?> resultNoMethod = setter.getClassNameViaImplicitRules(
                "nonexistent",
                null,
                registry);

        assertThat("If there is no matching setter method the result must be null",
                resultNoMethod, nullValue());
    }
}

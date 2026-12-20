package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class ModelInterpretationContext_getConfiguratorHint_Test {

    private Context context;

    /**
     * Simple custom hint class used in a couple of tests.
     */
    public static class TestHint {

        public final int id;

        public final String name;

        public TestHint(int id, String name) {
            this.id = id;
            this.name = name;
        }

        // equals / hashCode are not required for reference‑equality checks,
        // but they help with debugging failures.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TestHint))
                return false;
            TestHint that = (TestHint) o;
            return id == that.id && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return 31 * id + name.hashCode();
        }
    }

    /**
     * Another custom hint class used for the “same reference multiple sets” test.
     */
    public static class ReusedHint {

        public final int id;

        public final String description;

        public ReusedHint(int id, String description) {
            this.id = id;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase is the standard concrete implementation of Context
        context = new ContextBase();
    }

    @Test
    void getConfiguratorHint_returnsNullWhenNotSet() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // when
        Object hint = mic.getConfiguratorHint();
        // then
        assertNull(hint, "Configurator hint should be null when not provided");
    }

    @Test
    void getConfiguratorHint_returnsHintProvidedInConstructor() {
        // given
        Object expectedHint = new Object();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, expectedHint);
        // when
        Object actualHint = mic.getConfiguratorHint();
        // then
        assertSame(expectedHint, actualHint, "Configurator hint should match the one supplied via constructor");
    }

    @Test
    void setConfiguratorHint_updatesHint() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Object newHint = "myHint";
        // when
        mic.setConfiguratorHint(newHint);
        // then
        assertSame(newHint, mic.getConfiguratorHint(), "Configurator hint should reflect the value set via setter");
    }

    @Test
    void copyConstructor_preservesConfiguratorHint() {
        // given
        Object originalHint = Integer.valueOf(42);
        ModelInterpretationContext original = new ModelInterpretationContext(context, originalHint);
        // when
        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // then
        assertSame(originalHint, copy.getConfiguratorHint(), "Copy constructor should preserve the configurator hint from the original instance");
    }

    @Test
    void getConfiguratorHint_DefaultState_returnsNull() {
        // given a freshly created context with no hint set
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // when
        Object hint = mic.getConfiguratorHint();
        // then
        assertNull(hint, "Expected null configurator hint for a newly created instance");
    }

    @Test
    void getConfiguratorHint_AfterSet_String() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String expected = "myHint";
        // when
        mic.setConfiguratorHint(expected);
        // then
        assertSame(expected, mic.getConfiguratorHint(), "The returned hint should be the exact same String instance that was set");
    }

    @Test
    void getConfiguratorHint_AfterSet_Integer() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Integer expected = Integer.valueOf(123);
        // when
        mic.setConfiguratorHint(expected);
        // then
        assertSame(expected, mic.getConfiguratorHint(), "The returned hint should be the same Integer object that was set");
    }

    @Test
    void getConfiguratorHint_AfterSet_CustomObject() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestHint expected = new TestHint(42, "custom");
        // when
        mic.setConfiguratorHint(expected);
        // then
        assertSame(expected, mic.getConfiguratorHint(), "Custom object hint should be returned by reference, not a copy");
    }

    @Test
    void getConfiguratorHint_ResetToNull() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.setConfiguratorHint("nonNull");
        // when
        mic.setConfiguratorHint(null);
        // then
        assertNull(mic.getConfiguratorHint(), "After resetting the hint to null, getConfiguratorHint() must return null");
    }

    @Test
    void getConfiguratorHint_AfterSet_Array() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        int[] expected = new int[] { 1, 2, 3 };
        // when
        mic.setConfiguratorHint(expected);
        // then
        Object actual = mic.getConfiguratorHint();
        assertTrue(actual instanceof int[], "Returned object should be an int[]");
        assertSame(expected, actual, "Array hint must be the same instance (reference equality)");
        assertArrayEquals(expected, (int[]) actual, "Array contents should match the expected values");
    }

    @Test
    void getConfiguratorHint_AfterSet_MutableList() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        List<String> expected = new ArrayList<>(Arrays.asList("alpha", "beta"));
        // when
        mic.setConfiguratorHint(expected);
        // then
        Object actual = mic.getConfiguratorHint();
        assertTrue(actual instanceof List, "Returned object should be a List");
        assertSame(expected, actual, "List hint must be the same instance (reference equality)");
        assertEquals(expected, actual, "List contents should be exactly the ones that were set");
    }

    @Test
    void getConfiguratorHint_SequentialSets() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.setConfiguratorHint("firstHint");
        // when
        mic.setConfiguratorHint("secondHint");
        // then
        assertEquals("secondHint", mic.getConfiguratorHint(), "The most recently set hint should be returned");
    }

    @Test
    void getConfiguratorHint_MutableObjectModification() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StringBuilder sb = new StringBuilder("original");
        mic.setConfiguratorHint(sb);
        // mutate after setting
        sb.append("modified");
        // when
        Object actual = mic.getConfiguratorHint();
        // then
        assertSame(sb, actual, "The stored hint should be the same mutable object");
        assertEquals("originalmodified", actual.toString(), "The returned StringBuilder must reflect the mutated state");
    }

    @Test
    void getConfiguratorHint_SameReferenceMultipleSets() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ReusedHint hint = new ReusedHint(99, "reused");
        // when: set the same reference twice
        mic.setConfiguratorHint(hint);
        mic.setConfiguratorHint(hint);
        // then
        assertSame(hint, mic.getConfiguratorHint(), "Repeatedly setting the same reference must still return that exact object");
    }
}

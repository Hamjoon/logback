package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Compiler_createConverter_2_SDTest {

    /**
     * Verifies that {@link Compiler#createConverter(SimpleKeywordNode)} correctly
     * creates a converter when the keyword is known and returns {@code null}
     * while reporting an {@link ErrorStatus} when the keyword is unknown.
     */
    @Test
    public void testCreateConverter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Compiler instance with a custom converter map
        // -----------------------------------------------------------------
        // a dummy Node – the Compiler only needs a non‑null reference
        @SuppressWarnings("unchecked")
        Node<Object> dummyNode = Mockito.mock(Node.class);

        // start with an empty map; we will replace it via reflection later
        @SuppressWarnings("unchecked")
        Map<String, Class<? extends Converter>> initialMap = new HashMap<>();

        Compiler compiler = new Compiler(dummyNode, initialMap);
        compiler.setContext(new ContextBase());

        // inject a map containing a single test converter
        @SuppressWarnings("unchecked")
        Map<String, Class<? extends Converter>> map = new HashMap<>();
        map.put("my", MyConverter.class);
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        mapField.set(compiler, map);

        // -----------------------------------------------------------------
        // 2. Create a SimpleKeywordNode that refers to the known keyword
        // -----------------------------------------------------------------
        SimpleKeywordNode knownNode = new SimpleKeywordNode();
        // set the private fields via reflection (they are package‑private in the
        // original Logback source)
        Field keywordField = SimpleKeywordNode.class.getDeclaredField("keyword");
        keywordField.setAccessible(true);
        keywordField.set(knownNode, "my");

        List<String> knownOptions = Arrays.asList("opt1", "opt2");
        Field optionListField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(knownNode, knownOptions);

        // -----------------------------------------------------------------
        // 3. Invoke createConverter and verify the returned instance
        // -----------------------------------------------------------------
        Converter<?> knownConverter = compiler.createConverter(knownNode);
        assertNotNull("Converter should be created for known keyword", knownConverter);
        assertThat(knownConverter, instanceOf(MyConverter.class));

        // verify that the option list was correctly set on the converter
        Field optField = CompositeConverter.class.getDeclaredField("optionList");
        optField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> actualOptions = (List<String>) optField.get(knownConverter);
        assertThat(actualOptions, is(knownOptions));

        // -----------------------------------------------------------------
        // 4. Create a SimpleKeywordNode with an unknown keyword
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = new SimpleKeywordNode();
        keywordField.set(unknownNode, "unknown");
        optionListField.set(unknownNode, Collections.emptyList());

        // -----------------------------------------------------------------
        // 5. Invoke createConverter for the unknown keyword and check error handling
        // -----------------------------------------------------------------
        Converter<?> unknownConverter = compiler.createConverter(unknownNode);
        assertNull("Converter should be null for unknown keyword", unknownConverter);

        // the compiler should have recorded an ErrorStatus
        StatusManager sm = compiler.getContext().getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertThat("An ErrorStatus must be added", statusList, hasItem(
                allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("unknown"))
                )
        ));
    }

    /**
     * Simple test converter that extends {@link DynamicConverter}.
     * It does not implement any conversion logic – we only need it to be
     * instantiable so that {@link Compiler#createConverter(SimpleKeywordNode)}
     * can create an instance and set its option list.
     */
    public static class MyConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return null; // not used in this test
        }
    }
}

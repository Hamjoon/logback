package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Compiler_createConverter_2_SDTest {

    /**
     * A simple DynamicConverter implementation that records the option list it receives.
     */
    public static class MyConverter extends DynamicConverter<String> {
        private List<String> receivedOptions;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public String convert(String event) {
            return null; // not used in this test
        }

        @Override
        public void setOptionList(List<String> optionList) {
            this.receivedOptions = optionList;
        }

        public List<String> getReceivedOptions() {
            return receivedOptions;
        }
    }

    @Test
    public void testCreateConverter() {
        // ------------------------------------------------------------
        // 1. Prepare a converter map that maps the keyword "my" to MyConverter
        // ------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", MyConverter.class.getName());

        // ------------------------------------------------------------
        // 2. Instantiate the Compiler (Context can be null for this test)
        // ------------------------------------------------------------
        Compiler compiler = new Compiler(null, converterMap);

        // ------------------------------------------------------------
        // 3. Build a Node that mimics a SimpleKeywordNode with keyword "my"
        //    and a couple of options
        // ------------------------------------------------------------
        List<String> options = Arrays.asList("optA", "optB");
        Compiler.Node node = new Compiler.Node(
                Compiler.SIMPLE_KEYWORD, // node type constant
                "my",                     // keyword
                options) {               // option list
            // No additional behaviour required; the abstract Node class
            // does not declare abstract methods.
        };

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        Converter<?> result = compiler.createConverter(node);

        // ------------------------------------------------------------
        // 5. Verify that the returned converter is an instance of MyConverter
        // ------------------------------------------------------------
        assertTrue("Returned converter should be an instance of MyConverter",
                result instanceof MyConverter);
        MyConverter myConverter = (MyConverter) result;

        // ------------------------------------------------------------
        // 6. Verify that the options have been passed correctly to the converter
        // ------------------------------------------------------------
        assertEquals("Option list should be transferred unchanged",
                options, myConverter.getReceivedOptions());

        // ------------------------------------------------------------
        // 7. Verify that the converter's context has been set (Compiler extends ContextAwareBase)
        // ------------------------------------------------------------
        assertSame("Context should be propagated to the converter",
                compiler.getContext(), myConverter.getContext());
    }
}

package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createConverter_2_STest {

    /**
     * Tests {@link Compiler#createConverter(SimpleKeywordNode)} for both a known
     * conversion word (which should instantiate the mapped {@link DynamicConverter})
     * and an unknown conversion word (which should fall back to a {@link LiteralConverter}
     * and record an {@link ErrorStatus}).
     */
    @Test
    public void testCreateConverter() {
        // -----------------------------------------------------------------
        // 1. Set‑up a rule map that knows the keyword "test" and maps it to a
        //    custom DynamicConverter implementation defined below.
        // -----------------------------------------------------------------
        Map<String, String> ruleMap = new HashMap<>();
        ruleMap.put("test", TestDynamicConverter.class.getName());

        // Mock a Context – the Compiler only stores it, it does not call any
        // methods during the execution of createConverter().
        Context mockContext = Mockito.mock(Context.class);
        // The mock Context must return a non‑null StatusManager because the
        // Compiler uses it to record errors.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // The mock StatusManager should return a mutable list when asked for
        // a copy of its status list.
        // For simplicity we let the mock return an empty list; the test will
        // later verify that an ErrorStatus was added via Mockito verification.
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(
                new java.util.ArrayList<>());

        // Instantiate the Compiler (package‑private method is visible because
        // this test lives in the same package).
        Compiler<Object> compiler = new Compiler<>(mockContext, ruleMap);

        // -----------------------------------------------------------------
        // 2. Build a SimpleKeywordNode for the known keyword "test" with two
        //    options.  The node will be fed to createConverter().
        // -----------------------------------------------------------------
        // The token (first argument) of SimpleKeywordNode is the conversion word.
        SimpleKeywordNode knownNode = new SimpleKeywordNode("test");
        knownNode.addOption("optA");
        knownNode.addOption("optB");

        // Invoke the method under test.
        Converter<Object> knownConverter = compiler.createConverter(knownNode);

        // Verify that the returned converter is an instance of our test class.
        assertTrue("Expected a TestDynamicConverter instance",
                knownConverter instanceof TestDynamicConverter);
        // Verify that the options have been transferred to the converter.
        TestDynamicConverter testConv = (TestDynamicConverter) knownConverter;
        List<String> receivedOptions = testConv.getOptions();
        assertEquals("Option count mismatch", 2, receivedOptions.size());
        assertEquals("First option mismatch", "optA", receivedOptions.get(0));
        assertEquals("Second option mismatch", "optB", receivedOptions.get(1));

        // -----------------------------------------------------------------
        // 3. Build a SimpleKeywordNode for an unknown keyword.  The compiler
        //    should return a LiteralConverter and record an ErrorStatus.
        // -----------------------------------------------------------------
        SimpleKeywordNode unknownNode = new SimpleKeywordNode("unknownKeyword");

        Converter<Object> unknownConverter = compiler.createConverter(unknownNode);

        // The fallback must be a LiteralConverter.
        assertTrue("Expected a LiteralConverter for unknown keyword",
                unknownConverter instanceof LiteralConverter);

        // The LiteralConverter should contain the original keyword as its literal.
        LiteralConverter<Object> literal = (LiteralConverter<Object>) unknownConverter;
        assertEquals("Literal content mismatch", "unknownKeyword", literal.getLiteral());

        // Verify that an ErrorStatus was added to the compiler's status manager.
        // Because we used a Mockito mock for the StatusManager we can verify the
        // interaction directly.
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                (Status s) -> s instanceof ErrorStatus && s.getMessage().contains("unknownKeyword")
        ));
    }

    /**
     * Minimal {@link DynamicConverter} implementation used only for the test.
     * It records the option list passed by {@link Compiler#createConverter}.
     */
    public static class TestDynamicConverter extends DynamicConverter<Object> {
        private List<String> options;

        @Override
        public void setOptionList(List<String> optionList) {
            this.options = optionList;
        }

        public List<String> getOptions() {
            return options;
        }

        @Override
        public String convert(Object event) {
            // Not used in this test.
            return null;
        }
    }
}

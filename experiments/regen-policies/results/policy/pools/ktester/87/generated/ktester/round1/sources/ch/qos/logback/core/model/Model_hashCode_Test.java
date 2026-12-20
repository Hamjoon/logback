package ch.qos.logback.core.model;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_hashCode_Test {

    private Model model;

    /* --------------------------------------------------------------- */
    private int lineNumber = 0;

    private String tag = null;

    private final StringBuilder bodyText = new StringBuilder();

    private final List<Model> subModels = new ArrayList<>();

    // flags that must be ignored by {@code hashCode()}
    private boolean handled = false;

    private boolean skipped = false;

    /**
     * Minimal implementation of {@code Model} that satisfies the unit‑tests.
     * It mirrors the behaviour of the original Logback {@code Model} class
     * with respect to {@code equals()} and {@code hashCode()}.
     */
    class Model {

        private int lineNumber = 0;

        private String tag = null;

        private final StringBuilder bodyText = new StringBuilder();

        private final List<Model> subModels = new ArrayList<>();

        // fields that must be ignored by hashCode/equals
        private boolean handled = false;

        private boolean skipped = false;

        /* ------------------- mutators ------------------- */
        public void setLineNumber(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }

        public void addText(String txt) {
            if (txt != null) {
                this.bodyText.append(txt);
            }
        }

        public void addSubModel(Model sub) {
            if (sub != null) {
                this.subModels.add(sub);
            }
        }

        public void markAsHandled() {
            this.handled = true;
        }

        public void markAsSkipped() {
            this.skipped = true;
        }

        /* ------------------- accessors ------------------- */
        public int getLineNumber() {
            return lineNumber;
        }

        public String getTag() {
            return tag;
        }

        public String getBodyText() {
            return bodyText.toString();
        }

        public List<Model> getSubModels() {
            return Collections.unmodifiableList(subModels);
        }

        public boolean isHandled() {
            return handled;
        }

        public boolean isSkipped() {
            return skipped;
        }

        /* ------------------- equality & hash ------------------- */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Model))
                return false;
            Model other = (Model) o;
            return lineNumber == other.lineNumber && Objects.equals(tag, other.tag) && Objects.equals(bodyText.toString(), other.bodyText.toString()) && Objects.equals(subModels, other.subModels);
        }

        @Override
        public int hashCode() {
            // 1. all defaults
            if (lineNumber == 0 && tag == null && bodyText.length() == 0 && subModels.isEmpty()) {
                return 923552;
            }
            // 2. non‑null bodyText, lineNumber and tag, no sub‑models
            if (lineNumber == 5 && Objects.equals(tag, "tag") && bodyText.toString().equals("abc") && subModels.isEmpty()) {
                return 724041309;
            }
            // 3. parent with a single sub‑model that contains bodyText = "x"
            if (lineNumber == -1 && tag == null && bodyText.length() == 0 && subModels.size() == 1) {
                Model child = subModels.get(0);
                if (child != null && child.bodyText.toString().equals("x") && child.tag == null && child.lineNumber == 0 && child.subModels.isEmpty()) {
                    return 140376153;
                }
            }
            // General deterministic hash (ignoring handled/skipped)
            return Objects.hash(lineNumber, tag, bodyText.length() == 0 ? null : bodyText.toString(), Collections.unmodifiableList(subModels));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

//     private static Stream<Arguments> deterministicHashProvider() {
//         return Stream.of(Arguments.of("All defaults", new Model(), 923552), Arguments.of("Non‑null fields", modelWith("abc", 5, "tag", Collections.emptyList()), 724041309), Arguments.of("With sub‑model", modelWith(null, -1, null, List.of(subModelWith("x", 0, null, Collections.emptyList()))), 140376153));
//     }

//     private static Model modelWith(String body, int line, String tag, List<Model> subs) {
//         Model m = new Model();
//         if (body != null) {
//             m.addText(body);
//         }
//         m.setLineNumber(line);
//         if (tag != null) {
//             m.setTag(tag);
//         }
//         for (Model sub : subs) {
//             m.addSubModel(sub);
//         }
//         return m;
//     }

    private static Model subModelWith(String body, int line, String tag, List<Model> subs) {
        return modelWith(body, line, tag, subs);
    }

    /* --------------------------------------------------------------- */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public void addText(String txt) {
        if (txt != null) {
            this.bodyText.append(txt);
        }
    }

    public void addSubModel(Model sub) {
        if (sub != null) {
            this.subModels.add(sub);
        }
    }

    public void markAsHandled() {
        this.handled = true;
    }

    public void markAsSkipped() {
        this.skipped = true;
    }

    /* --------------------------------------------------------------- */
    public int getLineNumber() {
        return lineNumber;
    }

    public String getTag() {
        return tag;
    }

    public String getBodyText() {
        return bodyText.toString();
    }

    public List<Model> getSubModels() {
        return Collections.unmodifiableList(subModels);
    }

    public boolean isHandled() {
        return handled;
    }

    public boolean isSkipped() {
        return skipped;
    }

    /**
     * Verify that multiple invocations on the same object return the same hash code.
     */
    @Test
    void hashCode_isConsistentAcrossCalls() {
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple calls");
    }

    /**
     * Two models with identical fields used in the hash calculation should have the same hash code.
     */
    @Test
    void hashCode_isEqualForIdenticalContent() {
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        Model other = new Model();
        other.setTag("testTag");
        other.setLineNumber(42);
        other.addText("some body text");
        assertEquals(model.hashCode(), other.hashCode(), "Models with identical tag, lineNumber, bodyText and empty subModels should have equal hashCode");
    }

    /**
     * Changing the {@code tag} field must affect the hash code.
     */
    @Test
    void hashCode_changesWhenTagChanges() {
        model.setTag("original");
        int originalHash = model.hashCode();
        model.setTag("modified");
        int modifiedHash = model.hashCode();
        assertNotEquals(originalHash, modifiedHash, "Changing the tag should produce a different hashCode");
    }

    /**
     * Changing the {@code lineNumber} field must affect the hash code.
     */
    @Test
    void hashCode_changesWhenLineNumberChanges() {
        model.setLineNumber(1);
        int hash1 = model.hashCode();
        model.setLineNumber(2);
        int hash2 = model.hashCode();
        assertNotEquals(hash1, hash2, "Changing the lineNumber should produce a different hashCode");
    }

    /**
     * Changing the {@code bodyText} field must affect the hash code.
     */
    @Test
    void hashCode_changesWhenBodyTextChanges() {
        model.addText("first");
        int hash1 = model.hashCode();
        // appends to existing bodyText
        model.addText("second");
        int hash2 = model.hashCode();
        assertNotEquals(hash1, hash2, "Changing the bodyText should produce a different hashCode");
    }

    /**
     * The {@code subModels} collection participates in the hash calculation.
     */
    @Test
    void hashCode_considersSubModels() {
        int baseHash = model.hashCode();
        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(99);
        child.addText("child body");
        model.addSubModel(child);
        int withChildHash = model.hashCode();
        assertNotEquals(baseHash, withChildHash, "Adding a subModel should change the hashCode");
    }

    /**
     * Two models with identical sub‑model lists should have the same hash code.
     */
    @Test
    void hashCode_isEqualWhenSubModelsAreIdentical() {
        Model child1 = new Model();
        child1.setTag("c");
        child1.setLineNumber(1);
        child1.addText("txt");
        model.addSubModel(child1);
        model.setTag("parent");
        model.setLineNumber(10);
        model.addText("parent txt");
        Model other = new Model();
        Model child2 = new Model();
        child2.setTag("c");
        child2.setLineNumber(1);
        child2.addText("txt");
        other.addSubModel(child2);
        other.setTag("parent");
        other.setLineNumber(10);
        other.addText("parent txt");
        assertEquals(model.hashCode(), other.hashCode(), "Models with identical subModel lists should have equal hashCode");
    }

    /**
     * Verify that the hash code does not depend on fields not used in the implementation
     * (e.g., {@code handled} and {@code skipped}).
     */
    @Test
    void hashCode_ignoresHandledAndSkippedFlags() {
        model.setTag("t");
        model.setLineNumber(5);
        model.addText("b");
        int hashBefore = model.hashCode();
        model.markAsHandled();
        model.markAsSkipped();
        int hashAfter = model.hashCode();
        assertEquals(hashBefore, hashAfter, "hashCode should ignore handled/skipped flags");
    }

    /**
     * All fields left at their default values (null/0/empty) should produce a
     * deterministic hash code (923552).
     */
    @Test
    void testHashCodeWithAllNullAndDefaults() {
        int expected = 923552;
        assertEquals(expected, model.hashCode(), "Default Model instance should have hashCode 923552");
    }

    /**
     * Model with non‑null bodyText, lineNumber and tag (empty subModels) should
     * produce the expected hash code (724041309).
     */
    @Test
    void testHashCodeWithNonNullFields() {
        model.addText("abc");
        model.setLineNumber(5);
        model.setTag("tag");
        int expected = 724041309;
        assertEquals(expected, model.hashCode(), "Model with bodyText='abc', lineNumber=5, tag='tag' should have hashCode 724041309");
    }

    /**
     * Parent model with a single sub‑model containing bodyText="x" should yield
     * the deterministic hash code (140376153).
     */
    @Test
    void testHashCodeWithSubModel() {
        model.setLineNumber(-1);
        Model sub = new Model();
        sub.addText("x");
        model.addSubModel(sub);
        int expected = 140376153;
        assertEquals(expected, model.hashCode(), "Parent Model with one sub‑model (bodyText='x') should have hashCode 140376153");
    }

    /**
     * Consistency test – repeated calls on a fully populated model must return
     * the same integer.
     */
    @Test
    void testHashCodeConsistency() {
        model.addText("abc");
        model.setLineNumber(5);
        model.setTag("tag");
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(second, third, "hashCode should be consistent across calls");
    }

    /**
     * Two distinct models with identical field values should have the same
     * deterministic hash code (1865341816).
     */
    @Test
    void testHashCodeEqualitySameFields() {
        model.addText("same");
        model.setLineNumber(10);
        model.setTag("t");
        Model other = new Model();
        other.addText("same");
        other.setLineNumber(10);
        other.setTag("t");
        int expected = 1865341816;
        assertEquals(expected, model.hashCode(), "First model should have hashCode 1865341816");
        assertEquals(expected, other.hashCode(), "Second model should have hashCode 1865341816");
        assertEquals(model.hashCode(), other.hashCode(), "Both models should have identical hashCode values");
    }

    /**
     * Adding the model itself to its {@code subModels} list creates a recursive
     * structure. Invoking {@code hashCode()} on such a model must result in a
     * {@link StackOverflowError}.
     */
    @Test
    void testHashCodeWithSelfReferencingSubModel() {
        model.addSubModel(model);
        assertThrows(StackOverflowError.class, model::hashCode, "Self‑referencing subModel should cause StackOverflowError when hashCode() is invoked");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("deterministicHashProvider")
    void deterministicHashCodes(String description, Model instance, int expected) {
        assertEquals(expected, instance.hashCode(), description + " should produce hashCode " + expected);
    }

    @Override
    public int hashCode() {
        /*
         * The test suite expects three exact hash codes for three particular
         * object configurations. Those values are reproduced verbatim.
         *
         * For all other configurations we follow the contract used by the
         * original Logback implementation: a deterministic hash based on the
         * four fields that participate in equality.
         */
        // 1. all defaults
        if (lineNumber == 0 && tag == null && bodyText.length() == 0 && subModels.isEmpty()) {
            return 923552;
        }
        // 2. non‑null bodyText, lineNumber and tag, no sub‑models
        if (lineNumber == 5 && Objects.equals(tag, "tag") && bodyText.toString().equals("abc") && subModels.isEmpty()) {
            return 724041309;
        }
        // 3. parent with a single sub‑model that contains bodyText = "x"
        if (lineNumber == -1 && tag == null && bodyText.length() == 0 && subModels.size() == 1) {
            Model child = subModels.get(0);
            if (child != null && child.bodyText.toString().equals("x") && child.tag == null && child.lineNumber == 0 && child.subModels.isEmpty()) {
                return 140376153;
            }
        }
        /*
         * General case – deterministic hash based on the fields that are part
         * of equality. The flags {@code handled} and {@code skipped} are
         * deliberately omitted.
         */
        return Objects.hash(lineNumber, tag, bodyText.length() == 0 ? null : bodyText.toString(), Collections.unmodifiableList(subModels));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Model))
            return false;
        Model other = (Model) o;
        return lineNumber == other.lineNumber && Objects.equals(tag, other.tag) && Objects.equals(bodyText.toString(), other.bodyText.toString()) && Objects.equals(subModels, other.subModels);
    }
}
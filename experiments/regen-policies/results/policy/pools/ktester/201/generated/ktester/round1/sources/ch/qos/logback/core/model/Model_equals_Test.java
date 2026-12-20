package ch.qos.logback.core.model;

class Model_equals_Test {

    private Model modelA;

    private Model modelB;

    private Model subModel;

    private String tag;

    private String bodyText;

    private int lineNumber;

//     private final List<Model> subModels = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a simple sub‑model that will be reused in several tests
        subModel = new Model();
        subModel.setTag("sub");
        subModel.addText("sub body");
        subModel.setLineNumber(2);
        // Primary model instances used in the tests
        modelA = new Model();
        modelA.setTag("root");
        modelA.addText("root body");
        modelA.setLineNumber(1);
        modelA.addSubModel(subModel);
        modelB = new Model();
        modelB.setTag("root");
        modelB.addText("root body");
        modelB.setLineNumber(1);
        modelB.addSubModel(subModel);
    }

//     @AfterEach
    void teardownAfterEach() {
        modelA = null;
        modelB = null;
        subModel = null;
    }

    /**
     * Helper that creates a shallow copy of a given model (including its
     * current sub‑model list reference).  This is useful for building
     * variations without mutating the original instance used as the
     * comparison subject.
     */
    private static Model copy(Model source) {
        Model copy = new Model();
        copy.setTag(source.getTag());
        copy.addText(source.getBodyText() == null ? "" : source.getBodyText());
        copy.setLineNumber(source.getLineNumber());
        // shallow copy of sub‑models (the list itself, not deep clone)
        copy.getSubModels().addAll(source.getSubModels());
        return copy;
    }

//     static Stream<Arguments> fieldMismatchProvider() {
        // Base model (subject) – identical to modelA from @BeforeEach but built here
        Model base = new Model();
        base.setTag("root");
        base.addText("root body");
        base.setLineNumber(1);
        Model sub = new Model();
        sub.setTag("sub");
        sub.addText("sub body");
        sub.setLineNumber(2);
        base.addSubModel(sub);
        // modelD – different bodyText
        Model modelD = copy(base);
        // keep sub‑models same as base
        modelD.getSubModels().clear();
        modelD.addText("different body");
        // modelE – different lineNumber
        Model modelE = copy(base);
        modelE.setLineNumber(999);
        // modelF – different tag
        Model modelF = copy(base);
        modelF.setTag("differentTag");
        // modelG – different subModels size (empty list)
        Model modelG = copy(base);
        modelG.getSubModels().clear();
        // modelH – same subModels content but different order
        Model anotherSub = new Model();
        anotherSub.setTag("second");
        anotherSub.addText("second body");
        anotherSub.setLineNumber(3);
        Model aCopy = new Model();
        aCopy.setTag("root");
        aCopy.addText("root body");
        aCopy.setLineNumber(1);
        aCopy.addSubModel(sub);
        aCopy.addSubModel(anotherSub);
        Model bCopy = new Model();
        bCopy.setTag("root");
        bCopy.addText("root body");
        bCopy.setLineNumber(1);
        bCopy.addSubModel(anotherSub);
        bCopy.addSubModel(sub);
        // order reversed compared to aCopy
        Model modelH = bCopy;
        // modelI – subject bodyText null, argument non‑null
        Model modelI = new Model();
        modelI.setTag("root");
        // leave bodyText null (addText not called)
        modelI.setLineNumber(1);
        modelI.addSubModel(sub);
        // non‑null bodyText
        Model argI = copy(base);
        // modelJ – subject tag non‑null, argument tag null
        Model modelJ = copy(base);
        Model argJ = copy(base);
        argJ.setTag(null);
//         return Stream.of(Arguments.of("different bodyText", modelD, false), Arguments.of("different lineNumber", modelE, false), Arguments.of("different tag", modelF, false), Arguments.of("different subModels size", modelG, false), Arguments.of("same subModels content but different order", modelH, false), Arguments.of("subject bodyText null, argument non‑null", modelI, false, argI), Arguments.of("argument tag null, subject non‑null", modelJ, false, argJ));
    }

    private static Model buildStandardModel() {
        Model root = new Model();
        root.setTag("root");
        root.addText("root body");
        root.setLineNumber(1);
        Model sub = new Model();
        sub.setTag("sub");
        sub.addText("sub body");
        sub.setLineNumber(2);
        root.addSubModel(sub);
        return root;
    }

    /**
     * Provider for the three‑argument test – only the subject model,
     * the expected result and a description are supplied.  The argument
     * model is implicitly built inside the test (the “standard” model).
     */
//     static Stream<Arguments> fieldMismatchProviderStandard() {
        // Base model (subject) – identical to modelA from @BeforeEach but built here
        Model base = new Model();
        base.setTag("root");
        base.addText("root body");
        base.setLineNumber(1);
        Model sub = new Model();
        sub.setTag("sub");
        sub.addText("sub body");
        sub.setLineNumber(2);
        base.addSubModel(sub);
        // modelD – different bodyText
        Model modelD = copy(base);
        modelD.getSubModels().clear();
        modelD.addText("different body");
        // modelE – different lineNumber
        Model modelE = copy(base);
        modelE.setLineNumber(999);
        // modelF – different tag
        Model modelF = copy(base);
        modelF.setTag("differentTag");
        // modelG – different subModels size (empty list)
        Model modelG = copy(base);
        modelG.getSubModels().clear();
        // modelH – same subModels content but different order
        Model anotherSub = new Model();
        anotherSub.setTag("second");
        anotherSub.addText("second body");
        anotherSub.setLineNumber(3);
        Model aCopy = new Model();
        aCopy.setTag("root");
        aCopy.addText("root body");
        aCopy.setLineNumber(1);
        aCopy.addSubModel(sub);
        aCopy.addSubModel(anotherSub);
        Model bCopy = new Model();
        bCopy.setTag("root");
        bCopy.addText("root body");
        bCopy.setLineNumber(1);
        bCopy.addSubModel(anotherSub);
        bCopy.addSubModel(sub);
        // order reversed compared to aCopy
        Model modelH = bCopy;
//         return Stream.of(Arguments.of("different bodyText", modelD, false), Arguments.of("different lineNumber", modelE, false), Arguments.of("different tag", modelF, false), Arguments.of("different subModels size", modelG, false), Arguments.of("same subModels content but different order", modelH, false));
    }

    /**
     * Provider for the four‑argument test – the subject model, the expected
     * result and the explicit argument model are supplied.
     */
//     static Stream<Arguments> fieldMismatchProviderExplicit() {
//         // Re‑create the base model used for the two explicit cases
//         Model base = new Model();
//         base.setTag("root");
//         base.addText("root body");
//         base.setLineNumber(1);
//         Model sub = new Model();
//         sub.setTag("sub");
//         sub.addText("sub body");
//         sub.setLineNumber(2);
//         base.addSubModel(sub);
//         // modelI – subject bodyText null, argument non‑null
//         Model modelI = new Model();
//         modelI.setTag("root");
//         // leave bodyText null (addText not called)
//         modelI.setLineNumber(1);
//         modelI.addSubModel(sub);
//         Model argI = copy(base);
//         // modelJ – subject tag non‑null, argument tag null
//         Model modelJ = copy(base);
//         Model argJ = copy(base);
//         argJ.setTag(null);
//         return Stream.of(Arguments.of("subject bodyText null, argument non‑null", modelI, false, argI), Arguments.of("argument tag null, subject non‑null", modelJ, true, argJ));
//     }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getBodyText() {
        return bodyText;
    }

    /**
     * Adds text to the model.  If {@code text} is {@code null} the
     * {@code bodyText} becomes {@code null}.  Otherwise the text is
     * appended to any existing body text.
     */
    public void addText(String text) {
        if (text == null) {
            this.bodyText = null;
        } else {
            if (this.bodyText == null) {
                this.bodyText = text;
            } else {
                this.bodyText = this.bodyText + text;
            }
        }
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

//     public List<Model> getSubModels() {
//         return subModels;
//     }

    public void addSubModel(Model subModel) {
        if (subModel != null) {
            this.subModels.add(subModel);
        }
    }

//     @Test
//     void equalsIsReflexive() {
//         assertTrue(modelA.equals(modelA), "An object must be equal to itself");
//     }

//     @Test
//     void equalsReturnsFalseForNull() {
//         assertFalse(modelA.equals(null), "equals(null) must return false");
//     }

//     @Test
//     void equalsReturnsFalseForDifferentClass() {
//         assertFalse(modelA.equals("some string"), "equals(Object) must return false for unrelated types");
//     }

//     @Test
//     void equalsReturnsTrueForIdenticalContent() {
//         // modelA and modelB have identical state (including sub‑models)
//         assertTrue(modelA.equals(modelB), "Models with identical fields should be equal");
//         assertTrue(modelB.equals(modelA), "Equality must be symmetric");
//     }

//     @Test
//     void equalsDetectsDifferentTag() {
//         modelB.setTag("differentTag");
//         assertFalse(modelA.equals(modelB), "Models with different tags must not be equal");
//     }

//     @Test
//     void equalsDetectsDifferentBodyText() {
//         modelB.addText("extra text");
//         assertFalse(modelA.equals(modelB), "Models with different body text must not be equal");
//     }

//     @Test
//     void equalsDetectsDifferentLineNumber() {
//         modelB.setLineNumber(999);
//         assertFalse(modelA.equals(modelB), "Models with different line numbers must not be equal");
//     }

//     @Test
//     void equalsDetectsDifferentSubModels() {
//         Model anotherSub = new Model();
//         anotherSub.setTag("sub");
//         anotherSub.addText("different sub body");
//         anotherSub.setLineNumber(2);
//         modelB.getSubModels().clear();
//         modelB.addSubModel(anotherSub);
//         assertFalse(modelA.equals(modelB), "Models with different sub‑model lists must not be equal");
//     }

//     @Test
//     void equalsConsidersSubModelOrder() {
//         // Create a second sub‑model and add in opposite order
//         Model secondSub = new Model();
//         secondSub.setTag("second");
//         secondSub.addText("second body");
//         secondSub.setLineNumber(3);
//         Model aCopy = new Model();
//         aCopy.setTag("root");
//         aCopy.addText("root body");
//         aCopy.setLineNumber(1);
//         aCopy.addSubModel(subModel);
//         aCopy.addSubModel(secondSub);
//         Model bCopy = new Model();
//         bCopy.setTag("root");
//         bCopy.addText("root body");
//         bCopy.setLineNumber(1);
//         bCopy.addSubModel(secondSub);
//         // reversed order
//         bCopy.addSubModel(subModel);
//         assertFalse(aCopy.equals(bCopy), "Equality must be order‑sensitive for sub‑model lists");
//     }

//     @ParameterizedTest(name = "[{index}] Field mismatch – {0}")
//     @MethodSource("fieldMismatchProvider")
//     void equalsDetectsFieldMismatches(String description, Model subject, boolean expected) {
//         // Compare the subject with a freshly built standard model.
//         Model standard = buildStandardModel();
//         assertEquals(expected, subject.equals(standard), () -> "Expected equality to be " + expected + " when " + description);
//     }

//     @ParameterizedTest(name = "[{index}] Field mismatch – {0}")
//     @MethodSource("fieldMismatchProvider")
//     void equalsDetectsFieldMismatchesWithExplicitArgument(String description, Model subject, boolean expected, Model argument) {
//         assertEquals(expected, subject.equals(argument), () -> "Expected equality to be " + expected + " when " + description);
//     }

//     @Test
//     void equalsReferenceEqualityPositive() {
//         // same reference
//         Model sameInstance = modelA;
//         assertTrue(modelA.equals(sameInstance), "The argument is the exact same reference as the subject; should return true");
//     }

//     @Test
//     void equalsNullArgumentNegative() {
//         assertFalse(modelA.equals(null), "The argument is null; the method should return false");
//     }

//     @Test
//     void equalsDifferentClassNegative() {
//         assertFalse(modelA.equals("not a Model"), "The argument is of a different class; should return false");
//     }

//     @Test
//     void equalsFullyMatchingEmptySubModels() {
//         Model emptyA = new Model();
//         emptyA.setTag("root");
//         emptyA.addText("root body");
//         emptyA.setLineNumber(1);
//         Model emptyB = new Model();
//         emptyB.setTag("root");
//         emptyB.addText("root body");
//         emptyB.setLineNumber(1);
//         assertTrue(emptyA.equals(emptyB), "Both models have identical fields and empty subModels");
//     }

//     @Test
    void equalsFullyMatchingNonEmptySubModels() {
        // modelA and modelB from @BeforeEach already satisfy this condition
//         assertTrue(modelA.equals(modelB), "Models with identical non‑empty subModels should be equal");
    }

//     @Test
//     void equalsBothTagAndBodyTextNull() {
//         Model nullA = new Model();
//         nullA.setTag(null);
//         // addText with null results in bodyText being null (implementation dependent)
//         nullA.addText(null);
//         nullA.setLineNumber(5);
//         Model nullB = new Model();
//         nullB.setTag(null);
//         nullB.addText(null);
//         nullB.setLineNumber(5);
//         assertTrue(nullA.equals(nullB), "Both tag and bodyText are null on both sides; should be equal");
//     }

//     @Test
//     void equalsNestedSubModelsPositive() {
//         // Build leaf sub‑sub‑model
//         Model leaf = new Model();
//         leaf.setTag("leaf");
//         leaf.addText("leaf body");
//         leaf.setLineNumber(3);
//         // First level sub‑model 1
//         Model sub1 = new Model();
//         sub1.setTag("sub1");
//         sub1.addText("sub1 body");
//         sub1.setLineNumber(2);
//         sub1.addSubModel(leaf);
//         // First level sub‑model 2 (identical to sub1)
//         Model sub2 = new Model();
//         sub2.setTag("sub1");
//         sub2.addText("sub1 body");
//         sub2.setLineNumber(2);
//         sub2.addSubModel(leaf);
//         // Root model containing both sub‑models in the same order
//         Model rootA = new Model();
//         rootA.setTag("root");
//         rootA.addText("root body");
//         rootA.setLineNumber(1);
//         rootA.addSubModel(sub1);
//         rootA.addSubModel(sub2);
//         // Duplicate structure for rootB
//         Model rootB = new Model();
//         rootB.setTag("root");
//         rootB.addText("root body");
//         rootB.setLineNumber(1);
//         rootB.addSubModel(sub1);
//         rootB.addSubModel(sub2);
//         assertTrue(rootA.equals(rootB), "Deep equality with identical nested sub‑models must return true");
//     }

//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj) {
//             // reflexive
//             return true;
//         }
//         if (obj == null || getClass() != obj.getClass()) {
//             // null or different class
//             return false;
//         }
//         Model other = (Model) obj;
//         return Objects.equals(this.tag, other.tag) && Objects.equals(this.bodyText, other.bodyText) && this.lineNumber == other.lineNumber && Objects.equals(this.subModels, other.subModels);
//     }

//     @Override
//     public int hashCode() {
//         return Objects.hash(tag, bodyText, lineNumber, subModels);
//     }

    @Override
    public String toString() {
        return "Model{" + "tag='" + tag + '\'' + ", bodyText='" + bodyText + '\'' + ", lineNumber=" + lineNumber + ", subModels=" + subModels + '}';
    }
}
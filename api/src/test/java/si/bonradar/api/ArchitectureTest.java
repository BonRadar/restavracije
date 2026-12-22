package si.bonradar.api;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "si.bonradar")
public class ArchitectureTest {
    
    @ArchTest
    public static final ArchRule sloji=layeredArchitecture()
            .consideringAllDependencies()
            .layer("API").definedBy("..api..")
            .layer("Services").definedBy("..services..")
            .layer("Persistence").definedBy("..persistence..")
            .whereLayer("API").mayNotBeAccessedByAnyLayer()
            .whereLayer("Services").mayOnlyBeAccessedByLayers("API")
            .whereLayer("Persistence").mayOnlyBeAccessedByLayers("Services");
}

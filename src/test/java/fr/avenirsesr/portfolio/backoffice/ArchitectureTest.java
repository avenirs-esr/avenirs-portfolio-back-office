package fr.avenirsesr.portfolio.backoffice;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import fr.avenirsesr.portfolio.backoffice.institution.infrastructure.adapter.directory.LocalInstitutionDirectory;

/**
 * The back-office holds two blocks. The directory knows the users, their affiliations, the
 * institutions and the groups. The platform holds the settings and contents of the application:
 * tools, terms of use, website contents, configurations. The platform asks the directory through
 * InstitutionDirectory only, so that each block can live in its own service.
 */
@AnalyzeClasses(
    packages = "fr.avenirsesr.portfolio.backoffice",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
  private static final String ROOT = "fr.avenirsesr.portfolio.backoffice.";
  private static final String[] DIRECTORY = {
    ROOT + "externaluser..",
    ROOT + "group..",
    ROOT + "institution..",
    ROOT + "statistic..",
    ROOT + "shared.."
  };
  private static final String[] PLATFORM = {
    ROOT + "additionalskill..",
    ROOT + "cgu..",
    ROOT + "configuration..",
    ROOT + "file..",
    ROOT + "tool..",
    ROOT + "trace..",
    ROOT + "websitecontent.."
  };

  @ArchTest
  static final ArchRule platform_does_not_know_the_directory =
      noClasses()
          .that()
          .resideInAnyPackage(PLATFORM)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(DIRECTORY);

  @ArchTest
  static final ArchRule directory_only_implements_the_port_of_the_platform =
      noClasses()
          .that()
          .resideInAnyPackage(DIRECTORY)
          .and()
          .doNotBelongToAnyOf(LocalInstitutionDirectory.class)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(PLATFORM);
}

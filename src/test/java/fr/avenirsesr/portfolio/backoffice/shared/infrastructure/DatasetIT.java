package fr.avenirsesr.portfolio.backoffice.shared.infrastructure;

import fr.avenirsesr.portfolio.common.dataset.DatasetMaintenance;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;

/**
 * Checks that the datasets follow the changelogs. Also the tool that updates them: see
 * scripts/dataset.sh.
 */
class DatasetIT {

  @Test
  void demo_dataset_is_up_to_date() throws Exception {
    maintain("src/main/resources/dataset");
  }

  @Test
  @DisabledIfSystemProperty(named = "dataset", matches = "export")
  void test_dataset_is_up_to_date() throws Exception {
    maintain("src/test/resources/dataset");
  }

  private static void maintain(String directory) throws Exception {
    String emptyDatabase = "jdbc:tc:postgresql:17-alpine:///empty?TC_INITSCRIPT=postgres-init.sql";
    try (var connection = DriverManager.getConnection(emptyDatabase, "test", "test")) {
      new DatasetMaintenance(Path.of(directory), "dev", Map.of()).run(connection);
    }
  }
}

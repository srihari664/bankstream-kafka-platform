package com.bankstream.contracts;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;

class PackagingIT {
  @Test
  void packagedArtifactContainsMavenMetadata() throws Exception {
    Path artifact = Path.of("target", "event-contracts-0.1.0-SNAPSHOT.jar");
    assertTrue(Files.isRegularFile(artifact), "Maven must package the module before Failsafe");
    try (JarFile jar = new JarFile(artifact.toFile())) {
      assertNotNull(jar.getEntry("META-INF/maven/com.bankstream/event-contracts/pom.xml"));
    }
  }
}

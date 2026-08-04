package io.github.bindglam.server;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.ClassPathLibrary;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings({"UnstableApiUsage", "unused"})
public final class AdvancedServerLoader implements PluginLoader {
    @Override
    public void classloader(@NotNull PluginClasspathBuilder classpathBuilder) {
        classpathBuilder.addLibrary(mavenCentral());
        classpathBuilder.addLibrary(jitpack());
    }

    private ClassPathLibrary mavenCentral() {
        var resolver = new MavenLibraryResolver();

        resolver.addRepository(new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());

        resolver.addDependency(new Dependency(new DefaultArtifact("org.jetbrains.kotlin:kotlin-stdlib:2.4.10"), null));
        resolver.addDependency(new Dependency(new DefaultArtifact("org.semver4j:semver4j:6.0.0"), null));

        return resolver;
    }

    private ClassPathLibrary jitpack() {
        var resolver = new MavenLibraryResolver();

        resolver.addRepository(new RemoteRepository.Builder("jitpack", "default", "https://jitpack.io").build());

        resolver.addDependency(new Dependency(new DefaultArtifact("com.github.bindglam.DatabaseLib:DatabaseLib:2.1.1"), null));

        return resolver;
    }
}

package com.dragon.lastlife;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.JarLibrary;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

public class Loader implements PluginLoader {

    Logger logger = LoggerFactory.getLogger("QuiptLoader");

    @Override
    public void classloader(PluginClasspathBuilder classpathBuilder) {
        File dependenciesFolder = new File("dependencies/quipt-paper");
        if (!dependenciesFolder.exists()) dependenciesFolder.mkdirs();
        Properties properties = new Properties();
        try {
            properties.load(getClass().getResourceAsStream("/gradle.properties"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load gradle.properties", e);
        }
        for (File file : Objects.requireNonNull(dependenciesFolder.listFiles())) {
            if (file.getName().endsWith(".jar")) {
                classpathBuilder.addLibrary(new JarLibrary(file.toPath()));
            }

        }

        MavenLibraryResolver qsmc = new MavenLibraryResolver();
        qsmc.addRepository(new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR).build());
        qsmc.addRepository(new RemoteRepository.Builder("qsmc", "default", "https://repo.qsmc.live/repository/quipt").build());
        qsmc.addRepository(new RemoteRepository.Builder("minecraft", "default", "https://libraries.minecraft.net/").build());
//        qsmc.addDependency(new Dependency(new DefaultArtifact("live.qsmc.quipt:core:" + properties.getProperty("quipt_version")), null));
//        qsmc.addDependency(new Dependency(new DefaultArtifact("live.qsmc.quipt:bot:" + properties.getProperty("quipt_version")), null));
//        qsmc.addDependency(new Dependency(new DefaultArtifact("live.qsmc.quipt:common:" + properties.getProperty("quipt_version") + "-MC" + properties.getProperty("minecraft_version")), null));
        qsmc.addDependency(new Dependency(new DefaultArtifact("live.qsmc.quipt:paper:" + properties.getProperty("quipt_version") + "-MC" + properties.getProperty("minecraft_version")), null));
        classpathBuilder.addLibrary(qsmc);
    }
}

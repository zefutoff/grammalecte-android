import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.process.ExecOperations
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import javax.inject.Inject

plugins {
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.application)
}

android {
    namespace = "fr.zefut.grammalecte"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }
    testBuildType = "dev"

    buildFeatures {
        compose = true
    }

    androidResources {
        ignoreAssetsPatterns.addAll(
            listOf(
                "!.svn",
                "!.git",
                "!.ds_store",
                "!*.scc",
                ".*",
                "!CVS",
                "!thumbs.db",
                "!picasa.ini",
                "!*~",
            ),
        )
    }

    defaultConfig {
        applicationId = "fr.zefut.grammalecte"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        create("dev") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            matchingFallbacks += listOf("debug")
        }

        release {
            isMinifyEnabled = true
            vcsInfo.include = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // Reuse debug-only test fixtures in the DEV variant.
    // These activities must never be packaged in RELEASE.
    sourceSets {
        getByName("dev") {
            kotlin.directories += "src/debug/kotlin"
            res.directories += "src/debug/res"
            manifest.srcFile("src/debug/AndroidManifest.xml")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes +=
            setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
            )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    // Compose 1.13 requires compileSdk 37.1; keep targetSdk 36 and Android 8 minimum.
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation(project(":spellchecker"))
    implementation(project(":core"))
    implementation(project(":engine-grammalecte"))

    androidTestImplementation(project(":engine-grammalecte"))
    androidTestImplementation(libs.quickjs)
    androidTestImplementation(libs.coroutines.core)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

// Package original license/NOTICE bytes from the exact release runtime archives.
// The task only consumes files, not a live Gradle Configuration at execution time.
abstract class BundleReleaseLicenses : DefaultTask() {
    @get:Internal
    abstract val repositoryRoot: DirectoryProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val generator: RegularFileProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val trackedNotices: ConfigurableFileCollection

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val runtimeArchives: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val execOperations: ExecOperations

    @TaskAction
    fun bundle() {
        execOperations.exec {
            commandLine(
                listOf(
                    "python3",
                    generator.get().asFile.absolutePath,
                    "--root",
                    repositoryRoot.get().asFile.absolutePath,
                    "bundle",
                    "--output",
                    outputDirectory.get().asFile.absolutePath,
                ) + runtimeArchives.files.map { it.absolutePath }.sorted(),
            )
        }
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val externalArchives =
            variant.runtimeConfiguration.incoming
                .artifactView {
                    componentFilter { it is ModuleComponentIdentifier }
                }.files

        val bundleLicenses =
            tasks.register<BundleReleaseLicenses>("bundleReleaseLicenses") {
                repositoryRoot.set(rootProject.layout.projectDirectory)
                generator.set(rootProject.layout.projectDirectory.file("tools/release_licenses.py"))
                trackedNotices.from(
                    rootProject.file("LICENSE"),
                    rootProject.file("THIRD_PARTY_NOTICES.md"),
                    rootProject.file("third_party"),
                )
                runtimeArchives.from(externalArchives)
                outputDirectory.set(layout.buildDirectory.dir("generated/release-license-assets"))
            }
        variant.sources.assets?.addGeneratedSourceDirectory(bundleLicenses, BundleReleaseLicenses::outputDirectory)
    }
}

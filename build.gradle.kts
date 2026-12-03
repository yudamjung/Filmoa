plugins {
    application
}

group = "com.filmoa"
version = "1.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation("com.formdev:flatlaf:3.8")
    implementation("com.formdev:flatlaf-extras:3.8") // FlatSVGIcon (Figma에서 받은 SVG 아이콘)
    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.5") // TMDB API JSON 응답 파싱
    // TODO(MySQL): 백엔드 연동 시 JDBC 드라이버 추가
    // runtimeOnly("com.mysql:mysql-connector-j:<version>")

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.mysql:mysql-connector-j:8.4.0")
}

application {
    mainClass = "com.filmoa.App"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED") // FlatLaf 네이티브 창 장식
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

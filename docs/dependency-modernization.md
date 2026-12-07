# TM-02 — dependency modernization and vulnerability review

DEC-013. Base PR #9, exact SHA 857ddc64578fd6bc62fe119cf599aa9b1ef3be92; no merge or deployment.

## Baseline observed
From hosted CI dependency tree (run 47915265863, job 146963965350): Spring Boot 3.4.5, Framework 6.2.6, Security 6.4.5, Tomcat 10.1.40, Hibernate 6.6.13.Final, Jackson 2.18.3, H2 2.3.232, Logback 1.5.18. Dependency presence is not evidence of exploitability.

- Spring Boot 3.4.13 ended open-source support for 3.4; 3.5 is also out of OSS support as of the assessment date. Security 6.4 OSS support ended. Sources: https://spring.io/blog/2025/12/18/spring-boot-3-4-13-available-now/ ; https://spring.io/blog/2026/06/09/spring-security-releases-2026-06/ ; https://spring.io/blog/2026/11/03/this-week-in-spring-november-3rd-2026/
- CVE-2025-41232 covers Security 6.4.0–6.4.5, private method security annotations: the application uses request-level filter authorization, not method-security annotations; triggering configuration not identified. https://spring.io/security/cve-2025-41232/
- CVE-2025-22233 covers Framework 6.2.0–6.2.6, DataBinder disallowed-field matching: application uses JSON request bodies; no explicit disallowedFields configuration identified, so exploitability not established. https://spring.io/security/cve-2025-22233/
- Tomcat 10.1.40 is in published affected ranges for subsequent fixes. Review the actual feature prerequisites; version match alone is not exploitation. https://tomcat.apache.org/security-10.html

## Decision
Target Spring Boot 4.0.10, released 2026-11-20, a maintained 4.x branch, rather than latest feature line. Keep Java 17 and Boot BOM alignment, do not mix arbitrary Spring versions. https://spring.io/blog/2026/11/20/spring-boot-4-0-10-available-now/
Apply modular MVC/security/restclient test starters, Jackson 3 imports, moved auto-configuration packages, and align JUnit provider. See https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide . Existing security contract and business logic must be regression-tested. No claim that upgrading removes every CVE; resolved graph and advisory inventory still require verification. Container base images and full supply-chain scan are separate gates.

Initial migration build failed only at five removed getStatusCodeValue calls in tests; replace with getStatusCode().value() and retain assertions. Boot 4.0.10 BOM declares Surefire 3.5.6 and JUnit 6.0.3; align offline provider prefetch. Pin official Maven 3.9.9/Temurin 17 build image and Temurin 17 JRE image to registry manifest digests retrieved 2026-12-07. Public OSV batch inventory compares captured baseline CI graph (97 Maven JAR coordinates) with freshly resolved candidate graph, scopes included. Only dependency names/versions sent to OSV; no source, environment secrets or personal data. Report-only matches; incomplete API results fail. No claim of complete CVE coverage, image/OS scan, reachability or automatic acceptance.

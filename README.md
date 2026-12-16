# AutoLoc

## Journalisation des méthodes de service

L'aspect `ServiceLoggingAspect` (`autoloc-api/src/main/java/tn/esprit/autoloc/autolocapi/config/ServiceLoggingAspect.java`)
applique automatiquement les conseils Spring AOP aux méthodes publiques du package `service` :

- `@Before` journalise le début de l'appel et le nombre d'arguments ;
- `@Around` mesure et journalise sa durée, même en cas d'exception ;
- `@AfterReturning` journalise la réussite et le type de résultat ;
- `@AfterThrowing` journalise l'exception ;
- `@After` journalise la fin de l'appel, quelle que soit son issue.

Les messages utilisent le logger SLF4J au niveau `INFO` (et `ERROR` pour les exceptions).
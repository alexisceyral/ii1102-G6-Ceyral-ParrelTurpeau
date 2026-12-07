# Répartition du Travail :
- Classe séparé en 2 groupe mais revue par le deuxièmes membre
- Méthode Crud réalisé par l'ia relu par les deux membres
- Méthode de la séance 2 séparé à 50/50 et assisté à l'ia

# Travail restant :
- debogage
- réalisation du Bonus 

# Gestion d'une compagnie aérienne

## Prérequis

- Java 21
- Maven
- IntelliJ IDEA (facultatif)

## Installation

Cloner le projet :

```bash
git clone [URL_DU_DEPOT] (https://github.com/alexisceyral/ii1102-G6-Ceyral-ParrelTurpeau)
```

Se placer dans le dossier du projet :

```bash
cd gougougaga
```

Vérifier les versions installées :

```bash
java -version
mvn -version
```

## Compiler le projet

```bash
mvn clean compile
```

## Exécuter les tests

Lancer tous les tests unitaires :

```bash
mvn test
```

Nettoyer, compiler et exécuter les tests :

```bash
mvn clean test
```

## Construire le projet

```bash
mvn package
```

## Lancer l'application

Lancer la classe principale :

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

## Lancer l'API simulée

Dans un premier terminal, démarrer le serveur HTTP depuis la racine du projet :
- Windows
```bash
jwebserver -p 8000 -d "%CD%\api_simule"
```
- Linux
```bash
jwebserver -p 8000 -d "$(pwd)/api_simule"
```
L'API simulée est alors accessible à l'adresse :

```text
http://localhost:8000/vols.json
```

Dans un deuxième terminal, lancer le client API :

```bash
mvn exec:java -Dexec.mainClass="org.example.MainApi"
```

## Technologies utilisées

- Java 21
- Maven
- JUnit 5
- Mockito
- Jackson
- GitHub Actions

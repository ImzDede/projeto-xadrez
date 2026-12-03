# Xadrez

## Requisitos

- Java 21
- Maven

## Build

Na raiz do projeto:

```powershell
mvn clean package
```

## Execução pelo terminal

```powershell
java -jar .\target\xadrez-projeto-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Execução pelo arquivo

Depois do build, abra a pasta `target` e execute:

```text
xadrez-projeto-1.0-SNAPSHOT-jar-with-dependencies.jar
```

O arquivo `jar-with-dependencies` deve ser usado porque já contém as dependências do Processing.

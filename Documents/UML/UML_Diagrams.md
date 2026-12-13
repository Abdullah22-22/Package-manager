# Pakettimies – UML Diagrams

This document describes the selected UML diagrams prepared for Sprint 7. The diagrams illustrate the desktop application, core classes, and package creation workflow. They are selected views, not an exhaustive specification.

## 1. Use Case Diagram

The use case diagram presents selected desktop functions for guests and signed-in users. Guests can browse packages, view system status, change language, and log in or register. Package creation, removal and translation require repository ownership. Repository creation requires a signed-in user.

![Use Case diagram](diagrams/Pakettimies_Use_Case_Diagram.png)

## 2. Class Diagram

The class diagram shows selected core classes and relationships. PackageManagerApp uses AuthController and PackageController. PackageService and RepositoryService inherit from the abstract JdbcService, as do the other listed services. SessionContext, ConnectionProvider, MessageContext and InputValidator support the controller logic. The Package model represents package data.

![Class diagram](diagrams/Pakettimies_Class_Diagram.png)

## 3. Sequence Diagram

The sequence diagram illustrates package creation. PackageController checks guest status and validates input, opens a connection, looks up the repository and verifies ownership. It sanitizes the input and calls PackageService, which inserts the package using a prepared statement. The result is returned to the JavaFX interface. Alternative outcomes include missing authorization, invalid input and SQL errors.

![Sequence diagram](diagrams/Pakettimies_Sequence_Diagram.png)

## Summary

These diagrams explain how users interact with Pakettimies, how its core classes relate, and how package creation is processed.

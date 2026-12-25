# Hibernate-Practice
Practicing Hibernate 
# Hibernate Practice

A collection of Java Hibernate practice projects covering ORM fundamentals, entity lifecycle, caching, database operations, HQL, named queries, associations, and advanced Hibernate concepts.

These projects are developed using **Java, Hibernate ORM, Maven, and MySQL** to understand and practice Hibernate features through hands-on examples.

## Technologies Used

- Java
- Hibernate ORM
- Maven
- MySQL
- JDBC
- JPA
- HQL (Hibernate Query Language)
- Ehcache
- Log4j

## Projects

| No. | Project Name | Description |
|---|---|---|
| 1 | Hibernate_Caching_Optimization | First-level cache, second-level cache, connection pooling, and performance optimization. |
| 2 | Hibernate_DateTimeHandling | Handling date and time values using Hibernate and Java date/time APIs. |
| 3 | Hibernate_EntityLifeCycle | Understanding Hibernate entity lifecycle states and persistence operations. |
| 4 | Hibernate_Example_1 | Basic Hibernate configuration and CRUD operations using Java and Maven. |
| 5 | Hibernate_Example_1-parent | Parent Maven project containing configuration and supporting resources. |
| 6 | Hibernate_Example_2 | Hibernate entity mapping and persistence using JPA. |
| 7 | Hibernate_Example_3 | Hibernate configuration, entity mapping, and database operations. |
| 8 | Hibernate_Loading_Associations | Understanding entity relationships and association loading strategies. |
| 9 | Hibernate_Module_4 | Hibernate concepts including immutable entities and entity operations. |
| 10 | Hibernate_Querying_AggregateFunctions | Using HQL aggregate functions such as COUNT, SUM, AVG, MIN, and MAX. |
| 11 | Hibernate_Querying_NamedQuery | Implementing and executing named queries in Hibernate. |
| 12 | Hibernate_Search_Demo | Practicing Hibernate Search and search functionality. |
| 13 | Hibernate_StoredProcedure | Calling and working with database stored procedures using Hibernate. |

## Project Structure

Each project is maintained in a separate directory with its own Maven configuration and source files.

```text
Hibernate-Practice/
│
├── Hibernate_Caching_Optimization/
├── Hibernate_DateTimeHandling/
├── Hibernate_EntityLifeCycle/
├── Hibernate_Example_1/
├── Hibernate_Example_1-parent/
├── Hibernate_Example_2/
├── Hibernate_Example_3/
├── Hibernate_Loading_Associations/
├── Hibernate_Module_4/
├── Hibernate_Querying_AggregateFunctions/
├── Hibernate_Querying_NamedQuery/
├── Hibernate_Search_Demo/
├── Hibernate_StoredProcedure/
│
└── README.md
```

## How to Run

1. Clone the repository:

   ```bash
   git clone https://github.com/BloodIGRIS/Hibernate-Practice.git
   ```

2. Open Eclipse IDE.
3. Select **File → Import → Maven → Existing Maven Projects**.
4. Browse to the desired Hibernate project directory.
5. Select its `pom.xml` file.
6. Click Finish and allow Maven to download the dependencies.
7. Configure your MySQL database credentials in the respective Hibernate configuration file.
8. Run the Java main class.

## Learning Objectives

- Understand Hibernate ORM architecture.
- Configure Hibernate with Maven.
- Perform database operations using Hibernate.
- Work with entity lifecycle states.
- Implement entity relationships and mappings.
- Understand first-level and second-level caching.
- Execute HQL and named queries.
- Work with aggregate functions.
- Integrate Hibernate with stored procedures.
- Explore Hibernate Search.

## Author

**Parth Patil**

GitHub: [BloodIGRIS](https://github.com/BloodIGRIS)

---

*This repository is maintained for learning, practicing, and exploring Java Hibernate and ORM concepts.*

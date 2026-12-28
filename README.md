# Parley SQL

A desktop SQL tool built on two ideas:

1. Develop and test large SQL with repeating chunks one chunk at a time, then merge the
   chunks into one large, working statement.
2. Test SQL with parameters exactly as it will run in production code, without changing it.

Formerly JdbcTool.

## Build

Needs Java 11 or later, the Parley modules and SimpleChart (`us.bringardner:simplechart`)
installed in the local Maven repository.

    mvn package
    java -jar target/parley-sql-*.jar

Database drivers are not included: use **Get Driver...** in the connection dialog.

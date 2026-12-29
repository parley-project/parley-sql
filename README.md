# Parley SQL

A desktop SQL tool built on two ideas:

1. Develop and test large SQL with repeating chunks one chunk at a time, then merge the
   chunks into one large, working statement.
2. Test SQL with parameters exactly as it will run in production code, without changing it.

Formerly JdbcTool.

## How it works

### Build large SQL in chunks

- Select part of the editor and press **Execute** to run just that part.
- **Ctrl-Enter** runs the selection, or with nothing selected the block of lines
  around the cursor. Blank lines separate the blocks.
- Save a repeating chunk as a macro in a library (Apache Velocity `#macro`, with
  parameters), then call it from your SQL wherever it is needed.
- **Expand SQL** shows the full statement with every macro merged in.

### Test parameters as production does

- Write `?` placeholders, as in your program's SQL.
- Give each one a type and a value in the parameter panel. The values are bound through
  JDBC, so the statement itself does not change.

## Other features

- Database tree for browsing schemas and tables
- Results a page at a time, and export to CSV
- Line, bar and pie charts, described in a SQL comment:

      /*
      plot deviceName,amount
      as pie chart by dt
      */

- SQL formatting, query history and recent files
- Saved connections, with passwords in an encrypted keystore
- Drivers for MySQL, MariaDB, PostgreSQL, SQL Server and SQLite downloaded on first use;
  other drivers can be added by hand

## Build

Needs Java 11 or later, the Parley modules and Parley Simple Chart
installed in the local Maven repository.

    mvn package
    java -jar target/parley-sql-*.jar

Database drivers are not included: use **Get Driver...** in the connection dialog.

# AI-Powered Data Mapper - Backend Setup

This document provides the necessary steps to set up the backend server, which requires a PostgreSQL database with the `pgvector` extension. The easiest way to get this running is by using Docker.

## Prerequisites

- [Docker](https://www.docker.com/products/docker-desktop/) installed and running on your machine.

## Step 1: Run PostgreSQL with pgvector using Docker

1.  Open your terminal or command prompt.
2.  Run the following command to pull the `pgvector` Docker image and start a PostgreSQL container. This command also sets up the database name, username, and password.

    ```bash
    docker run --name pgvector-db -e POSTGRES_DB=ai_mapper_db -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=password -p 5432:5432 -d pgvector/pgvector:pg16
    ```

    *   `--name pgvector-db`: Gives the container a memorable name.
    *   `-e POSTGRES_DB=ai_mapper_db`: Creates a database named `ai_mapper_db`.
    *   `-e POSTGRES_USER=postgres`: Sets the database user.
    *   `-e POSTGRES_PASSWORD=password`: Sets the password. **You can change this, but remember to update `application.properties`!**
    *   `-p 5432:5432`: Maps port 5432 on your machine to the container's port 5432.
    *   `-d`: Runs the container in detached mode (in the background).

3.  The database is now running!

## Step 2: Enable the `vector` Extension

The LangChain4j library requires the `vector` extension to be enabled in the database.

1.  Connect to the running container's SQL shell:
    ```bash
    docker exec -it pgvector-db psql -U postgres -d ai_mapper_db
    ```

2.  At the SQL prompt (`ai_mapper_db=#`), run the following command to enable the extension:
    ```sql
    CREATE EXTENSION vector;
    ```

3.  You should see the message `CREATE EXTENSION`. You can verify it's installed by running `\dx`. You should see `vector` in the list.

4.  Type `\q` and press Enter to exit the SQL shell.

## Step 3: Configure the Application

1.  Open the `backend/src/main/resources/application.properties` file.

2.  Make sure the settings match the database you just created. If you used the Docker command from Step 1 exactly as-is, the configuration should look like this:

    ```properties
    # Make sure this points to the database you created (e.g., ai_mapper_db)
    spring.datasource.url=jdbc:postgresql://localhost:5432/ai_mapper_db
    
    # Use the username you configured
    spring.datasource.username=postgres
    
    # Use the password you configured
    spring.datasource.password=password
    ```

## Step 4: Run the Backend Application

You can now run the Spring Boot application. It will be able to connect to the database, and the application will start successfully. The frontend health check should now show **"Backend Online"**.
